package com.example.ProyectoWebSpring.Controlador;


import com.example.ProyectoWebSpring.Modelo.Contacto;
import com.example.ProyectoWebSpring.Repositorio.ContactoRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class ContactoControlador {

    @Autowired
    private ContactoRepository contactoRepository;

    // Método para MOSTRAR el formulario
    @GetMapping("/contacto")
    public String mostrarFormularioDeContacto(Model model) {
        model.addAttribute("contacto", new Contacto());
        return "contacto";
    }

    // Método para PROCESAR el formulario
    @PostMapping("/contacto")
    public String procesarFormularioDeContacto(@Valid @ModelAttribute("contacto") Contacto contacto,BindingResult result,  Model model) {


        if (result.hasErrors()){
            return "contacto";
        }

        contactoRepository.save(contacto);

        model.addAttribute("nombreUsuario",contacto.getNombre());
        return "formsConfirmacion";

    }
}