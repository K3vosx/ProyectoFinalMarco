package com.example.ProyectoWebSpring.Repositorio;

import com.example.ProyectoWebSpring.Modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {

    Usuario findByUsername(String username);
}