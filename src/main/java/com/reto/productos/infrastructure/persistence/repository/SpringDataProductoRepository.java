package com.reto.productos.infrastructure.persistence.repository;

import com.reto.productos.infrastructure.persistence.entity.ProductoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataProductoRepository extends JpaRepository<ProductoJpaEntity, Long> {
}
