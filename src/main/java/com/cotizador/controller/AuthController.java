package com.cotizador.controller;

import com.cotizador.dto.RegistroForm;
import com.cotizador.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/cotizaciones";
    }

    @GetMapping("/login")
    public String login(Authentication auth) {
        if (estaLogueado(auth)) return "redirect:/cotizaciones";
        return "auth/login";
    }

    @GetMapping("/registro")
    public String registroForm(Model model, Authentication auth) {
        if (estaLogueado(auth)) return "redirect:/cotizaciones";
        model.addAttribute("form", new RegistroForm());
        return "auth/registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("form") RegistroForm form, BindingResult result,
                            RedirectAttributes ra) {
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmarPassword())) {
            result.rejectValue("confirmarPassword", "noCoincide", "Las contraseñas no coinciden");
        }
        if (form.getEmail() != null && !form.getEmail().isBlank() && usuarioService.existeEmail(form.getEmail())) {
            result.rejectValue("email", "duplicado", "Ya existe una cuenta con este correo");
        }
        if (result.hasErrors()) return "auth/registro";

        usuarioService.registrar(form);
        ra.addFlashAttribute("ok", "Cuenta creada. Ya puedes iniciar sesión.");
        return "redirect:/login";
    }

    /** Endpoint liviano para el health check de Render */
    @GetMapping("/health")
    @ResponseBody
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }

    private boolean estaLogueado(Authentication auth) {
        return auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
    }
}
