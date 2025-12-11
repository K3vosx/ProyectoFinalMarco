package com.example.ProyectoWebSpring.Controlador;

import com.example.ProyectoWebSpring.Modelo.Producto;
import com.example.ProyectoWebSpring.Servicio.ProductoServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminControlador {

    @Autowired
    private ProductoServicio productoServicio;

    // 1. Listar Productos
    @GetMapping("/productos")
    public String listarProductos(Model model) {
        model.addAttribute("productos", productoServicio.obtenerTodosLosProductos());
        return "admin/productos";
    }

    // 2. Mostrar Formulario de Creación/Edición
    @GetMapping({"/productos/formulario", "/productos/formulario/{id}"})
    public String mostrarFormularioProducto(@PathVariable(required = false) Long id, Model model) {
        Producto producto = new Producto();
        if (id != null) {
            producto = productoServicio.obtenerProductoPorId(id)
                    .orElseThrow(() -> new IllegalArgumentException("ID de producto inválido:" + id));
        }

        model.addAttribute("producto", producto);
        return "admin/formularioProducto";
    }

    // 3. Procesar Formulario
    @PostMapping("/productos/guardar")
    public String guardarProducto(@ModelAttribute Producto producto, RedirectAttributes redirectAttributes) {
        productoServicio.guardarProducto(producto);
        redirectAttributes.addFlashAttribute("mensaje", "Producto guardado/actualizado exitosamente.");
        return "redirect:/admin/productos";
    }

    // 4. Eliminar Producto
    @GetMapping("/productos/eliminar/{id}")
    public String eliminarProducto(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productoServicio.eliminarProducto(id);
        redirectAttributes.addFlashAttribute("mensaje", "Producto eliminado exitosamente.");
        return "redirect:/admin/productos";
    }
}