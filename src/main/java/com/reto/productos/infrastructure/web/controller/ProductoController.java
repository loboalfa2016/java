package com.reto.productos.infrastructure.web.controller;

import com.reto.productos.application.port.in.GestionProductoUseCase;
import com.reto.productos.domain.model.Producto;
import com.reto.productos.infrastructure.web.dto.ProductoRequest;
import com.reto.productos.infrastructure.web.dto.ProductoResponse;
import com.reto.productos.infrastructure.web.mapper.ProductoWebMapper;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final GestionProductoUseCase gestionProductoUseCase;
    private final ProductoWebMapper mapper;

    public ProductoController(
            GestionProductoUseCase gestionProductoUseCase,
            ProductoWebMapper mapper) {
        this.gestionProductoUseCase = gestionProductoUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@RequestBody ProductoRequest request) {
        Producto creado = gestionProductoUseCase.crearProducto(mapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(creado));
    }

    @GetMapping
    public ResponseEntity<List<ProductoResponse>> listar() {
        List<ProductoResponse> productos = gestionProductoUseCase.listarProductos().stream()
                .map(mapper::toResponse)
                .toList();
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponse> obtenerPorId(@PathVariable Long id) {
        Producto producto = gestionProductoUseCase.obtenerProductoPorId(id);
        return ResponseEntity.ok(mapper.toResponse(producto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponse> actualizar(
            @PathVariable Long id,
            @RequestBody ProductoRequest request) {
        Producto actualizado = gestionProductoUseCase.actualizarProducto(id, mapper.toDomain(request));
        return ResponseEntity.ok(mapper.toResponse(actualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        gestionProductoUseCase.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{id}/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductoResponse> subirImagen(
            @PathVariable Long id,
            @RequestParam("archivo") MultipartFile archivo) throws IOException {
        Producto actualizado = gestionProductoUseCase.subirOActualizarImagen(
                id,
                archivo.getOriginalFilename(),
                archivo.getContentType(),
                archivo.getSize(),
                archivo.getBytes());
        return ResponseEntity.ok(mapper.toResponse(actualizado));
    }

    @GetMapping("/{id}/imagen")
    public ResponseEntity<byte[]> consultarImagen(@PathVariable Long id) {
        byte[] contenido = gestionProductoUseCase.consultarImagenProducto(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE)
                .body(contenido);
    }
}
