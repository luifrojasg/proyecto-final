package com.tienda.servicio;

import com.tienda.modelo.Pedido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Envía las notificaciones por correo llamando al Worker de Cloudflare (HU-04).
 * Es asíncrono: si el correo falla, el pedido ya quedó guardado (CA-04.3).
 */
@Service
public class NotificacionService {

    public static final int LIMITE_STOCK_BAJO = 5;

    private static final Logger log = LoggerFactory.getLogger(NotificacionService.class);

    private final RestClient restClient = RestClient.create();
    private final String workerUrl;
    private final String token;
    private final String correoAdmin;

    public NotificacionService(@Value("${app.correo.url:}") String workerUrl,
                               @Value("${app.correo.token:}") String token,
                               @Value("${app.correo.admin:}") String correoAdmin) {
        this.workerUrl = workerUrl == null ? "" : workerUrl.trim();
        this.token = token == null ? "" : token.trim();
        this.correoAdmin = correoAdmin == null ? "" : correoAdmin.trim();
    }

    @Async
    public void notificarPedido(Pedido pedido) {
        if (workerUrl.isBlank() || correoAdmin.isBlank()) {
            log.warn("Correo no enviado: faltan las variables CORREO_WORKER_URL o CORREO_ADMIN");
            return;
        }

        Map<String, String> cuerpo = new LinkedHashMap<>();
        cuerpo.put("to", correoAdmin);
        cuerpo.put("subject", "Nuevo pedido #" + pedido.getId() + " - " + pedido.getProducto().getNombre());
        cuerpo.put("html", construirHtml(pedido));
        cuerpo.put("replyTo", pedido.getClienteCorreo());

        try {
            restClient.post()
                    .uri(workerUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("x-api-key", token)
                    .body(cuerpo)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Correo del pedido #{} enviado a {}", pedido.getId(), correoAdmin);
        } catch (Exception e) {
            log.error("No se pudo enviar el correo del pedido #{}: {}", pedido.getId(), e.getMessage());
        }
    }

    /** Arma el cuerpo HTML del correo. Visible en el paquete para las pruebas. */
    String construirHtml(Pedido pedido) {
        int stockRestante = pedido.getProducto().getStock();
        StringBuilder html = new StringBuilder();
        html.append("<div style=\"font-family:Arial,sans-serif;max-width:520px\">")
                .append("<h2 style=\"color:#4f46e5\">Nuevo pedido #").append(pedido.getId()).append("</h2>")
                .append("<table cellpadding=\"6\" style=\"border-collapse:collapse\">")
                .append(fila("Producto", escapar(pedido.getProducto().getNombre())))
                .append(fila("Cantidad", String.valueOf(pedido.getCantidad())))
                .append(fila("Total", pesos(pedido.getTotal())))
                .append(fila("Cliente", escapar(pedido.getClienteNombre())))
                .append(fila("Correo", escapar(pedido.getClienteCorreo())))
                .append(fila("Stock restante", String.valueOf(stockRestante)))
                .append("</table>");

        if (stockRestante < LIMITE_STOCK_BAJO) {
            html.append("<p style=\"background:#fef3c7;padding:10px;border-radius:6px\">")
                    .append("&#9888;&#65039; <b>Stock bajo:</b> quedan ").append(stockRestante)
                    .append(" unidades de ").append(escapar(pedido.getProducto().getNombre()))
                    .append(". Es hora de reabastecer.</p>");
        }

        html.append("<p style=\"color:#6b7280;font-size:12px\">Mensaje automático de la Tienda.</p></div>");
        return html.toString();
    }

    private static String fila(String etiqueta, String valor) {
        return "<tr><td style=\"color:#6b7280\">" + etiqueta + "</td><td><b>" + valor + "</b></td></tr>";
    }

    private static String pesos(BigDecimal valor) {
        NumberFormat formato = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"));
        formato.setMaximumFractionDigits(0);
        return formato.format(valor);
    }

    /** Evita que un nombre con etiquetas HTML dañe el correo. */
    private static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
