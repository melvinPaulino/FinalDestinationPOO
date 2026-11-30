package visual;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.Map;

// Grafica circular: pastel completo o dona (con un hueco al centro donde se muestra el total)
public class GraficoPastel extends GraficoBase {

	private static final long serialVersionUID = 1L;

	private final boolean dona;

	public GraficoPastel(String titulo, boolean dona) {
		super(titulo);
		this.dona = dona;
	}

	@Override
	protected void dibujar(Graphics2D g2, Rectangle area) {
		ArrayList<Map.Entry<String, Double>> entradas = new ArrayList<>(mostrado.entrySet());
		double total = 0;
		for (Map.Entry<String, Double> e : entradas) {
			total += e.getValue();
		}

		int diametro = Math.min(area.height, (int) (area.width * 0.52));
		int cx = area.x + 6;
		int cy = area.y + (area.height - diametro) / 2;

		// porciones, empezando arriba y en el sentido de las agujas del reloj
		double inicio = 90;
		for (int i = 0; i < entradas.size(); i++) {
			double extension = 360 * entradas.get(i).getValue() / total;
			g2.setColor(Estilo.PALETA[i % Estilo.PALETA.length]);
			g2.fill(new Arc2D.Double(cx, cy, diametro, diametro, inicio, -extension, Arc2D.PIE));
			inicio -= extension;
		}

		// separacion blanca entre porciones
		g2.setColor(Color.WHITE);
		g2.setStroke(new BasicStroke(2f));
		inicio = 90;
		for (int i = 0; i < entradas.size(); i++) {
			double extension = 360 * entradas.get(i).getValue() / total;
			if (extension > 0.5 && entradas.size() > 1) {
				double radianes = Math.toRadians(inicio);
				g2.drawLine(cx + diametro / 2, cy + diametro / 2,
						(int) (cx + diametro / 2 + Math.cos(radianes) * diametro / 2),
						(int) (cy + diametro / 2 - Math.sin(radianes) * diametro / 2));
			}
			inicio -= extension;
		}

		if (dona) {
			int hueco = (int) (diametro * 0.58);
			g2.setColor(Color.WHITE);
			g2.fill(new Ellipse2D.Double(cx + (diametro - hueco) / 2.0, cy + (diametro - hueco) / 2.0, hueco, hueco));

			g2.setColor(Estilo.TEXTO);
			g2.setFont(Estilo.fuente(Font.BOLD, 22));
			FontMetrics fm = g2.getFontMetrics();
			String texto = formato(total);
			g2.drawString(texto, cx + (diametro - fm.stringWidth(texto)) / 2, cy + diametro / 2 + 2);
			g2.setFont(Estilo.fuente(Font.PLAIN, 12));
			g2.setColor(Estilo.GRIS);
			fm = g2.getFontMetrics();
			g2.drawString("Total", cx + (diametro - fm.stringWidth("Total")) / 2, cy + diametro / 2 + 20);
		}

		// leyenda a la derecha
		int xLeyenda = cx + diametro + 28;
		int altoFila = 26;
		int yLeyenda = area.y + (area.height - altoFila * entradas.size()) / 2 + 4;

		for (int i = 0; i < entradas.size(); i++) {
			Map.Entry<String, Double> e = entradas.get(i);
			int y = yLeyenda + i * altoFila;

			g2.setColor(Estilo.PALETA[i % Estilo.PALETA.length]);
			g2.fillRoundRect(xLeyenda, y, 12, 12, 4, 4);

			g2.setFont(Estilo.fuente(Font.PLAIN, 13));
			g2.setColor(Estilo.TEXTO);
			FontMetrics fm = g2.getFontMetrics();
			int anchoDisponible = area.x + area.width - xLeyenda - 22;
			String detalle = formato(e.getValue()) + "  (" + Math.round(100 * e.getValue() / total) + "%)";
			int anchoDetalle = fm.stringWidth(detalle);
			g2.drawString(recortar(e.getKey(), fm, Math.max(30, anchoDisponible - anchoDetalle - 8)), xLeyenda + 20,
					y + 11);

			g2.setFont(Estilo.fuente(Font.BOLD, 13));
			g2.drawString(detalle, area.x + area.width - g2.getFontMetrics().stringWidth(detalle), y + 11);
		}
	}

}
