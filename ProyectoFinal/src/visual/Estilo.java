package visual;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

// Colores, fuentes y estilos compartidos por todas las ventanas, para que se vean iguales
public final class Estilo {

	public static final Color AZUL = new Color(0, 96, 254);
	public static final Color AZUL_OSCURO = new Color(0, 72, 200);
	public static final Color AZUL_CLARO = new Color(228, 238, 255);
	public static final Color FONDO = new Color(243, 246, 251);
	public static final Color TEXTO = new Color(33, 43, 54);
	public static final Color GRIS = new Color(100, 110, 125);
	public static final Color BORDE = new Color(214, 221, 232);
	public static final Color VERDE = new Color(0, 160, 115);
	public static final Color ROJO = new Color(214, 48, 49);
	public static final Color NARANJA = new Color(232, 140, 10);
	public static final Color MORADO = new Color(127, 119, 221);
	public static final Color[] PALETA = { AZUL, VERDE, NARANJA, MORADO, ROJO, new Color(0, 170, 210),
			new Color(120, 126, 140) };

	public enum TipoBoton {
		PRIMARIO, SECUNDARIO, PELIGRO
	}

	private Estilo() {
	}

	public static Font fuente(int estilo, int tamano) {
		return new Font("Segoe UI", estilo, tamano);
	}

	public static BotonRedondeado boton(String texto, TipoBoton tipo) {
		BotonRedondeado boton;

		switch (tipo) {
		case PRIMARIO:
			boton = new BotonRedondeado(texto, AZUL, Color.WHITE);
			break;
		case PELIGRO:
			boton = new BotonRedondeado(texto, new Color(253, 232, 232), ROJO);
			break;
		default:
			boton = new BotonRedondeado(texto, AZUL_CLARO, AZUL_OSCURO);
			break;
		}

		boton.setFont(fuente(Font.BOLD, 13));
		boton.setPreferredSize(new Dimension(Math.max(110, texto.length() * 8 + 34), 38));
		return boton;
	}

	public static String dinero(float valor) {
		NumberFormat formato = NumberFormat.getNumberInstance(Locale.US);
		formato.setMinimumFractionDigits(2);
		formato.setMaximumFractionDigits(2);
		return "RD$ " + formato.format(valor);
	}

	public static String fecha(Date fecha) {
		return fecha == null ? "-" : new SimpleDateFormat("dd/MM/yyyy").format(fecha);
	}

	// Color con el que se resaltan los estados en las tablas (null si el texto no es un estado)
	public static Color colorEstado(String texto) {
		if (texto == null) {
			return null;
		}

		switch (texto.trim().toUpperCase()) {
		case "ACTIVO":
		case "PAGADA":
		case "SÍ":
			return VERDE;
		case "PENDIENTE":
		case "SUSPENDIDO":
			return NARANJA;
		case "VENCIDA":
		case "CANCELADO":
			return ROJO;
		case "INACTIVO":
		case "ANULADA":
			return new Color(140, 148, 160);
		default:
			return null;
		}
	}

	public static void estilizarTabla(JTable tabla) {
		tabla.setRowHeight(34);
		tabla.setShowGrid(false);
		tabla.setIntercellSpacing(new Dimension(0, 0));
		tabla.setFont(fuente(Font.PLAIN, 13));
		tabla.setForeground(TEXTO);
		tabla.setSelectionBackground(AZUL_CLARO);
		tabla.setSelectionForeground(TEXTO);
		tabla.setFillsViewportHeight(true);
		tabla.setDefaultRenderer(Object.class, new RendererTabla());

		JTableHeader cabecera = tabla.getTableHeader();
		cabecera.setReorderingAllowed(false);
		cabecera.setPreferredSize(new Dimension(0, 38));
		cabecera.setDefaultRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco, int fila,
					int columna) {
				JLabel etiqueta = (JLabel) super.getTableCellRendererComponent(t, valor, sel, foco, fila, columna);
				etiqueta.setBackground(new Color(236, 241, 250));
				etiqueta.setForeground(TEXTO);
				etiqueta.setFont(fuente(Font.BOLD, 12));
				etiqueta.setBorder(BorderFactory.createCompoundBorder(
						BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE), new EmptyBorder(0, 12, 0, 12)));
				etiqueta.setHorizontalAlignment(SwingConstants.LEFT);
				return etiqueta;
			}
		});
	}

	// Filas alternadas, margen interno y estados resaltados con color
	private static class RendererTabla extends DefaultTableCellRenderer {

		private static final long serialVersionUID = 1L;

		@Override
		public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada, boolean foco,
				int fila, int columna) {
			JLabel etiqueta = (JLabel) super.getTableCellRendererComponent(tabla, valor, seleccionada, false, fila,
					columna);
			etiqueta.setBorder(new EmptyBorder(0, 12, 0, 12));

			if (!seleccionada) {
				etiqueta.setBackground(fila % 2 == 0 ? Color.WHITE : new Color(248, 250, 254));
			}

			Color colorEstado = colorEstado(valor == null ? null : valor.toString());
			etiqueta.setForeground(colorEstado != null ? colorEstado : TEXTO);
			etiqueta.setFont(fuente(colorEstado != null ? Font.BOLD : Font.PLAIN, 13));
			etiqueta.setHorizontalAlignment(valor instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);
			return etiqueta;
		}
	}

}
