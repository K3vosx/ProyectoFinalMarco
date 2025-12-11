package com.example.ProyectoWebSpring.Repositorio;

import com.example.ProyectoWebSpring.Modelo.itemsCarrito;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemsCarritoRepositorio extends JpaRepository<itemsCarrito,Long> {
    List<itemsCarrito> findByProductoIdAndUsuarioId(Long productoId, Long usuarioId);

}
