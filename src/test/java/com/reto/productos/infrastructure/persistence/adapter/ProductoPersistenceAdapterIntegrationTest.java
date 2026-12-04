package com.reto.productos.infrastructure.persistence.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.reto.productos.domain.model.Producto;
import com.reto.productos.domain.model.Producto.EstadoProducto;
import com.reto.productos.infrastructure.persistence.mapper.ProductoPersistenceMapper;
import com.reto.productos.infrastructure.persistence.repository.SpringDataProductoRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class ProductoPersistenceAdapterIntegrationTest {

    @Autowired
    private SpringDataProductoRepository repository;

    private ProductoPersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new ProductoPersistenceAdapter(repository, new ProductoPersistenceMapper());
    }

    @Test
    void guardaBuscaYListaProductosEnJpa() {
        LocalDateTime ahora = LocalDateTime.now();
        Producto producto = new Producto();
        producto.setNombre("Monitor 24");
        producto.setDescripcion("Full HD");
        producto.setPrecio(new BigDecimal("750.00"));
        producto.setStock(6);
        producto.setEstado(EstadoProducto.ACTIVO);
        producto.setFechaCreacion(ahora);
        producto.setFechaActualizacion(ahora);

        Producto guardado = adapter.guardar(producto);

        assertNotNull(guardado.getId());
        Optional<Producto> encontrado = adapter.buscarPorId(guardado.getId());
        assertTrue(encontrado.isPresent());
        assertEquals("Monitor 24", encontrado.get().getNombre());
        assertEquals(1, adapter.listarTodos().size());
    }

    @Test
    void eliminaProductoPorId() {
        LocalDateTime ahora = LocalDateTime.now();
        Producto producto = new Producto();
        producto.setNombre("SSD 1TB");
        producto.setDescripcion("NVMe");
        producto.setPrecio(new BigDecimal("310.00"));
        producto.setStock(10);
        producto.setEstado(EstadoProducto.ACTIVO);
        producto.setFechaCreacion(ahora);
        producto.setFechaActualizacion(ahora);

        Producto guardado = adapter.guardar(producto);
        adapter.eliminarPorId(guardado.getId());

        assertTrue(adapter.buscarPorId(guardado.getId()).isEmpty());
    }
}
