package cl.duoc.andescamp.util;

import cl.duoc.andescamp.exception.ValidacionException;
import cl.duoc.andescamp.model.TipoEquipo;

import java.util.regex.Pattern;

/** Validaciones reutilizables; devuelven el dato limpio o lanzan ValidacionException. */
public final class Validaciones {

    private static final Pattern PATRON_CODIGO = Pattern.compile("[A-Z]{3}-\\d{3}");
    private static final Pattern PATRON_RUT = Pattern.compile("(\\d{7,8})([0-9K])");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("\\d{9}");

    private Validaciones() {
    }

    public static String textoObligatorio(String valor, String campo, int maximo) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException(campo + ": es obligatorio.");
        }
        String limpio = valor.trim();
        if (limpio.length() > maximo) {
            throw new ValidacionException(campo + ": debe tener máximo " + maximo + " caracteres.");
        }
        return limpio;
    }

    public static int enteroEnRango(int valor, int minimo, int maximo, String campo) {
        if (valor < minimo || valor > maximo) {
            throw new ValidacionException(campo + ": debe estar entre " + minimo + " y " + maximo + ".");
        }
        return valor;
    }

    public static <T> T opcionObligatoria(T valor, String campo) {
        if (valor == null) {
            throw new ValidacionException(campo + ": debe seleccionar una opción.");
        }
        return valor;
    }

    public static int parsearEntero(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            throw new ValidacionException(campo + ": es obligatorio.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException(campo + ": debe ser un número entero.");
        }
    }

    public static String codigo(String valor, TipoEquipo tipo) {
        opcionObligatoria(tipo, "Tipo de equipo");
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("Código: es obligatorio.");
        }
        String limpio = valor.trim().toUpperCase();
        if (!PATRON_CODIGO.matcher(limpio).matches()) {
            throw new ValidacionException("Código: debe tener formato XXX-000 (por ejemplo " + tipo.getPrefijo() + "-001).");
        }
        if (!limpio.startsWith(tipo.getPrefijo() + "-")) {
            throw new ValidacionException("Código: para " + tipo.getEtiqueta().toLowerCase()
                    + " debe comenzar con " + tipo.getPrefijo() + "-.");
        }
        return limpio;
    }

    public static String rut(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("RUT: es obligatorio.");
        }
        String limpio = valor.replace(".", "").replace("-", "").replace(" ", "").toUpperCase();
        var coincidencia = PATRON_RUT.matcher(limpio);
        if (!coincidencia.matches()) {
            throw new ValidacionException("RUT: formato inválido, use por ejemplo 12.345.678-5.");
        }
        String cuerpo = coincidencia.group(1);
        char digito = coincidencia.group(2).charAt(0);
        if (calcularDigitoVerificador(cuerpo) != digito) {
            throw new ValidacionException("RUT: el dígito verificador no es válido.");
        }
        return cuerpo + "-" + digito;
    }

    public static String telefono(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("Teléfono: es obligatorio.");
        }
        String limpio = valor.trim();
        if (!PATRON_TELEFONO.matcher(limpio).matches()) {
            throw new ValidacionException("Teléfono: debe tener exactamente 9 dígitos.");
        }
        return limpio;
    }

    private static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        return resto == 10 ? 'K' : (char) ('0' + resto);
    }
}
