package com.reto.productos.infrastructure.web.dto;

import com.reto.productos.domain.model.Producto.EstadoProducto;
import java.math.BigDecimal;

public record ProductoRequest(
        String nombre,
        String descripcion,
        BigDecimal precio,
        int stock,
        EstadoProducto estado
) {
}
