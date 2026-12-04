package com.reto.productos.application.port.in;

import com.reto.productos.domain.model.Producto;
import java.util.List;

public interface GestionProductoUseCase {

    Producto crearProducto(Producto producto);
    
    Producto obtenerProductoPorId(Long id);

    List<Producto> listarProductos();

    Producto actualizarProducto(Long id, Producto productoActualizado);

    void eliminarProducto(Long id);

    Producto subirOActualizarImagen(
            Long id,
            String nombreArchivo,
            String contentType,
            long tamanoBytes,
            byte[] contenido);

    byte[] consultarImagenProducto(Long id);

}