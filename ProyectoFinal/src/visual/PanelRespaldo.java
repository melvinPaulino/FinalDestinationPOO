package visual;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.nio.file.Paths;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import logico.Altice;
import hilos.HilosGuardar;
import red.ClienteRespaldo;

/** Pantalla para guardar el estado local y transmitir altice.dat al servidor TCP. */
public class PanelRespaldo extends JPanel {

	private static final long serialVersionUID = 1L;
	private final JTextField txtHost = new JTextField("127.0.0.1", 20);
	private final JTextField txtPuerto = new JTextField("5050", 8);
	private final JLabel lblEstado = new JLabel("Inicia red.ServidorRespaldo en el equipo que recibirá la copia.");
	private final BotonRedondeado btnEnviar = Estilo.boton("Guardar y enviar respaldo", Estilo.TipoBoton.PRIMARIO);

	public PanelRespaldo() {
		setLayout(new BorderLayout(0, 18));
		setBackground(Estilo.FONDO);
		setBorder(new EmptyBorder(28, 32, 28, 32));

		JPanel encabezado = new JPanel();
		encabezado.setOpaque(false);
		encabezado.setLayout(new javax.swing.BoxLayout(encabezado, javax.swing.BoxLayout.Y_AXIS));
		JLabel titulo = new JLabel("Respaldo por red");
		titulo.setFont(Estilo.fuente(Font.BOLD, 24));
		titulo.setForeground(Estilo.TEXTO);
		JLabel subtitulo = new JLabel("Guarda el estado actual y envía datos/altice.dat a otro equipo.");
		subtitulo.setFont(Estilo.fuente(Font.PLAIN, 14));
		subtitulo.setForeground(Estilo.GRIS);
		encabezado.add(titulo);
		encabezado.add(subtitulo);
		add(encabezado, BorderLayout.NORTH);

		JPanel tarjeta = new JPanel(new GridBagLayout());
		tarjeta.setBackground(java.awt.Color.WHITE);
		tarjeta.setBorder(javax.swing.BorderFactory.createCompoundBorder(
				javax.swing.BorderFactory.createLineBorder(Estilo.BORDE), new EmptyBorder(26, 28, 26, 28)));
		GridBagConstraints c = new GridBagConstraints();
		c.insets = new Insets(8, 8, 8, 8);
		c.anchor = GridBagConstraints.WEST;
		c.fill = GridBagConstraints.HORIZONTAL;
		c.gridx = 0;
		c.gridy = 0;
		JLabel lblHost = new JLabel("Servidor (IP o nombre):");
		lblHost.setFont(Estilo.fuente(Font.BOLD, 13));
		lblHost.setForeground(Estilo.TEXTO);
		tarjeta.add(lblHost, c);
		c.gridx = 1;
		c.weightx = 1;
		tarjeta.add(txtHost, c);
		c.gridx = 0;
		c.gridy = 1;
		c.weightx = 0;
		JLabel lblPuerto = new JLabel("Puerto TCP:");
		lblPuerto.setFont(Estilo.fuente(Font.BOLD, 13));
		lblPuerto.setForeground(Estilo.TEXTO);
		tarjeta.add(lblPuerto, c);
		c.gridx = 1;
		tarjeta.add(txtPuerto, c);
		c.gridx = 0;
		c.gridy = 2;
		c.gridwidth = 2;
		JLabel instrucciones = new JLabel("En el equipo receptor, inicia: java -cp bin red.ServidorRespaldo 5050");
		instrucciones.setFont(Estilo.fuente(Font.PLAIN, 13));
		instrucciones.setForeground(Estilo.GRIS);
		tarjeta.add(instrucciones, c);
		c.gridy = 3;
		lblEstado.setFont(Estilo.fuente(Font.PLAIN, 13));
		lblEstado.setForeground(Estilo.GRIS);
		tarjeta.add(lblEstado, c);
		c.gridy = 4;
		btnEnviar.setPreferredSize(new Dimension(245, 42));
		btnEnviar.addActionListener(e -> guardarYEnviar());
		tarjeta.add(btnEnviar, c);
		add(tarjeta, BorderLayout.CENTER);
	}

	private void guardarYEnviar() {
		String host = txtHost.getText().trim();
		int puerto;
		try {
			puerto = Integer.parseInt(txtPuerto.getText().trim());
		} catch (NumberFormatException e) {
			mostrarError("El puerto debe ser un número entre 1 y 65535.");
			return;
		}
		if (host.isEmpty() || puerto < 1 || puerto > 65535) {
			mostrarError("Escribe una dirección de servidor y un puerto válido.");
			return;
		}

		btnEnviar.setEnabled(false);
		lblEstado.setForeground(Estilo.GRIS);
		lblEstado.setText("Guardando los datos del sistema…");
		boolean iniciado = HilosGuardar.iniciar(hilo -> {
			if (!hilo.isGuardadoExitoso()) {
				mostrarError("No se pudo guardar altice.dat: "
						+ (hilo.getError() == null ? "error desconocido" : hilo.getError().getMessage()));
				btnEnviar.setEnabled(true);
				return;
			}
			lblEstado.setText("Enviando el archivo al servidor…");
			Thread envio = new Thread(() -> enviar(host, puerto), "Hilo-EnviarRespaldo");
			envio.setDaemon(true);
			envio.start();
		});
		if (!iniciado) {
			btnEnviar.setEnabled(true);
			mostrarError("Ya hay un guardado en proceso. Espera a que termine.");
		}
	}

	private void enviar(String host, int puerto) {
		try {
			String nombreRecibido = ClienteRespaldo.enviar(Paths.get("datos", "altice.dat"), host, puerto);
			SwingUtilities.invokeLater(() -> {
				lblEstado.setForeground(Estilo.VERDE);
				lblEstado.setText("Respaldo recibido correctamente: " + nombreRecibido);
				btnEnviar.setEnabled(true);
			});
		} catch (IOException e) {
			SwingUtilities.invokeLater(() -> {
				mostrarError("No se pudo enviar el respaldo: " + e.getMessage());
				btnEnviar.setEnabled(true);
			});
		}
	}

	private void mostrarError(String mensaje) {
		lblEstado.setForeground(Estilo.ROJO);
		lblEstado.setText(mensaje);
	}
}
