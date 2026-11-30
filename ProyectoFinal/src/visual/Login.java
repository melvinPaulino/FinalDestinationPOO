package visual;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.io.File;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;
import logico.Altice;
import logico.Administrativo;
import logico.Comercial;
import logico.Empleado;
import logico.Persona;

public class Login extends JFrame {

	private static final long serialVersionUID = 1L;

	private static final Color AZUL = new Color(0, 96, 254);
	private static final Color AZUL_OSCURO = new Color(0, 72, 200);
	private static final Color TEXTO = new Color(33, 43, 54);
	private static final Color GRIS = new Color(100, 110, 125);
	private static final Color BORDE = new Color(205, 212, 222);
	private static final Color ROJO = new Color(200, 40, 40);

	private static final int MINIMO = 5;
	private static final int MAXIMO = 30;

	private PanelFondo contentPane;
	private PestanaBoton btnAdmin;
	private PestanaBoton btnComercial;
	private JTextArea txtInfo;
	private JLabel lblUsuario;
	private JTextArea txtMensaje;
	private JTextField txtUsuario;
	private JPasswordField txtClave;
	private JCheckBox chkMostrar;
	private BotonRedondeado btnIniciar;
	private JTextField txtNuevoUsuario;
	private JPasswordField txtNuevaClave;
	private JPasswordField txtConfirmarClave;
	private JTextArea txtMensajeInicial;
	private BotonRedondeado btnCrearAdmin;
	private Administrativo adminPendiente;
	private char echoOriginal;
	private Rol rolSeleccionado = Rol.ADMIN;

