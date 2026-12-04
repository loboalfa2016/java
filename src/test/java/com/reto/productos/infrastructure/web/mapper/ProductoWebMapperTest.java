package com.reto.productos.infrastructure.web.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.reto.productos.domain.model.Producto;
import com.reto.productos.domain.model.Producto.EstadoProducto;
import com.reto.productos.infrastructure.web.dto.ProductoRequest;
import com.reto.productos.infrastructure.web.dto.ProductoResponse;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ProductoWebMapperTest {

    private final ProductoWebMapper mapper = new ProductoWebMapper();

    @Test
    void toDomainConvierteRequestEnModelo() {
        ProductoRequest request = new ProductoRequest(
                "Mouse Gamer",
                "Inalámbrico",
                new BigDecimal("180.00"),
                25,
                EstadoProducto.ACTIVO
        );

        Producto producto = mapper.toDomain(request);

        assertNotNull(producto);
        assertEquals("Mouse Gamer", producto.getNombre());
        assertEquals("Inalámbrico", producto.getDescripcion());
        assertEquals(new BigDecimal("180.00"), producto.getPrecio());
        assertEquals(25, producto.getStock());
        assertEquals(EstadoProducto.ACTIVO, producto.getEstado());
    }

    @Test
    void toResponseConvierteModeloEnDto() {
        LocalDateTime ahora = LocalDateTime.now();
        Producto producto = new Producto();
        producto.setId(5L);
        producto.setNombre("Audífonos");
        producto.setDescripcion("Cancelación de ruido");
        producto.setPrecio(new BigDecimal("490.00"));
        producto.setStock(12);
        producto.setImagen("productos/audifonos.webp");
        producto.setEstado(EstadoProducto.ACTIVO);
        producto.setFechaCreacion(ahora);
        producto.setFechaActualizacion(ahora);

        ProductoResponse response = mapper.toResponse(producto);

        assertNotNull(response);
        assertEquals(5L, response.id());
        assertEquals("Audífonos", response.nombre());
        assertEquals("Cancelación de ruido", response.descripcion());
        assertEquals(new BigDecimal("490.00"), response.precio());
        assertEquals(12, response.stock());
        assertEquals("productos/audifonos.webp", response.imagen());
        assertEquals(EstadoProducto.ACTIVO, response.estado());
        assertEquals(ahora, response.fechaCreacion());
        assertEquals(ahora, response.fechaActualizacion());
    }

    @Test
    void retornaNullSiLaEntradaEsNull() {
        assertNull(mapper.toDomain(null));
        assertNull(mapper.toResponse(null));
    }
}
