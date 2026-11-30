package visual;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Map;

// Grafica de barras (verticales u horizontales)
public class GraficoBarras extends GraficoBase {

	private static final long serialVersionUID = 1L;

	private final boolean horizontal;
	private final Color colorUnico;

	// colorUnico = null: cada barra usa un color distinto de la paleta
	public GraficoBarras(String titulo, boolean horizontal, Color colorUnico) {
		super(titulo);
		this.horizontal = horizontal;
		this.colorUnico = colorUnico;
	}

	// Redondea el maximo hacia arriba a 1, 2, 5 o 10 por una potencia de 10 (para que las lineas guia queden limpias)
	private static double maximoLimpio(double maximo) {
		double potencia = Math.pow(10, Math.floor(Math.log10(maximo)));
		double[] pasos = { 1, 2, 5, 10 };

		for (double p : pasos) {
			if (maximo <= p * potencia) {
				return p * potencia;
			}
		}
		return 10 * potencia;
	}

	@Override
	protected void dibujar(Graphics2D g2, Rectangle area) {
		ArrayList<Map.Entry<String, Double>> entradas = new ArrayList<>(mostrado.entrySet());
		double maximo = 0;
		for (Map.Entry<String, Double> e : entradas) {
			maximo = Math.max(maximo, e.getValue());
		}
		double tope = maximoLimpio(Math.max(maximo, 1));

		g2.setFont(Estilo.fuente(Font.PLAIN, 12));
		FontMetrics fm = g2.getFontMetrics();

		if (horizontal) {
			dibujarHorizontal(g2, area, entradas, tope, fm);
		} else {
			dibujarVertical(g2, area, entradas, tope, fm);
		}
	}

	private Color colorDe(int i) {
		return colorUnico != null ? colorUnico : Estilo.PALETA[i % Estilo.PALETA.length];
	}

	private void dibujarVertical(Graphics2D g2, Rectangle area, ArrayList<Map.Entry<String, Double>> entradas,
			double tope, FontMetrics fm) {
		int margenIzq = fm.stringWidth(formato(tope)) + 12;
		int margenInf = 24;
		int margenSup = 18;
		int x0 = area.x + margenIzq;
		int ancho = area.width - margenIzq;
		int y0 = area.y + margenSup;
		int alto = area.height - margenSup - margenInf;

		// lineas guia y valores del eje
		for (int i = 0; i <= 4; i++) {
			int y = y0 + alto - (int) (alto * i / 4.0);
			g2.setColor(new Color(232, 236, 244));
			g2.drawLine(x0, y, x0 + ancho, y);
			g2.setColor(Estilo.GRIS);
			String etiqueta = formato(tope * i / 4.0);
			g2.drawString(etiqueta, x0 - 8 - fm.stringWidth(etiqueta), y + 4);
		}

		int n = entradas.size();
		double hueco = ancho / (double) n;
		int anchoBarra = (int) Math.min(56, hueco * 0.58);

		for (int i = 0; i < n; i++) {
			Map.Entry<String, Double> e = entradas.get(i);
			int alturaBarra = (int) (alto * (e.getValue() / tope));
			int x = (int) (x0 + hueco * i + (hueco - anchoBarra) / 2);
			int y = y0 + alto - alturaBarra;

			g2.setColor(colorDe(i));
			if (alturaBarra > 0) {
				g2.fill(new RoundRectangle2D.Double(x, y, anchoBarra, alturaBarra + 6, 8, 8));
				g2.setColor(Color.WHITE);
				g2.fillRect(x - 1, y0 + alto, anchoBarra + 2, 8);
			}

			g2.setColor(Estilo.TEXTO);
			g2.setFont(Estilo.fuente(Font.BOLD, 12));
			String valor = formato(e.getValue());
			g2.drawString(valor, x + (anchoBarra - g2.getFontMetrics().stringWidth(valor)) / 2, y - 5);

			g2.setFont(Estilo.fuente(Font.PLAIN, 12));
			g2.setColor(Estilo.GRIS);
			String texto = recortar(e.getKey(), fm, (int) hueco - 4);
			g2.drawString(texto, (int) (x0 + hueco * i + (hueco - fm.stringWidth(texto)) / 2), y0 + alto + 17);
		}
	}

	private void dibujarHorizontal(Graphics2D g2, Rectangle area, ArrayList<Map.Entry<String, Double>> entradas,
			double tope, FontMetrics fm) {
		int anchoEtiquetas = 0;
		for (Map.Entry<String, Double> e : entradas) {
			anchoEtiquetas = Math.max(anchoEtiquetas, fm.stringWidth(e.getKey()));
		}
		anchoEtiquetas = Math.min(anchoEtiquetas, (int) (area.width * 0.4)) + 12;

		int x0 = area.x + anchoEtiquetas;
		int ancho = area.width - anchoEtiquetas - 46;
		int n = entradas.size();
		double hueco = area.height / (double) n;
		int altoBarra = (int) Math.min(26, hueco * 0.6);

		for (int i = 0; i < n; i++) {
			Map.Entry<String, Double> e = entradas.get(i);
			int y = (int) (area.y + hueco * i + (hueco - altoBarra) / 2);
			int largo = (int) (ancho * (e.getValue() / tope));

			g2.setColor(Estilo.GRIS);
			g2.setFont(Estilo.fuente(Font.PLAIN, 12));
			String texto = recortar(e.getKey(), fm, anchoEtiquetas - 12);
			g2.drawString(texto, area.x, y + altoBarra / 2 + 4);

			g2.setColor(new Color(240, 243, 249));
			g2.fill(new RoundRectangle2D.Double(x0, y, ancho, altoBarra, 8, 8));

			if (largo > 0) {
				g2.setColor(colorDe(i));
				g2.fill(new RoundRectangle2D.Double(x0, y, Math.max(largo, 8), altoBarra, 8, 8));
			}

			g2.setColor(Estilo.TEXTO);
			g2.setFont(Estilo.fuente(Font.BOLD, 12));
			g2.drawString(formato(e.getValue()), x0 + ancho + 8, y + altoBarra / 2 + 4);
		}
	}

}
