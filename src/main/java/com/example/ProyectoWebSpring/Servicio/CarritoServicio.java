package com.example.ProyectoWebSpring.Servicio;

import com.example.ProyectoWebSpring.Modelo.itemsCarrito;
import com.example.ProyectoWebSpring.Modelo.Producto;
import com.example.ProyectoWebSpring.Modelo.Usuario;
import com.example.ProyectoWebSpring.Repositorio.UsuarioRepositorio;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CarritoServicio {

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    public List<itemsCarrito> getCarrito(HttpSession session) {
        List<itemsCarrito> carrito = (List<itemsCarrito>) session.getAttribute("carrito");
        if (carrito == null) {
            carrito = new ArrayList<>();
            session.setAttribute("carrito", carrito);
        }
        return carrito;
    }

    public void addProducto(Producto producto, int talla, HttpSession session) {
        List<itemsCarrito> carrito = getCarrito(session);

        for (itemsCarrito item : carrito) {
            if (item.getProducto().getId().equals(producto.getId()) && item.getTalla() == talla) {
                item.setCantidad(item.getCantidad() + 1);
                session.setAttribute("carrito", carrito);
                return;
            }
        }
        carrito.add(new itemsCarrito(producto, 1, talla));
        session.setAttribute("carrito", carrito);
    }

    public void removeProducto(Long productoId, HttpSession session) {
        List<itemsCarrito> carrito = getCarrito(session);
        carrito.removeIf(item -> item.getProducto().getId().equals(productoId));
        session.setAttribute("carrito", carrito);
    }

    public double calcularTotal(HttpSession session) {
        List<itemsCarrito> carrito = getCarrito(session);
        return carrito.stream()
                .mapToDouble(item -> item.getProducto().getPrecio() * item.getCantidad())
                .sum();
    }

    public void clearCarrito(HttpSession session) {
        session.removeAttribute("carrito");
    }

    public void incrementarCantidad(Long productoId, HttpSession session) {
        List<itemsCarrito> carrito = getCarrito(session);
        for (itemsCarrito item : carrito) {
            if (item.getProducto().getId().equals(productoId)) {
                item.setCantidad(item.getCantidad() + 1);
                break;
            }
        }
        session.setAttribute("carrito", carrito);
    }

    public void decrementarCantidad(Long productoId, HttpSession session) {
        List<itemsCarrito> carrito = getCarrito(session);
        for (itemsCarrito item : carrito) {
            if (item.getProducto().getId().equals(productoId)) {
                item.setCantidad(item.getCantidad() - 1);
                if (item.getCantidad() <= 0) {
                    carrito.remove(item);
                }
                break;
            }
        }
        session.setAttribute("carrito", carrito);
    }


    public void syncCarritoFromDBToSession(Long usuarioId, HttpSession session) {

        Optional<Usuario> usuarioOpt = usuarioRepositorio.findById(usuarioId);

        if (usuarioOpt.isPresent()) {

            List<itemsCarrito> itemsDB = usuarioOpt.get().getItems();

            if (itemsDB != null && !itemsDB.isEmpty()) {
                session.setAttribute("carrito", new ArrayList<>(itemsDB));
            }
        }
    }
}