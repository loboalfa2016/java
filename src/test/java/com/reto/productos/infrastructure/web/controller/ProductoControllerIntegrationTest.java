package com.reto.productos.infrastructure.web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reto.productos.application.port.in.GestionProductoUseCase;
import com.reto.productos.application.port.out.ImagenStoragePort;
import com.reto.productos.domain.exception.ProductoNoEncontradoException;
import com.reto.productos.domain.exception.ReglaNegocioException;
import com.reto.productos.domain.model.Producto;
import com.reto.productos.domain.model.Producto.EstadoProducto;
import com.reto.productos.infrastructure.web.dto.ProductoRequest;
import com.reto.productos.infrastructure.web.exception.GlobalExceptionHandler;
import com.reto.productos.infrastructure.web.mapper.ProductoWebMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProductoController.class)
@Import({ProductoWebMapper.class, GlobalExceptionHandler.class})
class ProductoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private GestionProductoUseCase gestionProductoUseCase;

    @MockitoBean
    private ImagenStoragePort imagenStoragePort;

    @Test
    void crearProductoRetorna201Created() throws Exception {
        LocalDateTime ahora = LocalDateTime.now();
        Producto creado = new Producto();
        creado.setId(1L);
        creado.setNombre("Laptop Pro");
        creado.setDescripcion("16GB RAM");
        creado.setPrecio(new BigDecimal("3200.00"));
        creado.setStock(4);
        creado.setEstado(EstadoProducto.ACTIVO);
        creado.setFechaCreacion(ahora);
        creado.setFechaActualizacion(ahora);

        when(gestionProductoUseCase.crearProducto(any(Producto.class))).thenReturn(creado);

        ProductoRequest request = new ProductoRequest(
                "Laptop Pro",
                "16GB RAM",
                new BigDecimal("3200.00"),
                4,
                EstadoProducto.ACTIVO
        );

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Laptop Pro"))
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }

    @Test
    void obtenerProductoInexistenteRetorna404NotFound() throws Exception {
        when(gestionProductoUseCase.obtenerProductoPorId(999L))
                .thenThrow(new ProductoNoEncontradoException(999L));

        mockMvc.perform(get("/api/productos/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void subirImagenInvalidaRetorna400BadRequest() throws Exception {
        when(gestionProductoUseCase.subirOActualizarImagen(
                eq(1L), any(), eq("application/pdf"), eq(4L), any()))
                .thenThrow(new ReglaNegocioException("Formato de imagen no permitido"));

        MockMultipartFile archivo = new MockMultipartFile(
                "archivo", "archivo.pdf", "application/pdf", new byte[]{1, 2, 3, 4});

        mockMvc.perform(multipart("/api/productos/1/imagen").file(archivo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }
}