	// Pestana elegida en el login (solo controla lo que se muestra, no es un dato del sistema)
	private enum Rol {
		ADMIN,
		COMERCIAL
	}

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					// Se cargan los datos guardados (si es la primera vez, no hay archivo y no pasa nada)
					Altice.cargarDatos();
				} catch (IOException | ClassNotFoundException e) {
					JOptionPane.showMessageDialog(null,
							"No se pudo leer el archivo de datos.\n"
									+ "Se guardó una copia en datos/altice.dat.bak. El sistema no iniciará para proteger los datos existentes.\n\n"
									+ "Detalle: " + e.getMessage(),
							"Altice", JOptionPane.WARNING_MESSAGE);
					return;
				}
				try {
					Login frame = new Login();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public Login() {
		setTitle("Altice - Iniciar sesión");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setResizable(false);

		// El area interna mide exactamente 740x740, igual que la imagen de fondo
		contentPane = new PanelFondo("/img/fondo_login.png");
		contentPane.setPreferredSize(new Dimension(740, 740));
		contentPane.setLayout(null);
		setContentPane(contentPane);

		if (Altice.getInstancia().existeAdministrador()) {
			construirInicioNormal();
		} else {
			construirPrimerInicio();
		}

		pack();
		setLocationRelativeTo(null);
	}

	private void construirInicioNormal() {
		// Este modo se muestra después de que existe al menos un administrador guardado.
		btnAdmin = new PestanaBoton("Admin");
		btnAdmin.setBounds(157, 250, 213, 44);
		btnAdmin.addActionListener(e -> cambiarRol(Rol.ADMIN));
		contentPane.add(btnAdmin);

		btnComercial = new PestanaBoton("Comercial");
		btnComercial.setBounds(370, 250, 213, 44);
		btnComercial.addActionListener(e -> cambiarRol(Rol.COMERCIAL));
		contentPane.add(btnComercial);

		txtInfo = crearTextoAjustado(new Font("Segoe UI", Font.PLAIN, 13));
		txtInfo.setBounds(157, 304, 426, 40);
		contentPane.add(txtInfo);

		// ---- Usuario / cedula ----
		lblUsuario = new JLabel("Usuario o cédula");
		lblUsuario.setFont(new Font("Segoe UI", Font.BOLD, 13));
		lblUsuario.setForeground(TEXTO);
		lblUsuario.setBounds(157, 352, 426, 18);
		contentPane.add(lblUsuario);

		txtUsuario = new JTextField();
		txtUsuario.setDocument(new LimitadorDocumento(MAXIMO));
		estilizarCampo(txtUsuario);
		txtUsuario.setBounds(157, 372, 426, 44);
		contentPane.add(txtUsuario);

		// ---- Contrasena ----
		JLabel lblClave = new JLabel("Contraseña");
		lblClave.setFont(new Font("Segoe UI", Font.BOLD, 13));
		lblClave.setForeground(TEXTO);
		lblClave.setBounds(157, 428, 426, 18);
		contentPane.add(lblClave);

		txtClave = new JPasswordField();
		txtClave.setDocument(new LimitadorDocumento(MAXIMO));
		estilizarCampo(txtClave);
		txtClave.setBounds(157, 448, 426, 44);
		contentPane.add(txtClave);
		echoOriginal = txtClave.getEchoChar();

		chkMostrar = new JCheckBox("Mostrar contraseña");
		chkMostrar.setOpaque(false);
		chkMostrar.setFocusPainted(false);
		chkMostrar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		chkMostrar.setForeground(GRIS);
		chkMostrar.setBounds(153, 498, 200, 22);
		chkMostrar.addActionListener(e -> txtClave.setEchoChar(chkMostrar.isSelected() ? (char) 0 : echoOriginal));
		contentPane.add(chkMostrar);

		txtMensaje = crearTextoAjustado(new Font("Segoe UI", Font.BOLD, 12));
		txtMensaje.setForeground(ROJO);
		txtMensaje.setBounds(157, 528, 426, 36);
		contentPane.add(txtMensaje);

		// ---- Boton de inicio de sesion ----
		btnIniciar = new BotonRedondeado("Iniciar sesión", AZUL, Color.WHITE);
		btnIniciar.setBounds(157, 576, 426, 52);
		btnIniciar.addActionListener(e -> iniciarSesion());
		contentPane.add(btnIniciar);
		getRootPane().setDefaultButton(btnIniciar);

		actualizarModo();
	}

	private void construirPrimerInicio() {
		JLabel insignia = new JLabel("CONFIGURACIÓN INICIAL");
		insignia.setFont(new Font("Segoe UI", Font.BOLD, 12));
		insignia.setForeground(AZUL);
		insignia.setBounds(157, 238, 426, 20);
		contentPane.add(insignia);

		JLabel titulo = new JLabel("Crea la cuenta de administrador");
		titulo.setFont(new Font("Segoe UI", Font.BOLD, 21));
		titulo.setForeground(TEXTO);
		titulo.setBounds(157, 262, 426, 30);
		contentPane.add(titulo);

		JTextArea descripcion = crearTextoAjustado(new Font("Segoe UI", Font.PLAIN, 12));
		descripcion.setText("Esta será la cuenta administradora inicial. Desde ella se gestionarán los accesos del sistema.");
		descripcion.setBounds(157, 296, 426, 34);
		contentPane.add(descripcion);

		agregarEtiquetaInicial("Usuario", 340);
		txtNuevoUsuario = new JTextField();
		txtNuevoUsuario.setDocument(new LimitadorDocumento(MAXIMO));
		estilizarCampo(txtNuevoUsuario);
		txtNuevoUsuario.setBounds(157, 356, 426, 38);
		contentPane.add(txtNuevoUsuario);

		agregarEtiquetaInicial("Contraseña", 400);
		txtNuevaClave = new JPasswordField();
		txtNuevaClave.setDocument(new LimitadorDocumento(MAXIMO));
		estilizarCampo(txtNuevaClave);
		txtNuevaClave.setBounds(157, 416, 426, 38);
		contentPane.add(txtNuevaClave);

		agregarEtiquetaInicial("Confirmar contraseña", 460);
		txtConfirmarClave = new JPasswordField();
		txtConfirmarClave.setDocument(new LimitadorDocumento(MAXIMO));
		estilizarCampo(txtConfirmarClave);
		txtConfirmarClave.setBounds(157, 476, 426, 38);
		contentPane.add(txtConfirmarClave);

		JCheckBox chkMostrarNueva = new JCheckBox("Mostrar contraseñas");
		chkMostrarNueva.setOpaque(false);
		chkMostrarNueva.setFocusPainted(false);
		chkMostrarNueva.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		chkMostrarNueva.setForeground(GRIS);
		chkMostrarNueva.setBounds(153, 520, 200, 22);
		char echo = txtNuevaClave.getEchoChar();
		chkMostrarNueva.addActionListener(e -> {
			char caracter = chkMostrarNueva.isSelected() ? (char) 0 : echo;
			txtNuevaClave.setEchoChar(caracter);
			txtConfirmarClave.setEchoChar(caracter);
		});
		contentPane.add(chkMostrarNueva);

		txtMensajeInicial = crearTextoAjustado(new Font("Segoe UI", Font.BOLD, 12));
		txtMensajeInicial.setForeground(ROJO);
		txtMensajeInicial.setBounds(157, 548, 426, 46);
		contentPane.add(txtMensajeInicial);

		btnCrearAdmin = new BotonRedondeado("Crear cuenta e iniciar sesión", AZUL, Color.WHITE);
		btnCrearAdmin.setBounds(157, 606, 426, 48);
		btnCrearAdmin.addActionListener(e -> crearAdministradorInicial());
		contentPane.add(btnCrearAdmin);
		getRootPane().setDefaultButton(btnCrearAdmin);
	}

	private void agregarEtiquetaInicial(String texto, int y) {
		JLabel etiqueta = new JLabel(texto);
		etiqueta.setFont(new Font("Segoe UI", Font.BOLD, 13));
		etiqueta.setForeground(TEXTO);
		etiqueta.setBounds(157, y, 426, 16);
		contentPane.add(etiqueta);
	}

	private void crearAdministradorInicial() {
		String usuario = txtNuevoUsuario.getText().trim();
		String clave = new String(txtNuevaClave.getPassword());
		String confirmacion = new String(txtConfirmarClave.getPassword());

		if (adminPendiente == null) {
			if (usuario.length() < MINIMO || usuario.length() > MAXIMO || usuario.matches("[0-9]+")) {
				mostrarErrorInicial("El usuario debe tener entre 5 y 30 caracteres y no puede ser solo números.");
				txtNuevoUsuario.requestFocusInWindow();
				return;
			}
			if (clave.length() < MINIMO || clave.length() > MAXIMO) {
				mostrarErrorInicial("La contraseña debe tener entre 5 y 30 caracteres.");
				txtNuevaClave.requestFocusInWindow();
				return;
			}
			if (!clave.equals(confirmacion)) {
				mostrarErrorInicial("Las contraseñas no coinciden.");
				txtConfirmarClave.requestFocusInWindow();
				return;
			}
			File carpetaDatos = new File("datos");
			File carpetaComprobacion = carpetaDatos.exists() ? carpetaDatos : carpetaDatos.getAbsoluteFile().getParentFile();
			if (carpetaComprobacion == null || !carpetaComprobacion.isDirectory() || !carpetaComprobacion.canWrite()) {
				mostrarErrorInicial("No se puede guardar el archivo de datos en: " + carpetaDatos.getAbsolutePath());
				return;
			}

			adminPendiente = Altice.getInstancia().registrarAdministradorInicial(usuario, clave);
			if (adminPendiente == null) {
				mostrarErrorInicial("No se pudo crear la cuenta. Puede que ya exista un administrador o ese usuario esté ocupado.");
				return;
			}
		}

		try {
			Altice.getInstancia().guardarDatos();
			dispose();
			new Principal(adminPendiente).setVisible(true);
		} catch (IOException e) {
			btnCrearAdmin.setText("Reintentar guardado e iniciar sesión");
			mostrarErrorInicial("La cuenta quedó pendiente de guardado. Corrige el acceso a datos y vuelve a intentarlo. "
					+ e.getMessage());
		}
	}

	private void mostrarErrorInicial(String mensaje) {
		txtMensajeInicial.setText(mensaje);
	}

	private void cambiarRol(Rol rol) {
		rolSeleccionado = rol;
		actualizarModo();
	}

	// Ajusta los textos segun la pestana elegida y segun si ya existe un administrador
	private void actualizarModo() {
		boolean esAdmin = rolSeleccionado == Rol.ADMIN;
		btnAdmin.setSeleccionada(esAdmin);
		btnComercial.setSeleccionada(!esAdmin);
		txtInfo.setForeground(GRIS);
		txtInfo.setText(esAdmin ? "Acceso de administradores. Ingresa con tu usuario o con tu cédula."
				: "Acceso del personal comercial. Ingresa con tu usuario o con tu cédula.");
		lblUsuario.setText("Usuario o cédula");
		txtMensaje.setText("");
	}

	private void iniciarSesion() {
		String credencial = txtUsuario.getText().trim();
		String clave = new String(txtClave.getPassword());

		if (credencial.length() < MINIMO) {
			mostrarError("El usuario debe tener al menos " + MINIMO + " caracteres.");
			return;
		}
		if (clave.length() < MINIMO || clave.length() > MAXIMO) {
			mostrarError("La contraseña debe tener entre " + MINIMO + " y " + MAXIMO + " caracteres.");
			return;
		}

		Persona sesion = autenticarSegunPestana(credencial, clave);
		if (sesion == null) {
			mostrarError("Usuario, cédula o contraseña incorrectos.");
			txtClave.setText("");
			return;
		}

		dispose();
		new Principal(sesion).setVisible(true);
	}

	// Verifica las credenciales y que la cuenta tenga acceso a la pestana elegida:
	// Admin = empleado con permisos de administrador, Comercial = empleado de tipo Comercial
	private Persona autenticarSegunPestana(String credencial, String clave) {
		Persona persona = Altice.getInstancia().autenticar(credencial, clave);
		if (persona instanceof Empleado) {
			Empleado empleado = (Empleado) persona;
			if (rolSeleccionado == Rol.ADMIN && empleado.isEsAdmin()) {
				return empleado;
			}
			if (rolSeleccionado == Rol.COMERCIAL && empleado instanceof Comercial) {
				return empleado;
			}
		}
		return null;
	}

	// Texto de solo lectura que se ajusta al ancho disponible (varias lineas) y deja ver el fondo
	private JTextArea crearTextoAjustado(Font fuente) {
		JTextArea area = new JTextArea();
		area.setEditable(false);
		area.setFocusable(false);
		area.setOpaque(false);
		area.setLineWrap(true);
		area.setWrapStyleWord(true);
		area.setBorder(null);
		area.setFont(fuente);
		area.setForeground(GRIS);
		return area;
	}

	private void mostrarError(String mensaje) {
		txtMensaje.setText(mensaje);
	}

	private void estilizarCampo(JTextField campo) {
		campo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		campo.setForeground(TEXTO);
		campo.setCaretColor(AZUL);
		bordeCampo(campo, BORDE);
		campo.addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				bordeCampo(campo, AZUL);
			}

			@Override
			public void focusLost(FocusEvent e) {
				bordeCampo(campo, BORDE);
			}
		});
	}

	private void bordeCampo(JTextField campo, Color color) {
		campo.setBorder(BorderFactory.createCompoundBorder(new LineBorder(color, 2, true), new EmptyBorder(0, 12, 0, 12)));
	}

	// Pestana plana: texto con una linea inferior azul cuando esta seleccionada
	private static class PestanaBoton extends JButton {

		private static final long serialVersionUID = 1L;

		private boolean seleccionada;

		PestanaBoton(String texto) {
			super(texto);
			setContentAreaFilled(false);
			setBorderPainted(false);
			setFocusPainted(false);
			setOpaque(false);
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			setSeleccionada(false);
		}

		void setSeleccionada(boolean seleccionada) {
			this.seleccionada = seleccionada;
			setForeground(seleccionada ? AZUL : GRIS);
			setFont(new Font("Segoe UI", seleccionada ? Font.BOLD : Font.PLAIN, 17));
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			if (seleccionada) {
				g.setColor(AZUL);
				g.fillRect(0, getHeight() - 3, getWidth(), 3);
			} else {
				g.setColor(BORDE);
				g.fillRect(0, getHeight() - 1, getWidth(), 1);
			}
		}
	}

	// Limita la cantidad de caracteres de un campo (acepta cualquier caracter)
	private static class LimitadorDocumento extends PlainDocument {

		private static final long serialVersionUID = 1L;

		private final int maximo;

		LimitadorDocumento(int maximo) {
			super();
			this.maximo = maximo;
		}

		@Override
		public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
			if (str == null) {
				return;
			}
			int permitido = maximo - getLength();
			if (permitido <= 0) {
				return;
			}
			if (str.length() > permitido) {
				str = str.substring(0, permitido);
			}
			super.insertString(offs, str, a);
		}
	}

}
