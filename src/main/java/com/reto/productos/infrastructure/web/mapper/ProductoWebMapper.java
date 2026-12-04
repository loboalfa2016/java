package com.reto.productos.infrastructure.web.mapper;

import com.reto.productos.domain.model.Producto;
import com.reto.productos.infrastructure.web.dto.ProductoRequest;
import com.reto.productos.infrastructure.web.dto.ProductoResponse;

public class ProductoWebMapper {

    public Producto toDomain(ProductoRequest request) {
        if (request == null) {
            return null;
        }
        Producto producto = new Producto();
        producto.setNombre(request.nombre());
        producto.setDescripcion(request.descripcion());
        producto.setPrecio(request.precio());
        producto.setStock(request.stock());
        producto.setEstado(request.estado());
        return producto;
    }

    public ProductoResponse toResponse(Producto producto) {
        if (producto == null) {
            return null;
        }
        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getStock(),
                producto.getImagen(),
                producto.getEstado(),
                producto.getFechaCreacion(),
                producto.getFechaActualizacion()
        );
    }
}
