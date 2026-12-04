package com.reto.productos.application.port.out;

import com.reto.productos.domain.model.Producto;
import java.util.List;
import java.util.Optional;

public interface ProductoRepositoryPort {

    Producto guardar(Producto producto);

    Optional<Producto> buscarPorId(Long id);

    List<Producto> listarTodos();

    void eliminarPorId(Long id);
}