package com.tienda.controlador;

import com.tienda.dto.PedidoRequest;
import com.tienda.dto.ResumenResponse;
import com.tienda.modelo.Pedido;
import com.tienda.repositorio.PedidoRepository;
import com.tienda.repositorio.ProductoRepository;
import com.tienda.servicio.NotificacionService;
import com.tienda.servicio.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

/** Pedidos y resumen de la tienda (HU-03, HU-05). */
@RestController
@RequestMapping("/api")
public class PedidoController {

    private final PedidoService pedidoService;
    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;

    public PedidoController(PedidoService pedidoService,
                            PedidoRepository pedidoRepository,
                            ProductoRepository productoRepository) {
        this.pedidoService = pedidoService;
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
    }

    @GetMapping("/pedidos")
    public List<Pedido> listar() {
        return pedidoRepository.findTop20ByOrderByFechaDesc();
    }

    @PostMapping("/pedidos")
    @ResponseStatus(HttpStatus.CREATED)
    public Pedido crear(@Valid @RequestBody PedidoRequest solicitud) {
        return pedidoService.crear(solicitud);
    }

    @GetMapping("/resumen")
    public ResumenResponse resumen() {
        List<ResumenResponse.ProductoBajoStock> bajoStock = productoRepository
                .findByStockLessThanOrderByStockAsc(NotificacionService.LIMITE_STOCK_BAJO)
                .stream()
                .map(p -> new ResumenResponse.ProductoBajoStock(p.getId(), p.getNombre(), p.getStock()))
                .toList();

        Long unidades = productoRepository.sumarStock();
        BigDecimal ventas = pedidoRepository.sumarVentas();

        return new ResumenResponse(
                productoRepository.count(),
                unidades == null ? 0 : unidades,
                bajoStock,
                pedidoRepository.count(),
                ventas == null ? BigDecimal.ZERO : ventas
        );
    }
}
