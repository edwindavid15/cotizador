package com.cotizador.controller;

import com.cotizador.repository.UsuarioRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Pone el nombre del profesional en todas las vistas (barra superior). */
@ControllerAdvice
public class GlobalModel {

    private final UsuarioRepository repo;

    public GlobalModel(UsuarioRepository repo) {
        this.repo = repo;
    }

    @ModelAttribute("nombreUsuario")
    public String nombreUsuario(@AuthenticationPrincipal UserDetails user) {
        if (user == null) return null;
        return repo.findByEmailIgnoreCase(user.getUsername()).map(u -> u.getNombre()).orElse(null);
    }
}
