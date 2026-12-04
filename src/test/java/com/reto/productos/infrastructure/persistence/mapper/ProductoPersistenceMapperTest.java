package com.reto.productos.infrastructure.persistence.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.reto.productos.domain.model.Producto;
import com.reto.productos.domain.model.Producto.EstadoProducto;
import com.reto.productos.infrastructure.persistence.entity.ProductoJpaEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ProductoPersistenceMapperTest {

    private final ProductoPersistenceMapper mapper = new ProductoPersistenceMapper();

    @Test
    void toEntityMapeaTodosLosCamposDelDominio() {
        LocalDateTime ahora = LocalDateTime.now();
        Producto domain = new Producto();
        domain.setId(10L);
        domain.setNombre("Monitor 27");
        domain.setDescripcion("IPS 144Hz");
        domain.setPrecio(new BigDecimal("1200.50"));
        domain.setStock(8);
        domain.setImagen("productos/monitor.png");
        domain.setEstado(EstadoProducto.ACTIVO);
        domain.setFechaCreacion(ahora);
        domain.setFechaActualizacion(ahora);

        ProductoJpaEntity entity = mapper.toEntity(domain);

        assertNotNull(entity);
        assertEquals(10L, entity.getId());
        assertEquals("Monitor 27", entity.getNombre());
        assertEquals("IPS 144Hz", entity.getDescripcion());
        assertEquals(new BigDecimal("1200.50"), entity.getPrecio());
        assertEquals(8, entity.getStock());
        assertEquals("productos/monitor.png", entity.getImagen());
        assertEquals(EstadoProducto.ACTIVO, entity.getEstado());
        assertEquals(ahora, entity.getFechaCreacion());
        assertEquals(ahora, entity.getFechaActualizacion());
    }

    @Test
    void toDomainMapeaTodosLosCamposDeLaEntidad() {
        LocalDateTime ahora = LocalDateTime.now();
        ProductoJpaEntity entity = new ProductoJpaEntity();
        entity.setId(20L);
        entity.setNombre("Teclado Mecánico");
        entity.setDescripcion("Switch rojo");
        entity.setPrecio(new BigDecimal("350.00"));
        entity.setStock(15);
        entity.setImagen("productos/teclado.jpg");
        entity.setEstado(EstadoProducto.INACTIVO);
        entity.setFechaCreacion(ahora);
        entity.setFechaActualizacion(ahora);

        Producto domain = mapper.toDomain(entity);

        assertNotNull(domain);
        assertEquals(20L, domain.getId());
        assertEquals("Teclado Mecánico", domain.getNombre());
        assertEquals("Switch rojo", domain.getDescripcion());
        assertEquals(new BigDecimal("350.00"), domain.getPrecio());
        assertEquals(15, domain.getStock());
        assertEquals("productos/teclado.jpg", domain.getImagen());
        assertEquals(EstadoProducto.INACTIVO, domain.getEstado());
        assertEquals(ahora, domain.getFechaCreacion());
        assertEquals(ahora, domain.getFechaActualizacion());
    }

    @Test
    void retornaNullSiLaEntradaEsNull() {
        assertNull(mapper.toEntity(null));
        assertNull(mapper.toDomain(null));
    }
}
