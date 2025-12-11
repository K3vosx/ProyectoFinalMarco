package com.example.ProyectoWebSpring.Controlador;

import com.example.ProyectoWebSpring.Modelo.Usuario;
import com.example.ProyectoWebSpring.Repositorio.UsuarioRepositorio;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder; // ✅ NUEVA IMPORTACIÓN
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegistroControlador {

    @Autowired private UsuarioRepositorio usuarioRepositorio;
    @Autowired private PasswordEncoder passwordEncoder;

    @GetMapping("/registro")
    public String mostrarFormulario (Model model){
        model.addAttribute("usuario", new Usuario());
        return "registro";
    }

    @PostMapping("/registro")
    public String registrarUsuario(@Valid @ModelAttribute("usuario") Usuario usuario,
                                   BindingResult result,
                                   RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "registro";
        }

        if (usuarioRepositorio.findByUsername(usuario.getUsername()) != null) {
            redirectAttributes.addFlashAttribute("error", "El nombre de usuario ya existe.");
            return "redirect:/registro";
        }

        String encodedPassword = passwordEncoder.encode(usuario.getPassword());
        usuario.setPassword(encodedPassword);

        usuario.setRol("USER");

        if (usuario.getCorreo() == null || usuario.getCorreo().isEmpty()) {
            usuario.setCorreo(usuario.getUsername() + "@temp.com");
        }

        usuarioRepositorio.save(usuario);
        redirectAttributes.addFlashAttribute("registroExitoso", "¡Registro exitoso! Por favor, inicia sesión.");
        return "redirect:/login";
    }
}