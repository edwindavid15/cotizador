// Manejo de items dinamicos y calculo de totales en vivo
(function () {
    const tbody = document.querySelector('#tablaItems tbody');
    const btnAgregar = document.getElementById('btnAgregar');
    if (!tbody || !btnAgregar) return;

    const moneda = new Intl.NumberFormat('es-CO', { maximumFractionDigits: 2 });
    const fmt = v => '$ ' + moneda.format(Math.round(v * 100) / 100);
    const num = el => parseFloat(el && el.value) || 0;

    // Renombra los inputs a items[0].campo, items[1].campo... para que Spring los enlace
    function reindexar() {
        tbody.querySelectorAll('tr.fila-item').forEach((fila, i) => {
            fila.querySelectorAll('[data-campo]').forEach(input => {
                const campo = input.dataset.campo;
                input.name = `items[${i}].${campo}`;
                input.id = `items${i}.${campo}`;
            });
        });
        const filas = tbody.querySelectorAll('tr.fila-item');
        filas.forEach(f => f.querySelector('.btn-quitar').disabled = filas.length === 1);
    }

    function recalcular() {
        let subtotal = 0;
        tbody.querySelectorAll('tr.fila-item').forEach(fila => {
            const cant = num(fila.querySelector('[data-campo="cantidad"]'));
            const precio = num(fila.querySelector('[data-campo="precioUnitario"]'));
            const st = Math.round(cant * precio * 100) / 100;
            fila.querySelector('.subtotal-item').textContent = fmt(st);
            subtotal += st;
        });
        const desc = subtotal * num(document.getElementById('descuentoPorcentaje')) / 100;
        const base = subtotal - desc;
        const iva = base * num(document.getElementById('ivaPorcentaje')) / 100;
        document.getElementById('tSubtotal').textContent = fmt(subtotal);
        document.getElementById('tDescuento').textContent = '- ' + fmt(desc);
        document.getElementById('tIva').textContent = fmt(iva);
        document.getElementById('tTotal').textContent = fmt(base + iva);
    }

    btnAgregar.addEventListener('click', () => {
        const modelo = tbody.querySelector('tr.fila-item');
        const nueva = modelo.cloneNode(true);
        nueva.querySelectorAll('input').forEach(i => {
            i.classList.remove('is-invalid');
            i.value = i.dataset.campo === 'cantidad' ? '1' : (i.dataset.campo === 'precioUnitario' ? '0' : '');
        });
        nueva.querySelectorAll('.invalid-feedback').forEach(d => d.textContent = '');
        tbody.appendChild(nueva);
        reindexar();
        recalcular();
        nueva.querySelector('[data-campo="descripcion"]').focus();
    });

    tbody.addEventListener('click', e => {
        const btn = e.target.closest('.btn-quitar');
        if (!btn) return;
        if (tbody.querySelectorAll('tr.fila-item').length > 1) {
            btn.closest('tr').remove();
            reindexar();
            recalcular();
        }
    });

    document.getElementById('formCotizacion').addEventListener('input', e => {
        if (e.target.classList.contains('calc')) recalcular();
    });

    reindexar();
    recalcular();
})();
