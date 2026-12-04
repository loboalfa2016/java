package com.reto.productos.infrastructure.persistence.adapter;

import com.reto.productos.application.port.out.ProductoRepositoryPort;
import com.reto.productos.domain.model.Producto;
import com.reto.productos.infrastructure.persistence.entity.ProductoJpaEntity;
import com.reto.productos.infrastructure.persistence.mapper.ProductoPersistenceMapper;
import com.reto.productos.infrastructure.persistence.repository.SpringDataProductoRepository;
import java.util.List;
import java.util.Optional;

public class ProductoPersistenceAdapter implements ProductoRepositoryPort {

    private final SpringDataProductoRepository repository;
    private final ProductoPersistenceMapper mapper;

    public ProductoPersistenceAdapter(
            SpringDataProductoRepository repository,
            ProductoPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Producto guardar(Producto producto) {
        ProductoJpaEntity saved = repository.save(mapper.toEntity(producto));
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Producto> buscarPorId(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Producto> listarTodos() {
        return repository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void eliminarPorId(Long id) {
        repository.deleteById(id);
    }
}
