package com.example.ProyectoWebSpring.Config;

import com.example.ProyectoWebSpring.Modelo.Usuario;
import com.example.ProyectoWebSpring.Repositorio.UsuarioRepositorio;
import com.example.ProyectoWebSpring.Servicio.CarritoServicio;
import com.example.ProyectoWebSpring.Util.JwtUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private CarritoServicio carritoService;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {

        String username = authentication.getName();
        Usuario usuario = usuarioRepositorio.findByUsername(username);

        HttpSession session = request.getSession();
        session.setAttribute("usuarioLogueado", usuario);
        session.setAttribute("rol", usuario.getRol());

        // Sincronizar carrito
        carritoService.syncCarritoFromDBToSession(usuario.getId(), session);

        //  GENERAR TOKEN JWT
        if (authentication.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtUtil.generateToken(userDetails);

            //  Guardamos el token
            session.setAttribute("jwtToken", token);

            // (Opcional) Imprimir en servidor también
            System.out.println("--- TOKEN JWT GENERADO PARA " + username + " ---");
            System.out.println(token);
        }

        response.sendRedirect("/");
    }
}