package com.cotizador.dto;

import com.cotizador.model.EstadoCotizacion;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CotizacionForm {

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 150)
    private String titulo;

    @NotBlank(message = "El nombre del cliente es obligatorio")
    @Size(max = 150)
    private String clienteNombre;
    @Size(max = 30)
    private String clienteDocumento;
    @Email(message = "Correo no válido")
    @Size(max = 120)
    private String clienteEmail;
    @Size(max = 30)
    private String clienteTelefono;
    @Size(max = 200)
    private String clienteDireccion;

    @NotNull(message = "Fecha requerida")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaEmision = LocalDate.now();

    @NotNull(message = "Fecha requerida")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaValidez = LocalDate.now().plusDays(15);

    @NotNull(message = "Selecciona un estado")
    private EstadoCotizacion estado = EstadoCotizacion.BORRADOR;

    @Size(max = 200)
    private String formaPago;

    @Size(max = 2000)
    private String observaciones;

    @NotNull(message = "Requerido (usa 0 si no aplica)")
    @DecimalMin(value = "0", message = "Mínimo 0%")
    @DecimalMax(value = "100", message = "Máximo 100%")
    private BigDecimal descuentoPorcentaje = BigDecimal.ZERO;

    @NotNull(message = "Requerido (usa 0 si no aplica)")
    @DecimalMin(value = "0", message = "Mínimo 0%")
    @DecimalMax(value = "100", message = "Máximo 100%")
    private BigDecimal ivaPorcentaje = new BigDecimal("19");

    @Valid
    @NotEmpty(message = "Agrega al menos un ítem")
    private List<ItemForm> items = new ArrayList<>();

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }
    public String getClienteDocumento() { return clienteDocumento; }
    public void setClienteDocumento(String clienteDocumento) { this.clienteDocumento = clienteDocumento; }
    public String getClienteEmail() { return clienteEmail; }
    public void setClienteEmail(String clienteEmail) { this.clienteEmail = clienteEmail; }
    public String getClienteTelefono() { return clienteTelefono; }
    public void setClienteTelefono(String clienteTelefono) { this.clienteTelefono = clienteTelefono; }
    public String getClienteDireccion() { return clienteDireccion; }
    public void setClienteDireccion(String clienteDireccion) { this.clienteDireccion = clienteDireccion; }
    public LocalDate getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDate fechaEmision) { this.fechaEmision = fechaEmision; }
    public LocalDate getFechaValidez() { return fechaValidez; }
    public void setFechaValidez(LocalDate fechaValidez) { this.fechaValidez = fechaValidez; }
    public EstadoCotizacion getEstado() { return estado; }
    public void setEstado(EstadoCotizacion estado) { this.estado = estado; }
    public String getFormaPago() { return formaPago; }
    public void setFormaPago(String formaPago) { this.formaPago = formaPago; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public BigDecimal getDescuentoPorcentaje() { return descuentoPorcentaje; }
    public void setDescuentoPorcentaje(BigDecimal descuentoPorcentaje) { this.descuentoPorcentaje = descuentoPorcentaje; }
    public BigDecimal getIvaPorcentaje() { return ivaPorcentaje; }
    public void setIvaPorcentaje(BigDecimal ivaPorcentaje) { this.ivaPorcentaje = ivaPorcentaje; }
    public List<ItemForm> getItems() { return items; }
    public void setItems(List<ItemForm> items) { this.items = items; }
}
