package com.reto.productos.infrastructure.storage.adapter;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.azure.storage.blob.models.BlobHttpHeaders;
import com.reto.productos.application.port.out.ImagenStoragePort;
import com.reto.productos.domain.exception.ReglaNegocioException;
import com.reto.productos.infrastructure.storage.config.AzureBlobStorageProperties;
import java.io.ByteArrayInputStream;
import java.util.UUID;

public class AzureBlobStorageAdapter implements ImagenStoragePort {

    private final BlobContainerClient containerClient;

    public AzureBlobStorageAdapter(AzureBlobStorageProperties properties) {
        if (properties.getConnectionString() == null || properties.getConnectionString().isBlank()) {
            throw new IllegalArgumentException("La cadena de conexión de Azure Blob Storage es obligatoria.");
        }
        if (properties.getContainerName() == null || properties.getContainerName().isBlank()) {
            throw new IllegalArgumentException("El nombre del contenedor de Azure Blob Storage es obligatorio.");
        }
        this.containerClient = new BlobServiceClientBuilder()
                .connectionString(properties.getConnectionString())
                .buildClient()
                .getBlobContainerClient(properties.getContainerName());
        if (!this.containerClient.exists()) {
            this.containerClient.create();
        }
    }

    @Override
    public String subirImagen(String nombreArchivo, String contentType, long tamanoBytes, byte[] contenido) {
        String extension = extraerExtension(nombreArchivo, contentType);
        String blobName = "productos/" + UUID.randomUUID() + extension;

        BlobClient blobClient = containerClient.getBlobClient(blobName);
        blobClient.upload(new ByteArrayInputStream(contenido), tamanoBytes, true);
        blobClient.setHttpHeaders(new BlobHttpHeaders().setContentType(contentType));

        return blobName;
    }

    @Override
    public byte[] descargarImagen(String referenciaImagen) {
        BlobClient blobClient = containerClient.getBlobClient(referenciaImagen);
        if (!blobClient.exists()) {
            throw new ReglaNegocioException("No se encontró la imagen asociada en el almacenamiento.");
        }
        return blobClient.downloadContent().toBytes();
    }

    @Override
    public void eliminarImagen(String referenciaImagen) {
        if (referenciaImagen == null || referenciaImagen.isBlank()) {
            return;
        }
        BlobClient blobClient = containerClient.getBlobClient(referenciaImagen);
        if (blobClient.exists()) {
            blobClient.delete();
        }
    }

    private String extraerExtension(String nombreArchivo, String contentType) {
        if (nombreArchivo != null && nombreArchivo.contains(".")) {
            return nombreArchivo.substring(nombreArchivo.lastIndexOf(".")).toLowerCase();
        }
        return switch (contentType.toLowerCase()) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
    }
}
