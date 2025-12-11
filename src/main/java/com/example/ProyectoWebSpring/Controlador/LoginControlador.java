package com.example.ProyectoWebSpring.Controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginControlador {


    @GetMapping("/login")
    public String mostrarFormularioLogin(Model model, @RequestParam(name = "error", required = false) String error) {
        if (error != null) {
            model.addAttribute("error", "Credenciales inválidas. Verifica tu nombre de usuario y contraseña.");
        }
        return "login";
    }


}