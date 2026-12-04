package com.reto.productos.infrastructure.web.dto;

import com.reto.productos.domain.model.Producto.EstadoProducto;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductoResponse(
        Long id,
        String nombre,
        String descripcion,
        BigDecimal precio,
        int stock,
        String imagen,
        EstadoProducto estado,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
) {
}
