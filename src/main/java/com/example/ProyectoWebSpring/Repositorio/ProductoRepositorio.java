package com.example.ProyectoWebSpring.Repositorio;

import com.example.ProyectoWebSpring.Modelo.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepositorio extends JpaRepository<Producto,Long> {
}
