package com.example.ProyectoWebSpring.Servicio;

import com.example.ProyectoWebSpring.Modelo.Producto;
import com.example.ProyectoWebSpring.Repositorio.ProductoRepositorio;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProductoServicio {


    @Autowired
    private ProductoRepositorio productoRepositorio;

    private final List<Producto> productosIniciales = new ArrayList<>();
    public ProductoServicio() {
        productosIniciales.add(new Producto(null, "Air Jordan 4 Retro", "Adéntrate en un estilo clásico y de colores exuberantes.", 969.90, "https://www.nike.com.pe/dw/image/v2/BJKZ_PRD/on/demandware.static/-/Sites-catalog-equinox/default/dwf40fb5c7/images/hi-res/197597024578_5_20240723-mrtPeru.jpg?sw=800&sh=800"));
        productosIniciales.add(new Producto(null, "Nike P-6000", "Te brinda una combinación de estilo transpirable y cómodo.", 594.90, "https://www.nike.com.pe/on/demandware.static/-/Sites-catalog-equinox/default/dw91b7bc19/images/hi-res/193148282442_4_20250730-mrtPeru.jpeg"));
        productosIniciales.add(new Producto(null, "Nike Air Force 1", "Le da un toque fresco a todo lo mejor que conoces.", 594.90, "https://www.nike.com.pe/on/demandware.static/-/Sites-catalog-equinox/default/dw51441929/images/hi-res/194500874831_6_20240126120000-mrtPeru.jpg"));
        productosIniciales.add(new Producto(null, "Nike Dunk Low", "Este ícono de mediados de los 80 es esencial para tu armario.", 429.90, "https://www.nike.com.pe/dw/image/v2/BJKZ_PRD/on/demandware.static/-/Sites-catalog-equinox/default/dwc821ec52/images/hi-res/197863571386_5_20250604-mrtPeru.jpg?sw=800&sh=800"));
        productosIniciales.add(new Producto(null, "Forum Low CL", "Una fusión entre lo clasico y lo moderno.", 629.90, "https://assets.adidas.com/images/h_2000,f_auto,q_auto,fl_lossy,c_fill,g_auto/64d789104e78435d9c30212726a82649_9366/Zapatillas_Forum_Low_CL_Blanco_JQ2641_04_standard.jpg"));
        productosIniciales.add(new Producto(null, "Forum 2000", "Se basan en el emblemático calzado Forum, pero con un diseño amplificado.", 449.90, "https://assets.adidas.com/images/h_2000,f_auto,q_auto,fl_lossy,c_fill,g_auto/b5ddf319cb3e4449ba77a0da1a439b35_9366/Zapatillas_Forum2000_Blanco_JQ5261_15_hover_standard.jpg"));
        productosIniciales.add(new Producto(null, "Park ST 2.0", "Preparadas para cualquier ocasión, estas zapatillas adidas combinan un diseño limpio y contemporáneo.", 279.90, "https://assets.adidas.com/images/h_2000,f_auto,q_auto,fl_lossy,c_fill,g_auto/7babfc013b414ed1b3c8893f9c6efc07_9366/Zapatillas_Park_St_2.0_Blanco_JR9525_04_standard.jpg"));
        productosIniciales.add(new Producto(null, "Campus 00S", "Zapatillas campus que evolucionan el legado.", 499.90, "https://assets.adidas.com/images/h_2000,f_auto,q_auto,fl_lossy,c_fill,g_auto/a93a651339a34d269115af500104f641_9366/Zapatillas_Campus_00s_Negro_HQ8708_04_standard.jpg"));
        productosIniciales.add(new Producto(null, "Drop Step Low 2.0", "Continúa su evolución hacia el estatus de urbano.", 379.90, "https://assets.adidas.com/images/h_2000,f_auto,q_auto,fl_lossy,c_fill,g_auto/f961ddb111d74aef8e88f628296a6565_9366/Zapatillas_Drop_Step_Low_2.0_Blanco_JS3242_04_standard.jpg"));
    }


    @PostConstruct
    public void inicializarProductos(){
        if (productoRepositorio.count()==0){
            productoRepositorio.saveAll(productosIniciales);
        }
    }


    public Producto guardarProducto(Producto producto){
        return productoRepositorio.save(producto);
    }

    public void eliminarProducto(Long id){
        productoRepositorio.deleteById(id);
    }

    public List<Producto> obtenerTodosLosProductos(){
        return productoRepositorio.findAll();
    }

    public Optional<Producto> obtenerProductoPorId(Long id){
        return productoRepositorio.findById(id);
    }



}