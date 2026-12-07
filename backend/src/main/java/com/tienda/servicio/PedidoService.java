package com.tienda.servicio;

import com.tienda.dto.PedidoRequest;
import com.tienda.modelo.Pedido;
import com.tienda.modelo.Producto;
import com.tienda.repositorio.PedidoRepository;
import com.tienda.repositorio.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

/** Reglas de negocio de los pedidos (HU-03, HU-04). */
@Service
public class PedidoService {

    private final ProductoRepository productoRepository;
    private final PedidoRepository pedidoRepository;
    private final NotificacionService notificacionService;

    public PedidoService(ProductoRepository productoRepository,
                         PedidoRepository pedidoRepository,
                         NotificacionService notificacionService) {
        this.productoRepository = productoRepository;
        this.pedidoRepository = pedidoRepository;
        this.notificacionService = notificacionService;
    }

    @Transactional
    public Pedido crear(PedidoRequest solicitud) {
        Producto producto = productoRepository.findById(solicitud.productoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El producto no existe"));

        // CA-03.2: no se vende más de lo que hay
        if (producto.getStock() < solicitud.cantidad()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Stock insuficiente. Disponibles: " + producto.getStock());
        }

        // CA-03.1: descontar stock y calcular total
        producto.setStock(producto.getStock() - solicitud.cantidad());
        productoRepository.save(producto);

        Pedido pedido = new Pedido();
        pedido.setProducto(producto);
        pedido.setCantidad(solicitud.cantidad());
        pedido.setClienteNombre(solicitud.clienteNombre().trim());
        pedido.setClienteCorreo(solicitud.clienteCorreo().trim());
        pedido.setTotal(producto.getPrecio().multiply(BigDecimal.valueOf(solicitud.cantidad())));
        Pedido guardado = pedidoRepository.save(pedido);

        // HU-04: correo al administrador (asíncrono, no bloquea la respuesta)
        notificacionService.notificarPedido(guardado);
        return guardado;
    }
}
