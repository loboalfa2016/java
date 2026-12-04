package com.reto.productos.application.port.out;

public interface ImagenStoragePort {

    String subirImagen(String nombreArchivo, String contentType, long tamanoBytes, byte[] contenido);

    byte[] descargarImagen(String referenciaImagen);

    void eliminarImagen(String referenciaImagen);
}
