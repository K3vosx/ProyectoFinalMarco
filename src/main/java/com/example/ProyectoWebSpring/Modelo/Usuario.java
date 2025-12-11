package com.example.ProyectoWebSpring.Modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "usuarios")
public class Usuario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false,length = 100)
    private String correo;

    //Creamos rol de administrador
    @Column(nullable = false, length = 10)
    private String rol = "USER";



    //Relacion el usuario puede tener varios items en su carrito
    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL,orphanRemoval = true,fetch = FetchType.EAGER)
    private List<itemsCarrito> items;
    // Getters y Setters

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public List<itemsCarrito> getItems() {
        return items;
    }

    public void setItems(List<itemsCarrito> items) {
        this.items = items;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public String getRol(){
        return rol;
    }
    public void setRol(String rol){
        this.rol=rol;
    }
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + rol));
    }

    @Override
    public String getUsername() {
        return username;
    }

    // Métodos estándar de UserDetails (true por defecto)
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
    // El método getPassword() ya existe en su modelo
}