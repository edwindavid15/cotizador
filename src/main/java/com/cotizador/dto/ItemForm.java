package com.cotizador.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class ItemForm {

    @NotBlank(message = "Describe el ítem")
    @Size(max = 300)
    private String descripcion;

    @Size(max = 30)
    private String unidad;

    @NotNull(message = "Cantidad requerida")
    @DecimalMin(value = "0.01", message = "La cantidad debe ser mayor a 0")
    private BigDecimal cantidad = BigDecimal.ONE;

    @NotNull(message = "Precio requerido")
    @DecimalMin(value = "0", message = "El precio no puede ser negativo")
    private BigDecimal precioUnitario = BigDecimal.ZERO;

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad; }
    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }
}
