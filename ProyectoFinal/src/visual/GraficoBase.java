package visual;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JPanel;
import javax.swing.Timer;

// Base de las graficas: dibuja la tarjeta con su titulo y anima el paso de los valores anteriores a los nuevos
// cada vez que se actualizan los datos. Cada tipo de grafica solo implementa "dibujar".
public abstract class GraficoBase extends JPanel {

	private static final long serialVersionUID = 1L;
	private static final int PASOS = 14;

	private final String titulo;
	private LinkedHashMap<String, Double> objetivo = new LinkedHashMap<>();
	private LinkedHashMap<String, Double> origen = new LinkedHashMap<>();
	protected LinkedHashMap<String, Double> mostrado = new LinkedHashMap<>();
	private boolean moneda;
	private Timer animador;
	private int paso;

	protected GraficoBase(String titulo) {
		this.titulo = titulo;
		setOpaque(false);
	}

	public void setFormatoMoneda(boolean moneda) {
		this.moneda = moneda;
	}

	// Actualiza los datos (la clave es la etiqueta y el valor el numero a graficar) con una pequena animacion
	public void setDatos(Map<String, ? extends Number> nuevos) {
		origen = new LinkedHashMap<>(mostrado);
		objetivo = new LinkedHashMap<>();

		for (Map.Entry<String, ? extends Number> entrada : nuevos.entrySet()) {
			objetivo.put(entrada.getKey(), entrada.getValue().doubleValue());
		}

		if (animador != null) {
			animador.stop();
		}

		paso = 0;
		animador = new Timer(25, e -> {
			paso++;
			double t = Math.min(1.0, paso / (double) PASOS);
			double suave = 1 - Math.pow(1 - t, 3);
			LinkedHashMap<String, Double> actual = new LinkedHashMap<>();

			for (Map.Entry<String, Double> entrada : objetivo.entrySet()) {
				double desde = origen.getOrDefault(entrada.getKey(), 0.0);
				actual.put(entrada.getKey(), desde + (entrada.getValue() - desde) * suave);
			}

			mostrado = actual;
			repaint();

			if (paso >= PASOS) {
				animador.stop();
			}
		});
		animador.start();
	}

	// Valores finales (sin animar)
	public Map<String, Double> getDatos() {
		return new LinkedHashMap<>(objetivo);
	}

	protected String formato(double valor) {
		if (moneda) {
			return String.format("%,.0f", valor);
		}
		return valor == Math.rint(valor) ? String.valueOf((long) valor) : String.format("%.1f", valor);
	}

	protected static String recortar(String texto, FontMetrics fm, int ancho) {
		if (fm.stringWidth(texto) <= ancho) {
			return texto;
		}

		String recortado = texto;
		while (recortado.length() > 1 && fm.stringWidth(recortado + "…") > ancho) {
			recortado = recortado.substring(0, recortado.length() - 1);
		}
		return recortado + "…";
	}

	protected boolean sinDatos() {
		double suma = 0;
		for (double v : mostrado.values()) {
			suma += v;
		}
		return mostrado.isEmpty() || suma <= 0.0001;
	}

	protected void dibujarSinDatos(Graphics2D g2, Rectangle area) {
		g2.setColor(Estilo.GRIS);
		g2.setFont(Estilo.fuente(Font.PLAIN, 13));
		FontMetrics fm = g2.getFontMetrics();
		String texto = "Sin datos todavía";
		g2.drawString(texto, area.x + (area.width - fm.stringWidth(texto)) / 2, area.y + area.height / 2);
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		g2.setColor(Color.WHITE);
		g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
		g2.setColor(Estilo.BORDE);
		g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);

		g2.setColor(Estilo.TEXTO);
		g2.setFont(Estilo.fuente(Font.BOLD, 15));
		g2.drawString(titulo, 20, 30);

		Rectangle area = new Rectangle(20, 46, getWidth() - 40, getHeight() - 62);

		if (sinDatos()) {
			dibujarSinDatos(g2, area);
		} else {
			dibujar(g2, area);
		}

		g2.dispose();
	}

	protected abstract void dibujar(Graphics2D g2, Rectangle area);

}
