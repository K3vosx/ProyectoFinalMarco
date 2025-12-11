package com.example.ProyectoWebSpring.Modelo;


import jakarta.persistence.*;

@Entity
@Table(name = "items_carrito")
public class itemsCarrito {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;
    private int cantidad;
    private int talla;

    @ManyToOne

    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    private String nombre;
    private Double precio;

    public itemsCarrito(){

    }

    public itemsCarrito(Producto producto, int cantidad, int talla) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.talla = talla;
    }

    // Getters y Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Producto getProducto() {
        return producto;
    }
    public void setProducto(Producto producto) {
        this.producto = producto;
    }
    public int getCantidad() {
        return cantidad;
    }
    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
    public int getTalla() {
        return talla;
    }
    public void setTalla(int talla) {
        this.talla = talla;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Double getPrecio() {
        return precio;
    }

    public void setPrecio(Double precio) {
        this.precio = precio;
    }
}