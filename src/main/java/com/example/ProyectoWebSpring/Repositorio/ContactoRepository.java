package com.example.ProyectoWebSpring.Repositorio;
import com.example.ProyectoWebSpring.Modelo.Contacto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ContactoRepository extends JpaRepository<Contacto, Long> {
}
