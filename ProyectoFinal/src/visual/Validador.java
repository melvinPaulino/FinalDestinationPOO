	package visual;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;

// Validaciones de los formularios. Cada metodo devuelve el mensaje de error, o null si el dato es correcto.
public final class Validador {

	private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

	private Validador() {
	}

	public static String soloDigitos(String texto) {
		return texto == null ? "" : texto.replaceAll("[^0-9]", "");
	}

	public static String cedula(String valor) {
		if (soloDigitos(valor).length() != 11) {
			return "La cédula debe tener 11 dígitos.";
		}
		return null;
	}

	// 001-1234567-8
	public static String formatearCedula(String valor) {
		String d = soloDigitos(valor);
		return d.length() == 11 ? d.substring(0, 3) + "-" + d.substring(3, 10) + "-" + d.substring(10) : valor;
	}

	public static String telefono(String valor) {
		if (soloDigitos(valor).length() != 10) {
			return "El teléfono debe tener 10 dígitos.";
		}
		return null;
	}

	public static String correo(String valor) {
		if (!CORREO.matcher(valor).matches()) {
			return "El correo no tiene un formato válido (ejemplo: nombre@correo.com).";
		}
		return null;
	}

	public static String texto(String valor) {
		if (valor.length() < 2) {
			return "Debe tener al menos 2 caracteres.";
		}
		return null;
	}

	// Numero entre el minimo y el maximo
	public static String numero(String valor, float minimo, float maximo) {
		try {
			float n = Float.parseFloat(valor.replace(",", "").trim());
			if (n < minimo || n > maximo) {
				return "Debe estar entre " + formato(minimo) + " y " + formato(maximo) + ".";
			}
			return null;
		} catch (NumberFormatException e) {
			return "Debe ser un número.";
		}
	}

	public static float aFloat(String valor) {
		return Float.parseFloat(valor.replace(",", "").trim());
	}

	// Fecha en formato dd/MM/yyyy
	public static String fecha(String valor) {
		return aFecha(valor) == null ? "La fecha debe tener el formato dd/MM/aaaa (ejemplo: 25/11/2026)." : null;
	}

	public static Date aFecha(String valor) {
		try {
			SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
			formato.setLenient(false);
			return formato.parse(valor.trim());
		} catch (ParseException e) {
			return null;
		}
	}

	public static String entero(String valor, int minimo, int maximo) {
		try {
			int n = Integer.parseInt(valor.trim());
			if (n < minimo || n > maximo) {
				return "Debe estar entre " + minimo + " y " + maximo + ".";
			}
			return null;
		} catch (NumberFormatException e) {
			return "Debe ser un número entero.";
		}
	}

	private static String formato(float n) {
		return n == (long) n ? String.valueOf((long) n) : String.valueOf(n);
	}

}
