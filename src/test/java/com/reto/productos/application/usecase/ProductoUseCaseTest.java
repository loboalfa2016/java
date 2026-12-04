package com.reto.productos.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.reto.productos.application.port.out.ImagenStoragePort;
import com.reto.productos.application.port.out.ProductoRepositoryPort;
import com.reto.productos.domain.exception.ProductoNoEncontradoException;
import com.reto.productos.domain.exception.ReglaNegocioException;
import com.reto.productos.domain.model.Producto;
import com.reto.productos.domain.model.Producto.EstadoProducto;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductoUseCaseTest {

    @Mock
    private ProductoRepositoryPort productoRepositoryPort;

    @Mock
    private ImagenStoragePort imagenStoragePort;

    private ProductoUseCase productoUseCase;

    @BeforeEach
    void setUp() {
        productoUseCase = new ProductoUseCase(productoRepositoryPort, imagenStoragePort);
    }

    @Test
    void crearProductoValidoAsignaFechasYEstadoPorDefecto() {
        Producto nuevo = new Producto();
        nuevo.setNombre("Laptop");
        nuevo.setDescripcion("Equipo portátil");
        nuevo.setPrecio(new BigDecimal("2500.00"));
        nuevo.setStock(10);

        when(productoRepositoryPort.guardar(any(Producto.class)))
                .thenAnswer(invocation -> {
                    Producto p = invocation.getArgument(0);
                    p.setId(1L);
                    return p;
                });

        Producto creado = productoUseCase.crearProducto(nuevo);

        assertNotNull(creado.getId());
        assertEquals("Laptop", creado.getNombre());
        assertEquals(EstadoProducto.ACTIVO, creado.getEstado());
        assertNotNull(creado.getFechaCreacion());
        assertNotNull(creado.getFechaActualizacion());
        verify(productoRepositoryPort).guardar(any(Producto.class));
    }

    @Test
    void crearProductoConPrecioCeroLanzaReglaNegocio() {
        Producto invalido = new Producto();
        invalido.setNombre("Producto sin precio");
        invalido.setPrecio(BigDecimal.ZERO);
        invalido.setStock(5);

        assertThrows(ReglaNegocioException.class, () -> productoUseCase.crearProducto(invalido));
        verify(productoRepositoryPort, never()).guardar(any());
    }

    @Test
    void obtenerProductoInexistenteLanzaProductoNoEncontrado() {
        when(productoRepositoryPort.buscarPorId(99L)).thenReturn(Optional.empty());

        assertThrows(ProductoNoEncontradoException.class, () -> productoUseCase.obtenerProductoPorId(99L));
    }

    @Test
    void subirImagenMayorA5MBLanzaReglaNegocio() {
        Producto existente = new Producto();
        existente.setId(1L);
        existente.setNombre("Teclado");
        when(productoRepositoryPort.buscarPorId(1L)).thenReturn(Optional.of(existente));

        long seisMb = 6L * 1024 * 1024;
        byte[] contenido = new byte[16];

        assertThrows(
                ReglaNegocioException.class,
                () -> productoUseCase.subirOActualizarImagen(1L, "foto.png", "image/png", seisMb, contenido));
        verify(imagenStoragePort, never()).subirImagen(any(), any(), any(Long.class), any());
    }

    @Test
    void subirImagenFormatoNoPermitidoLanzaReglaNegocio() {
        Producto existente = new Producto();
        existente.setId(1L);
        existente.setNombre("Mouse");
        when(productoRepositoryPort.buscarPorId(1L)).thenReturn(Optional.of(existente));

        byte[] contenido = new byte[]{1, 2, 3};

        assertThrows(
                ReglaNegocioException.class,
                () -> productoUseCase.subirOActualizarImagen(1L, "doc.pdf", "application/pdf", 1024L, contenido));
        verify(imagenStoragePort, never()).subirImagen(any(), any(), any(Long.class), any());
    }
}
