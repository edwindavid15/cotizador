package com.cotizador.controller;

import com.cotizador.dto.PerfilForm;
import com.cotizador.model.Usuario;
import com.cotizador.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PerfilController {

    private final UsuarioService usuarioService;

    public PerfilController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/perfil")
    public String perfil(@AuthenticationPrincipal UserDetails user, Model model) {
        Usuario u = usuarioService.porEmail(user.getUsername());
        model.addAttribute("form", usuarioService.aFormulario(u));
        model.addAttribute("email", u.getEmail());
        return "perfil";
    }

    @PostMapping("/perfil")
    public String guardar(@AuthenticationPrincipal UserDetails user,
                          @Valid @ModelAttribute("form") PerfilForm form, BindingResult result,
                          Model model, RedirectAttributes ra) {
        Usuario u = usuarioService.porEmail(user.getUsername());
        if (result.hasErrors()) {
            model.addAttribute("email", u.getEmail());
            return "perfil";
        }
        usuarioService.actualizarPerfil(u, form);
        ra.addFlashAttribute("ok", "Perfil actualizado. Estos datos aparecerán en tus PDF.");
        return "redirect:/perfil";
    }
}
