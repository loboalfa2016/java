package com.reto.productos.infrastructure.persistence.mapper;

import com.reto.productos.domain.model.Producto;
import com.reto.productos.infrastructure.persistence.entity.ProductoJpaEntity;

public class ProductoPersistenceMapper {

    public ProductoJpaEntity toEntity(Producto domain) {
        if (domain == null) {
            return null;
        }
        ProductoJpaEntity entity = new ProductoJpaEntity();
        entity.setId(domain.getId());
        entity.setNombre(domain.getNombre());
        entity.setDescripcion(domain.getDescripcion());
        entity.setPrecio(domain.getPrecio());
        entity.setStock(domain.getStock());
        entity.setImagen(domain.getImagen());
        entity.setEstado(domain.getEstado());
        entity.setFechaCreacion(domain.getFechaCreacion());
        entity.setFechaActualizacion(domain.getFechaActualizacion());
        return entity;
    }

    public Producto toDomain(ProductoJpaEntity entity) {
        if (entity == null) {
            return null;
        }
        Producto producto = new Producto();
        producto.setId(entity.getId());
        producto.setNombre(entity.getNombre());
        producto.setDescripcion(entity.getDescripcion());
        producto.setPrecio(entity.getPrecio());
        producto.setStock(entity.getStock());
        producto.setImagen(entity.getImagen());
        producto.setEstado(entity.getEstado());
        producto.setFechaCreacion(entity.getFechaCreacion());
        producto.setFechaActualizacion(entity.getFechaActualizacion());
        return producto;
    }
}
