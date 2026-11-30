package com.cotizador.service;

import com.cotizador.model.Cotizacion;
import com.cotizador.model.ItemCotizacion;
import com.cotizador.model.Usuario;
import com.cotizador.util.Formato;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;

/** Genera el PDF de una cotizacion con OpenPDF. */
@Service
public class PdfService {

    private static final Color PRIMARIO = new Color(30, 64, 120);
    private static final Color GRIS_CLARO = new Color(243, 245, 249);
    private static final Color GRIS_BORDE = new Color(210, 215, 225);
    private static final Color TEXTO_SUAVE = new Color(95, 105, 120);

    private final Font fTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, PRIMARIO);
    private final Font fSub = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, PRIMARIO);
    private final Font fNormal = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.DARK_GRAY);
    private final Font fSuave = FontFactory.getFont(FontFactory.HELVETICA, 8, TEXTO_SUAVE);
    private final Font fNegrita = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.DARK_GRAY);
    private final Font fCabecera = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
    private final Font fTotal = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.WHITE);

    private final Formato fmt;

    public PdfService(Formato fmt) {
        this.fmt = fmt;
    }

    public byte[] generar(Cotizacion c, Usuario p) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.LETTER, 40, 40, 40, 50);
        PdfWriter.getInstance(doc, out);
        doc.addTitle("Cotización " + c.getCodigo());
        doc.addAuthor(p.getNombre());
        doc.open();

        encabezado(doc, c, p);
        datosCliente(doc, c);
        tablaItems(doc, c);
        totales(doc, c);
        condiciones(doc, c);
        firma(doc, p);

        doc.close();
        return out.toByteArray();
    }

    private void encabezado(Document doc, Cotizacion c, Usuario p) {
        PdfPTable t = new PdfPTable(new float[]{60, 40});
        t.setWidthPercentage(100);

        PdfPCell izq = celdaSinBorde();
        izq.addElement(new Paragraph(p.getNombre(), fTitulo));
        if (p.getProfesion() != null) izq.addElement(new Paragraph(p.getProfesion(), fSub));
        StringBuilder contacto = new StringBuilder();
        agregar(contacto, p.getDocumento() != null ? "Doc. " + p.getDocumento() : null);
        agregar(contacto, p.getTelefono());
        agregar(contacto, p.getEmail());
        izq.addElement(new Paragraph(contacto.toString(), fSuave));
        StringBuilder dir = new StringBuilder();
        agregar(dir, p.getDireccion());
        agregar(dir, p.getCiudad());
        if (!dir.isEmpty()) izq.addElement(new Paragraph(dir.toString(), fSuave));
        t.addCell(izq);

        PdfPCell der = celdaSinBorde();
        der.setBackgroundColor(GRIS_CLARO);
        der.setPadding(10);
        Paragraph cot = new Paragraph("COTIZACIÓN", fSub);
        cot.setAlignment(Element.ALIGN_RIGHT);
        der.addElement(cot);
        Paragraph cod = new Paragraph(c.getCodigo(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Color.DARK_GRAY));
        cod.setAlignment(Element.ALIGN_RIGHT);
        der.addElement(cod);
        Paragraph fechas = new Paragraph("Emisión: " + fmt.fecha(c.getFechaEmision())
                + "\nVálida hasta: " + fmt.fecha(c.getFechaValidez()), fNormal);
        fechas.setAlignment(Element.ALIGN_RIGHT);
        der.addElement(fechas);
        t.addCell(der);

        doc.add(t);
        doc.add(separador());
    }

    private void datosCliente(Document doc, Cotizacion c) {
        doc.add(new Paragraph("CLIENTE", fSub));
        PdfPTable t = new PdfPTable(new float[]{50, 50});
        t.setWidthPercentage(100);
        t.setSpacingBefore(4);
        t.addCell(campo("Nombre / Razón social", c.getClienteNombre()));
        t.addCell(campo("Documento / NIT", c.getClienteDocumento()));
        t.addCell(campo("Correo", c.getClienteEmail()));
        t.addCell(campo("Teléfono", c.getClienteTelefono()));
        PdfPCell dir = campo("Dirección", c.getClienteDireccion());
        dir.setColspan(2);
        t.addCell(dir);
        doc.add(t);

        Paragraph asunto = new Paragraph();
        asunto.setSpacingBefore(10);
        asunto.add(new Chunk("Asunto: ", fNegrita));
        asunto.add(new Chunk(c.getTitulo(), fNormal));
        doc.add(asunto);
    }

    private void tablaItems(Document doc, Cotizacion c) {
        PdfPTable t = new PdfPTable(new float[]{6, 46, 10, 10, 14, 14});
        t.setWidthPercentage(100);
        t.setSpacingBefore(10);
        t.setHeaderRows(1);
        for (String h : new String[]{"#", "Descripción", "Unidad", "Cant.", "Vr. unitario", "Subtotal"}) {
            PdfPCell cell = new PdfPCell(new Phrase(h, fCabecera));
            cell.setBackgroundColor(PRIMARIO);
            cell.setPadding(6);
            cell.setBorderColor(PRIMARIO);
            cell.setHorizontalAlignment(h.equals("Descripción") ? Element.ALIGN_LEFT : Element.ALIGN_CENTER);
            t.addCell(cell);
        }
        boolean par = false;
        for (ItemCotizacion i : c.getItems()) {
            Color fondo = par ? GRIS_CLARO : Color.WHITE;
            t.addCell(celdaItem(String.valueOf(i.getOrden()), Element.ALIGN_CENTER, fondo));
            t.addCell(celdaItem(i.getDescripcion(), Element.ALIGN_LEFT, fondo));
            t.addCell(celdaItem(i.getUnidad() == null ? "-" : i.getUnidad(), Element.ALIGN_CENTER, fondo));
            t.addCell(celdaItem(fmt.numero(i.getCantidad()), Element.ALIGN_CENTER, fondo));
            t.addCell(celdaItem(fmt.moneda(i.getPrecioUnitario()), Element.ALIGN_RIGHT, fondo));
            t.addCell(celdaItem(fmt.moneda(i.getSubtotal()), Element.ALIGN_RIGHT, fondo));
            par = !par;
        }
        doc.add(t);
    }

    private void totales(Document doc, Cotizacion c) {
        PdfPTable t = new PdfPTable(new float[]{60, 40});
        t.setWidthPercentage(45);
        t.setHorizontalAlignment(Element.ALIGN_RIGHT);
        t.setSpacingBefore(8);
        filaTotal(t, "Subtotal", c.getSubtotal());
        if (c.getDescuentoPorcentaje().compareTo(BigDecimal.ZERO) > 0) {
            filaTotal(t, "Descuento (" + fmt.numero(c.getDescuentoPorcentaje()) + "%)", c.getDescuentoValor().negate());
        }
        filaTotal(t, "IVA (" + fmt.numero(c.getIvaPorcentaje()) + "%)", c.getIvaValor());

        PdfPCell l = new PdfPCell(new Phrase("TOTAL", fTotal));
        PdfPCell v = new PdfPCell(new Phrase(fmt.moneda(c.getTotal()), fTotal));
        for (PdfPCell cell : new PdfPCell[]{l, v}) {
            cell.setBackgroundColor(PRIMARIO);
            cell.setBorderColor(PRIMARIO);
            cell.setPadding(7);
        }
        v.setHorizontalAlignment(Element.ALIGN_RIGHT);
        t.addCell(l);
        t.addCell(v);
        doc.add(t);
    }

    private void condiciones(Document doc, Cotizacion c) {
        if (c.getFormaPago() == null && c.getObservaciones() == null) return;
        Paragraph titulo = new Paragraph("CONDICIONES Y OBSERVACIONES", fSub);
        titulo.setSpacingBefore(16);
        doc.add(titulo);
        if (c.getFormaPago() != null) {
            Paragraph fp = new Paragraph();
            fp.setSpacingBefore(4);
            fp.add(new Chunk("Forma de pago: ", fNegrita));
            fp.add(new Chunk(c.getFormaPago(), fNormal));
            doc.add(fp);
        }
        if (c.getObservaciones() != null) {
            Paragraph obs = new Paragraph(c.getObservaciones(), fNormal);
            obs.setSpacingBefore(4);
            doc.add(obs);
        }
        Paragraph validez = new Paragraph("Esta cotización es válida hasta el "
                + fmt.fechaLarga(c.getFechaValidez()) + ".", fSuave);
        validez.setSpacingBefore(6);
        doc.add(validez);
    }

    private void firma(Document doc, Usuario p) {
        Paragraph espacio = new Paragraph(" ");
        espacio.setSpacingBefore(40);
        doc.add(espacio);
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(35);
        t.setHorizontalAlignment(Element.ALIGN_LEFT);
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.TOP);
        cell.setBorderColor(Color.GRAY);
        cell.setPaddingTop(4);
        cell.addElement(new Paragraph(p.getNombre(), fNegrita));
        if (p.getProfesion() != null) cell.addElement(new Paragraph(p.getProfesion(), fSuave));
        t.addCell(cell);
        doc.add(t);
    }

    // ---------- utilidades ----------

    private PdfPCell celdaSinBorde() {
        PdfPCell c = new PdfPCell();
        c.setBorder(Rectangle.NO_BORDER);
        return c;
    }

    private PdfPCell campo(String etiqueta, String valor) {
        PdfPCell c = new PdfPCell();
        c.setBorderColor(GRIS_BORDE);
        c.setPadding(5);
        c.addElement(new Paragraph(etiqueta, fSuave));
        c.addElement(new Paragraph(valor == null ? "-" : valor, fNormal));
        return c;
    }

    private PdfPCell celdaItem(String texto, int alineacion, Color fondo) {
        PdfPCell c = new PdfPCell(new Phrase(texto, fNormal));
        c.setHorizontalAlignment(alineacion);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setBackgroundColor(fondo);
        c.setBorderColor(GRIS_BORDE);
        c.setPadding(5);
        return c;
    }

    private void filaTotal(PdfPTable t, String etiqueta, BigDecimal valor) {
        PdfPCell l = new PdfPCell(new Phrase(etiqueta, fNormal));
        PdfPCell v = new PdfPCell(new Phrase(fmt.moneda(valor), fNegrita));
        for (PdfPCell c : new PdfPCell[]{l, v}) {
            c.setBorderColor(GRIS_BORDE);
            c.setPadding(5);
        }
        v.setHorizontalAlignment(Element.ALIGN_RIGHT);
        t.addCell(l);
        t.addCell(v);
    }

    private Paragraph separador() {
        Paragraph p = new Paragraph(" ");
        p.setSpacingAfter(4);
        return p;
    }

    private void agregar(StringBuilder sb, String s) {
        if (s == null || s.isBlank()) return;
        if (!sb.isEmpty()) sb.append("  ·  ");
        sb.append(s);
    }
}
