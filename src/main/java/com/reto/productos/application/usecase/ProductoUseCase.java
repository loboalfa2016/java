package com.reto.productos.application.usecase;

import com.reto.productos.application.port.in.GestionProductoUseCase;
import com.reto.productos.application.port.out.ImagenStoragePort;
import com.reto.productos.application.port.out.ProductoRepositoryPort;
import com.reto.productos.domain.exception.ProductoNoEncontradoException;
import com.reto.productos.domain.exception.ReglaNegocioException;
import com.reto.productos.domain.model.Producto;
import com.reto.productos.domain.model.Producto.EstadoProducto;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public class ProductoUseCase implements GestionProductoUseCase {

    private static final long MAX_IMAGEN_BYTES = 5L * 1024L * 1024L;
    private static final Set<String> CONTENT_TYPES_PERMITIDOS = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    private final ProductoRepositoryPort productoRepositoryPort;
    private final ImagenStoragePort imagenStoragePort;

    public ProductoUseCase(
            ProductoRepositoryPort productoRepositoryPort,
            ImagenStoragePort imagenStoragePort) {
        this.productoRepositoryPort = productoRepositoryPort;
        this.imagenStoragePort = imagenStoragePort;
    }

    @Override
    public Producto crearProducto(Producto producto) {
        if (producto == null) {
            throw new ReglaNegocioException("El producto no puede ser nulo.");
        }
        try {
            producto.validarReglas();
        } catch (IllegalArgumentException ex) {
            throw new ReglaNegocioException(ex.getMessage());
        }
        if (producto.getEstado() == null) {
            producto.setEstado(EstadoProducto.ACTIVO);
        }
        LocalDateTime ahora = LocalDateTime.now();
        producto.marcarFechasCreacion(ahora);
        return productoRepositoryPort.guardar(producto);
    }

    @Override
    public Producto obtenerProductoPorId(Long id) {
        return productoRepositoryPort.buscarPorId(id)
                .orElseThrow(() -> new ProductoNoEncontradoException(id));
    }

    @Override
    public List<Producto> listarProductos() {
        return productoRepositoryPort.listarTodos();
    }

    @Override
    public Producto actualizarProducto(Long id, Producto productoActualizado) {
        Producto existente = obtenerProductoPorId(id);
        if (productoActualizado == null) {
            throw new ReglaNegocioException("Los datos actualizados del producto no pueden ser nulos.");
        }
        existente.setNombre(productoActualizado.getNombre());
        existente.setDescripcion(productoActualizado.getDescripcion());
        existente.setPrecio(productoActualizado.getPrecio());
        existente.setStock(productoActualizado.getStock());
        if (productoActualizado.getEstado() != null) {
            existente.setEstado(productoActualizado.getEstado());
        }
        try {
            existente.validarReglas();
        } catch (IllegalArgumentException ex) {
            throw new ReglaNegocioException(ex.getMessage());
        }
        existente.marcarFechaActualizacion(LocalDateTime.now());
        return productoRepositoryPort.guardar(existente);
    }

    @Override
    public void eliminarProducto(Long id) {
        Producto existente = obtenerProductoPorId(id);
        if (existente.getImagen() != null && !existente.getImagen().isBlank()) {
            imagenStoragePort.eliminarImagen(existente.getImagen());
        }
        productoRepositoryPort.eliminarPorId(id);
    }

    @Override
    public Producto subirOActualizarImagen(
            Long id,
            String nombreArchivo,
            String contentType,
            long tamanoBytes,
            byte[] contenido) {
        Producto existente = obtenerProductoPorId(id);
        validarImagen(contentType, tamanoBytes, contenido);

        if (existente.getImagen() != null && !existente.getImagen().isBlank()) {
            imagenStoragePort.eliminarImagen(existente.getImagen());
        }

        String referenciaNueva = imagenStoragePort.subirImagen(
                nombreArchivo,
                contentType,
                tamanoBytes,
                contenido);
        existente.setImagen(referenciaNueva);
        existente.marcarFechaActualizacion(LocalDateTime.now());
        return productoRepositoryPort.guardar(existente);
    }

    @Override
    public byte[] consultarImagenProducto(Long id) {
        Producto existente = obtenerProductoPorId(id);
        if (existente.getImagen() == null || existente.getImagen().isBlank()) {
            throw new ReglaNegocioException("El producto no tiene una imagen asociada.");
        }
        return imagenStoragePort.descargarImagen(existente.getImagen());
    }

    private void validarImagen(String contentType, long tamanoBytes, byte[] contenido) {
        if (contenido == null || contenido.length == 0 || tamanoBytes <= 0) {
            throw new ReglaNegocioException("La imagen no puede estar vacía.");
        }
        if (tamanoBytes > MAX_IMAGEN_BYTES) {
            throw new ReglaNegocioException("La imagen supera el tamaño máximo permitido de 5 MB.");
        }
        if (contentType == null || !CONTENT_TYPES_PERMITIDOS.contains(contentType.toLowerCase())) {
            throw new ReglaNegocioException("Solo se permiten imágenes en formato JPG, PNG o WebP.");
        }
    }
}
