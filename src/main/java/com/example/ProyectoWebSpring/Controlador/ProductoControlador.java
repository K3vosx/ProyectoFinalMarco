package com.example.ProyectoWebSpring.Controlador;

import com.example.ProyectoWebSpring.Servicio.ProductoServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProductoControlador {

    @Autowired
    private ProductoServicio productoServicio;

    @GetMapping("/")
    public String listarProductos(Model model) {
        model.addAttribute("productos", productoServicio.obtenerTodosLosProductos());
        return "index";
    }
}