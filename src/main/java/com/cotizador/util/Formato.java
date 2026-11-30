package com.cotizador.util;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formatos colombianos. En las vistas se usa como ${@fmt.moneda(valor)}. */
@Component("fmt")
public class Formato {

    private static final Locale CO = Locale.of("es", "CO");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_LARGA = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", CO);

    private static DecimalFormat df(String patron) {
        DecimalFormatSymbols s = new DecimalFormatSymbols(CO);
        s.setGroupingSeparator('.');
        s.setDecimalSeparator(',');
        return new DecimalFormat(patron, s);
    }

    /** $ 1.250.000 (muestra decimales solo si los hay) */
    public String moneda(BigDecimal v) {
        if (v == null) return "$ 0";
        boolean entero = v.stripTrailingZeros().scale() <= 0;
        return "$ " + df(entero ? "#,##0" : "#,##0.00").format(v);
    }

    public String numero(BigDecimal v) {
        if (v == null) return "0";
        return df("#,##0.##").format(v);
    }

    public String fecha(LocalDate d) {
        return d == null ? "" : d.format(FECHA);
    }

    public String fechaLarga(LocalDate d) {
        return d == null ? "" : d.format(FECHA_LARGA);
    }
}
