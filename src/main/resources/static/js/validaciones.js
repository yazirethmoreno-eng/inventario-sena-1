/**
 * Validaciones del formulario de productos en el navegador (cliente).
 *
 * Dan retroalimentación inmediata al usuario. Las mismas reglas se validan de
 * nuevo en el servidor con Bean Validation, por lo que la aplicación sigue
 * siendo segura aunque el usuario desactive JavaScript.
 *
 * Autor: YAZIRETH LLERENA
 */
(function () {
    'use strict';

    const formulario = document.getElementById('formulario-producto');
    if (!formulario) {
        return;
    }

    const PATRON_CODIGO = /^[A-Z]{3}-\d{4}$/;
    const PATRON_NOMBRE = /^[A-Za-zÁÉÍÓÚáéíóúÑñÜü0-9 .,\-]*$/;
    const PATRON_PRECIO = /^\d{1,8}(\.\d{1,2})?$/;
    const PATRON_ENTERO = /^\d+$/;

    /** Fecha de hoy en formato aaaa-mm-dd según la hora local. */
    function hoy() {
        const f = new Date();
        const mes = String(f.getMonth() + 1).padStart(2, '0');
        const dia = String(f.getDate()).padStart(2, '0');
        return f.getFullYear() + '-' + mes + '-' + dia;
    }

    /** Reglas por campo: cada una devuelve el mensaje de error o null si es válido. */
    const reglas = {
        codigo: function (v) {
            if (!v.trim()) return 'El código es obligatorio';
            if (!PATRON_CODIGO.test(v.trim())) return 'El código debe tener el formato AAA-0000 (3 letras mayúsculas, guion y 4 números)';
            return null;
        },
        nombre: function (v) {
            const texto = v.trim();
            if (!texto) return 'El nombre es obligatorio';
            if (texto.length < 3 || texto.length > 60) return 'El nombre debe tener entre 3 y 60 caracteres';
            if (!PATRON_NOMBRE.test(texto)) return 'El nombre solo puede contener letras, números, espacios, punto, coma y guion';
            return null;
        },
        categoria: function (v) {
            return v ? null : 'Debe seleccionar una categoría';
        },
        precio: function (v) {
            const texto = v.trim();
            if (!texto) return 'El precio es obligatorio';
            if (!PATRON_PRECIO.test(texto)) return 'El precio debe ser un número válido (máximo 8 enteros y 2 decimales, use punto)';
            if (parseFloat(texto) <= 0) return 'El precio debe ser mayor que cero';
            return null;
        },
        cantidad: function (v) {
            const texto = v.trim();
            if (!texto) return 'La cantidad es obligatoria';
            if (!PATRON_ENTERO.test(texto)) return 'La cantidad debe ser un número entero, sin letras, decimales ni símbolos';
            if (parseInt(texto, 10) > 10000) return 'La cantidad no puede superar 10.000 unidades';
            return null;
        },
        fechaIngreso: function (v) {
            if (!v) return 'La fecha de ingreso es obligatoria';
            if (v > hoy()) return 'La fecha de ingreso no puede ser una fecha futura';
            return null;
        },
        fechaVencimiento: function (v) {
            const ingreso = formulario.querySelector('[data-validar="fechaIngreso"]').value;
            if (v && ingreso && v <= ingreso) return 'La fecha de vencimiento debe ser posterior a la fecha de ingreso';
            return null;
        },
        descripcion: function (v) {
            return v.length > 255 ? 'La descripción no puede superar 255 caracteres' : null;
        }
    };

    /** Muestra u oculta el mensaje de error debajo del campo. */
    function mostrarError(campo, mensaje) {
        const contenedor = campo.closest('.campo');
        let span = contenedor.querySelector('.mensaje-error');
        if (!span) {
            span = document.createElement('span');
            span.className = 'mensaje-error';
            contenedor.appendChild(span);
        }
        span.textContent = mensaje || '';
        campo.classList.toggle('invalido', Boolean(mensaje));
    }

    function validarCampo(campo) {
        const regla = reglas[campo.dataset.validar];
        const mensaje = regla ? regla(campo.value) : null;
        mostrarError(campo, mensaje);
        return !mensaje;
    }

    const campos = formulario.querySelectorAll('[data-validar]');

    campos.forEach(function (campo) {
        campo.addEventListener('blur', function () { validarCampo(campo); });
        campo.addEventListener('change', function () { validarCampo(campo); });
    });

    // El código se convierte a mayúsculas mientras se escribe
    const campoCodigo = formulario.querySelector('[data-validar="codigo"]');
    campoCodigo.addEventListener('input', function () {
        campoCodigo.value = campoCodigo.value.toUpperCase();
    });

    // Contador de caracteres de la descripción
    const descripcion = formulario.querySelector('[data-validar="descripcion"]');
    const contador = document.getElementById('contador-descripcion');
    function actualizarContador() { contador.textContent = descripcion.value.length; }
    descripcion.addEventListener('input', actualizarContador);
    actualizarContador();

    // Antes de enviar se validan todos los campos; si hay errores no se envía
    formulario.addEventListener('submit', function (evento) {
        let todoValido = true;
        campos.forEach(function (campo) {
            if (!validarCampo(campo)) todoValido = false;
        });
        if (!todoValido) {
            evento.preventDefault();
            const primero = formulario.querySelector('.invalido');
            if (primero) primero.focus();
        }
    });
})();
