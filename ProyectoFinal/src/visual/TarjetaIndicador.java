package visual;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

// Tarjeta con un numero grande (indicador clave) y una barra de color a la izquierda
public class TarjetaIndicador extends JPanel {

	private static final long serialVersionUID = 1L;

	private final Color acento;
	private final JLabel lblValor;

	public TarjetaIndicador(String titulo, Color acento) {
		this.acento = acento;
		setOpaque(false);
		setLayout(new BorderLayout(0, 4));
		setBorder(new EmptyBorder(14, 22, 14, 14));
		setPreferredSize(new Dimension(180, 84));

		JLabel lblTitulo = new JLabel(titulo);
		lblTitulo.setFont(Estilo.fuente(Font.PLAIN, 13));
		lblTitulo.setForeground(Estilo.GRIS);
		add(lblTitulo, BorderLayout.NORTH);

		lblValor = new JLabel("0");
		lblValor.setFont(Estilo.fuente(Font.BOLD, 26));
		lblValor.setForeground(Estilo.TEXTO);
		add(lblValor, BorderLayout.CENTER);
	}

	public void setValor(String valor) {
		lblValor.setText(valor);
	}

	public String getValor() {
		return lblValor.getText();
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(Color.WHITE);
		g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
		g2.setColor(Estilo.BORDE);
		g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
		g2.setColor(acento);
		g2.fillRoundRect(0, 12, 6, getHeight() - 24, 6, 6);
		g2.dispose();
		super.paintComponent(g);
	}

}
