package com.cotizador.service;

import com.cotizador.dto.CotizacionForm;
import com.cotizador.dto.ItemForm;
import com.cotizador.model.Cotizacion;
import com.cotizador.model.ItemCotizacion;
import com.cotizador.model.Usuario;
import com.cotizador.repository.CotizacionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CotizacionService {

    private static final BigDecimal CIEN = new BigDecimal("100");

    private final CotizacionRepository repo;

    public CotizacionService(CotizacionRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<Cotizacion> listar(Usuario usuario, String q) {
        String filtro = (q == null) ? "" : q.trim().toLowerCase();
        return repo.buscar(usuario, filtro);
    }

    /** Solo devuelve la cotizacion si pertenece al usuario; si no, 404. */
    @Transactional(readOnly = true)
    public Cotizacion obtener(Long id, Usuario usuario) {
        return repo.findConItems(id, usuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cotización no encontrada"));
    }

    @Transactional
    public Cotizacion crear(CotizacionForm f, Usuario usuario) {
        Cotizacion c = new Cotizacion();
        c.setUsuario(usuario);
        c.setNumero(repo.maxNumero(usuario) + 1);
        copiar(f, c);
        return repo.save(c);
    }

    @Transactional
    public Cotizacion actualizar(Long id, CotizacionForm f, Usuario usuario) {
        Cotizacion c = obtener(id, usuario);
        copiar(f, c);
        c.setFechaActualizacion(LocalDateTime.now());
        return repo.save(c);
    }

    @Transactional
    public void eliminar(Long id, Usuario usuario) {
        repo.delete(obtener(id, usuario));
    }

    public CotizacionForm aFormulario(Cotizacion c) {
        CotizacionForm f = new CotizacionForm();
        f.setTitulo(c.getTitulo());
        f.setClienteNombre(c.getClienteNombre());
        f.setClienteDocumento(c.getClienteDocumento());
        f.setClienteEmail(c.getClienteEmail());
        f.setClienteTelefono(c.getClienteTelefono());
        f.setClienteDireccion(c.getClienteDireccion());
        f.setFechaEmision(c.getFechaEmision());
        f.setFechaValidez(c.getFechaValidez());
        f.setEstado(c.getEstado());
        f.setFormaPago(c.getFormaPago());
        f.setObservaciones(c.getObservaciones());
        f.setDescuentoPorcentaje(c.getDescuentoPorcentaje());
        f.setIvaPorcentaje(c.getIvaPorcentaje());
        for (ItemCotizacion i : c.getItems()) {
            ItemForm it = new ItemForm();
            it.setDescripcion(i.getDescripcion());
            it.setUnidad(i.getUnidad());
            it.setCantidad(i.getCantidad());
            it.setPrecioUnitario(i.getPrecioUnitario());
            f.getItems().add(it);
        }
        return f;
    }

    private void copiar(CotizacionForm f, Cotizacion c) {
        c.setTitulo(f.getTitulo().trim());
        c.setClienteNombre(f.getClienteNombre().trim());
        c.setClienteDocumento(UsuarioService.limpiar(f.getClienteDocumento()));
        c.setClienteEmail(UsuarioService.limpiar(f.getClienteEmail()));
        c.setClienteTelefono(UsuarioService.limpiar(f.getClienteTelefono()));
        c.setClienteDireccion(UsuarioService.limpiar(f.getClienteDireccion()));
        c.setFechaEmision(f.getFechaEmision());
        c.setFechaValidez(f.getFechaValidez());
        c.setEstado(f.getEstado());
        c.setFormaPago(UsuarioService.limpiar(f.getFormaPago()));
        c.setObservaciones(UsuarioService.limpiar(f.getObservaciones()));
        c.setDescuentoPorcentaje(f.getDescuentoPorcentaje());
        c.setIvaPorcentaje(f.getIvaPorcentaje());

        // Reemplaza los items (orphanRemoval borra los anteriores)
        c.getItems().clear();
        int orden = 1;
        for (ItemForm it : f.getItems()) {
            ItemCotizacion item = new ItemCotizacion();
            item.setOrden(orden++);
            item.setDescripcion(it.getDescripcion().trim());
            item.setUnidad(UsuarioService.limpiar(it.getUnidad()));
            item.setCantidad(it.getCantidad());
            item.setPrecioUnitario(it.getPrecioUnitario());
            c.addItem(item);
        }
        calcularTotales(c);
    }

    /**
     * subtotal = suma(cantidad x precio)
     * descuento = subtotal x %descuento
     * IVA = (subtotal - descuento) x %IVA
     * total = subtotal - descuento + IVA
     */
    public static void calcularTotales(Cotizacion c) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (ItemCotizacion i : c.getItems()) {
            BigDecimal st = i.getCantidad().multiply(i.getPrecioUnitario()).setScale(2, RoundingMode.HALF_UP);
            i.setSubtotal(st);
            subtotal = subtotal.add(st);
        }
        BigDecimal descuento = subtotal.multiply(c.getDescuentoPorcentaje())
                .divide(CIEN, 2, RoundingMode.HALF_UP);
        BigDecimal base = subtotal.subtract(descuento);
        BigDecimal iva = base.multiply(c.getIvaPorcentaje()).divide(CIEN, 2, RoundingMode.HALF_UP);

        c.setSubtotal(subtotal);
        c.setDescuentoValor(descuento);
        c.setIvaValor(iva);
        c.setTotal(base.add(iva));
    }
}
