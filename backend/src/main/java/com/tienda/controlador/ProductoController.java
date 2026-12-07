package com.tienda.controlador;

import com.tienda.modelo.Producto;
import com.tienda.repositorio.PedidoRepository;
import com.tienda.repositorio.ProductoRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** CRUD y búsqueda de productos (HU-01, HU-02). */
@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoRepository productoRepository;
    private final PedidoRepository pedidoRepository;

    public ProductoController(ProductoRepository productoRepository, PedidoRepository pedidoRepository) {
        this.productoRepository = productoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @GetMapping
    public List<Producto> listar(@RequestParam(name = "buscar", required = false) String buscar) {
        if (buscar == null || buscar.isBlank()) {
            return productoRepository.findAllByOrderByNombreAsc();
        }
        return productoRepository.findByNombreContainingIgnoreCaseOrderByNombreAsc(buscar.trim());
    }

    @GetMapping("/{id}")
    public Producto obtener(@PathVariable("id") Long id) {
        return buscarOFallar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Producto crear(@Valid @RequestBody Producto producto) {
        producto.setId(null);
        producto.setNombre(producto.getNombre().trim());
        return productoRepository.save(producto);
    }

    @PutMapping("/{id}")
    public Producto actualizar(@PathVariable("id") Long id, @Valid @RequestBody Producto datos) {
        Producto producto = buscarOFallar(id);
        producto.setNombre(datos.getNombre().trim());
        producto.setDescripcion(datos.getDescripcion());
        producto.setPrecio(datos.getPrecio());
        producto.setStock(datos.getStock());
        return productoRepository.save(producto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable("id") Long id) {
        Producto producto = buscarOFallar(id);
        // CA-01.6: no borrar productos que ya tienen pedidos
        if (pedidoRepository.existsByProductoId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar \"" + producto.getNombre() + "\" porque tiene pedidos registrados");
        }
        productoRepository.delete(producto);
    }

    private Producto buscarOFallar(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }
}
