package com.cotizador.controller;

import com.cotizador.dto.CotizacionForm;
import com.cotizador.dto.ItemForm;
import com.cotizador.model.Cotizacion;
import com.cotizador.model.EstadoCotizacion;
import com.cotizador.model.Usuario;
import com.cotizador.service.CotizacionService;
import com.cotizador.service.PdfService;
import com.cotizador.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/cotizaciones")
public class CotizacionController {

    private final CotizacionService cotizacionService;
    private final UsuarioService usuarioService;
    private final PdfService pdfService;

    public CotizacionController(CotizacionService cotizacionService, UsuarioService usuarioService,
                                PdfService pdfService) {
        this.cotizacionService = cotizacionService;
        this.usuarioService = usuarioService;
        this.pdfService = pdfService;
    }

    private Usuario actual(UserDetails user) {
        return usuarioService.porEmail(user.getUsername());
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UserDetails user,
                         @RequestParam(required = false) String q, Model model) {
        model.addAttribute("cotizaciones", cotizacionService.listar(actual(user), q));
        model.addAttribute("q", q);
        return "cotizaciones/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        CotizacionForm form = new CotizacionForm();
        form.getItems().add(new ItemForm());
        return mostrarFormulario(model, form, null);
    }

    @PostMapping
    public String crear(@AuthenticationPrincipal UserDetails user,
                        @Valid @ModelAttribute("form") CotizacionForm form, BindingResult result,
                        Model model, RedirectAttributes ra) {
        validarFechas(form, result);
        if (result.hasErrors()) return mostrarFormulario(model, form, null);
        Cotizacion c = cotizacionService.crear(form, actual(user));
        ra.addFlashAttribute("ok", "Cotización " + c.getCodigo() + " creada.");
        return "redirect:/cotizaciones/" + c.getId();
    }

    @GetMapping("/{id}")
    public String ver(@AuthenticationPrincipal UserDetails user, @PathVariable Long id, Model model) {
        model.addAttribute("c", cotizacionService.obtener(id, actual(user)));
        return "cotizaciones/detalle";
    }

    @GetMapping("/{id}/editar")
    public String editar(@AuthenticationPrincipal UserDetails user, @PathVariable Long id, Model model) {
        Cotizacion c = cotizacionService.obtener(id, actual(user));
        model.addAttribute("codigo", c.getCodigo());
        return mostrarFormulario(model, cotizacionService.aFormulario(c), id);
    }

    @PostMapping("/{id}")
    public String actualizar(@AuthenticationPrincipal UserDetails user, @PathVariable Long id,
                             @Valid @ModelAttribute("form") CotizacionForm form, BindingResult result,
                             Model model, RedirectAttributes ra) {
        validarFechas(form, result);
        if (result.hasErrors()) return mostrarFormulario(model, form, id);
        Cotizacion c = cotizacionService.actualizar(id, form, actual(user));
        ra.addFlashAttribute("ok", "Cotización " + c.getCodigo() + " actualizada.");
        return "redirect:/cotizaciones/" + id;
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@AuthenticationPrincipal UserDetails user, @PathVariable Long id,
                           RedirectAttributes ra) {
        cotizacionService.eliminar(id, actual(user));
        ra.addFlashAttribute("ok", "Cotización eliminada.");
        return "redirect:/cotizaciones";
    }

    /** Descarga el PDF. Con ?ver=1 se abre en el navegador en vez de descargarse. */
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@AuthenticationPrincipal UserDetails user, @PathVariable Long id,
                                      @RequestParam(defaultValue = "0") int ver) {
        Usuario u = actual(user);
        Cotizacion c = cotizacionService.obtener(id, u);
        byte[] pdf = pdfService.generar(c, u);
        String nombre = c.getCodigo() + ".pdf";
        ContentDisposition cd = (ver == 1 ? ContentDisposition.inline() : ContentDisposition.attachment())
                .filename(nombre, StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, cd.toString())
                .body(pdf);
    }

    private String mostrarFormulario(Model model, CotizacionForm form, Long id) {
        model.addAttribute("form", form);
        model.addAttribute("id", id);
        model.addAttribute("estados", EstadoCotizacion.values());
        return "cotizaciones/formulario";
    }

    private void validarFechas(CotizacionForm f, BindingResult result) {
        if (f.getFechaEmision() != null && f.getFechaValidez() != null
                && f.getFechaValidez().isBefore(f.getFechaEmision())) {
            result.rejectValue("fechaValidez", "rango", "Debe ser igual o posterior a la fecha de emisión");
        }
    }
}
