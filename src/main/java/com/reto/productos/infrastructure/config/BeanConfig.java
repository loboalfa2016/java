package com.reto.productos.infrastructure.config;

import com.reto.productos.application.port.in.GestionProductoUseCase;
import com.reto.productos.application.port.out.ImagenStoragePort;
import com.reto.productos.application.port.out.ProductoRepositoryPort;
import com.reto.productos.application.usecase.ProductoUseCase;
import com.reto.productos.infrastructure.persistence.adapter.ProductoPersistenceAdapter;
import com.reto.productos.infrastructure.persistence.mapper.ProductoPersistenceMapper;
import com.reto.productos.infrastructure.persistence.repository.SpringDataProductoRepository;
import com.reto.productos.infrastructure.storage.adapter.AzureBlobStorageAdapter;
import com.reto.productos.infrastructure.storage.config.AzureBlobStorageProperties;
import com.reto.productos.infrastructure.web.mapper.ProductoWebMapper;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    public ProductoPersistenceMapper productoPersistenceMapper() {
        return new ProductoPersistenceMapper();
    }

    @Bean
    public ProductoWebMapper productoWebMapper() {
        return new ProductoWebMapper();
    }

    @Bean
    public ProductoRepositoryPort productoRepositoryPort(
            SpringDataProductoRepository repository,
            ProductoPersistenceMapper mapper) {
        return new ProductoPersistenceAdapter(repository, mapper);
    }

    @Bean
    @ConfigurationProperties(prefix = "azure.storage")
    public AzureBlobStorageProperties azureBlobStorageProperties() {
        return new AzureBlobStorageProperties();
    }

    @Bean
    public ImagenStoragePort imagenStoragePort(AzureBlobStorageProperties properties) {
        return new AzureBlobStorageAdapter(properties);
    }

    @Bean
    public GestionProductoUseCase gestionProductoUseCase(
            ProductoRepositoryPort productoRepositoryPort,
            ImagenStoragePort imagenStoragePort) {
        return new ProductoUseCase(productoRepositoryPort, imagenStoragePort);
    }
}
