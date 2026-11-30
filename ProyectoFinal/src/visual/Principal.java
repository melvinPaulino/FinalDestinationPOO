package visual;

import java.awt.BorderLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.ContainerAdapter;
import java.awt.event.ContainerEvent;
import java.util.Date;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import logico.Empleado;
import logico.Persona;
import hilos.HiloMorosidad;
import hilos.HilosFacturacion;
import hilos.HilosGuardar;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

import visual.PanelClientes;
import visual.PanelContratos;
import visual.PanelComercial;
import visual.PanelServicio;

import visual.PanelGestionClientes;
import visual.PanelGestionComerciales;
import visual.PanelGestionPlan;
import visual.PanelGestionServicio;
import visual.PanelGestionContrato;
import java.awt.BorderLayout;

import java.awt.Component;
import javax.swing.UIManager;

public class Principal extends JFrame {

	private static final long serialVersionUID = 1L;

	private JPanel contentPane;
	private Persona sesion;
	private static HiloMorosidad hiloMorosidad;
	private JPanel panelCentral;
	private JPanel panelInicio;
	private PanelDashboard panelDashboard;

	public static void main(String[] args) {
		Login.main(args);
	}

	public Principal() {
		this(null);
	}

	/**
	 * Create the frame.
	 */

	public Principal(Persona sesion) {
		this.sesion = sesion;

		if (hiloMorosidad == null || !hiloMorosidad.isAlive()) { // Esto crea el hilo si todavía no existe o si ya
																	// terminó, y luego lo inicia.
			hiloMorosidad = new HiloMorosidad(24L * 60 * 60 * 1000);
			hiloMorosidad.start();
		}

		setForeground(Color.WHITE);
		setFont(null);
		setBackground(new Color(105, 105, 105));
		setTitle(sesion == null ? "Altice" : "Altice - " + sesion.getUsuario() + " (" + nombreRol() + ")");

		// El boton de cerrar de la ventana (la X) guarda los datos antes de salir
		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				salir();
			}
		});

		setMinimumSize(new Dimension(1024, 700));
		setSize(1440, 900);
		setExtendedState(JFrame.MAXIMIZED_BOTH);
		setLocationRelativeTo(null);
		Point p = getLocation();
		setLocation(Math.max(p.x, 0), Math.max(p.y, 0));

		JMenuBar menuBar = new JMenuBar();
		setJMenuBar(menuBar);

		// Opción para regresar a la pantalla principal
		JMenuItem menuPrincipal = new JMenuItem("Menú principal");
		menuPrincipal.addActionListener(e -> mostrarMenuPrincipal());
		menuBar.add(menuPrincipal);

		JMenuItem menuDashboard = new JMenuItem("Dashboard");
		menuDashboard.addActionListener(e -> mostrarDashboard());
		menuBar.add(menuDashboard);

		JMenu mnNewMenu = new JMenu("Clientes");
		mnNewMenu.setBackground(new Color(128, 0, 128));
		mnNewMenu.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 12));
		menuBar.add(mnNewMenu);

		JMenuItem mntmNewMenuItem = new JMenuItem("Registrar un Cliente");
		mntmNewMenuItem.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {

				PanelClientes panel = new PanelClientes();

				panelCentral.removeAll();
				panelCentral.add(panel, BorderLayout.CENTER);

				panelCentral.revalidate();
				panelCentral.repaint();
			}
		});
		mnNewMenu.add(mntmNewMenuItem);

		JMenuItem mntmNewMenuItem_1 = new JMenuItem("Consultar un Cliente");

		mntmNewMenuItem_1.addActionListener(e -> {
			mostrarPanelGestionClientes();
		});

		mnNewMenu.add(mntmNewMenuItem_1);
		JMenu EmpleadosMenu_1_1 = new JMenu("Empleados");
		EmpleadosMenu_1_1.setFont(new Font("Dialog", Font.BOLD | Font.ITALIC, 12));
		EmpleadosMenu_1_1.setBackground(new Color(139, 0, 139));
		menuBar.add(EmpleadosMenu_1_1);

		JMenuItem mntmRegistrarUnEmpleado = new JMenuItem("Registrar un Empleado");
		mntmRegistrarUnEmpleado.addActionListener(e -> mostrarPanelPersonal());
		EmpleadosMenu_1_1.add(mntmRegistrarUnEmpleado);

		JMenuItem mntmConsultarEmpleados = new JMenuItem("Consultar empleados");
		mntmConsultarEmpleados.addActionListener(e -> mostrarPanelPersonal());
		EmpleadosMenu_1_1.add(mntmConsultarEmpleados);

		JMenu trabajadorMenu = new JMenu("Trabajadores");
		trabajadorMenu.setFont(new Font("Dialog", Font.BOLD | Font.ITALIC, 12));
		trabajadorMenu.setBackground(new Color(139, 0, 139));
		menuBar.add(trabajadorMenu);

		JMenuItem mntmRegistrarUnTrabajador = new JMenuItem("Registrar un Trabajador");
		mntmRegistrarUnTrabajador.addActionListener(e -> mostrarPanelPersonal());
		trabajadorMenu.add(mntmRegistrarUnTrabajador);

		JMenuItem mntmConsultarUnTrabajador = new JMenuItem("Consultar un Trabajador");
		mntmConsultarUnTrabajador.addActionListener(e -> mostrarPanelPersonal());
		trabajadorMenu.add(mntmConsultarUnTrabajador);

		JMenu comercialMenu_1 = new JMenu("Comerciales");
		comercialMenu_1.setFont(new Font("Dialog", Font.BOLD | Font.ITALIC, 12));
		comercialMenu_1.setBackground(new Color(139, 0, 139));
		menuBar.add(comercialMenu_1);

		JMenuItem mntmRegistrarUnComercial = new JMenuItem("Registrar un comercial");

		mntmRegistrarUnComercial.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {

				PanelComercial panel = new PanelComercial();

				panelCentral.removeAll();
				panelCentral.add(panel, BorderLayout.CENTER);

				panelCentral.revalidate();
				panelCentral.repaint();
			}

		});

		comercialMenu_1.add(mntmRegistrarUnComercial);

		JMenuItem mntmConsultarUnComercial = new JMenuItem("Consultar comerciales");

		mntmConsultarUnComercial.addActionListener(e -> {
			mostrarPanelGestionComerciales();
		});

		comercialMenu_1.add(mntmConsultarUnComercial);

		JMenu AdministradoresMenu = new JMenu("Administradores");
		AdministradoresMenu.setBackground(new Color(139, 0, 139));
		AdministradoresMenu.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 12));
		menuBar.add(AdministradoresMenu);

		JMenuItem registerAdmin = new JMenuItem("Registrar un administrador");
		registerAdmin.addActionListener(e -> mostrarPanelPersonal());
		AdministradoresMenu.add(registerAdmin);

		JMenuItem consultarAdmin = new JMenuItem("Consultar un administrador");
		consultarAdmin.addActionListener(e -> mostrarPanelPersonal());
		AdministradoresMenu.add(consultarAdmin);

		JMenu planesMenu = new JMenu("Planes");
		planesMenu.setFont(new Font("Dialog", Font.BOLD | Font.ITALIC, 12));
		planesMenu.setBackground(new Color(139, 0, 139));
		menuBar.add(planesMenu);

		JMenuItem mntmRegistrarUnPlan = new JMenuItem("Registrar un plan");

		mntmRegistrarUnPlan.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {

				PanelPlan panel = new PanelPlan();

				panelCentral.removeAll();
				panelCentral.add(panel, BorderLayout.CENTER);
				panelCentral.revalidate();
				panelCentral.repaint();

			}
		});

		planesMenu.add(mntmRegistrarUnPlan);

		JMenuItem mntmConsultarPlanes = new JMenuItem("Consultar planes");

		mntmConsultarPlanes.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {

				PanelGestionPlan panel = new PanelGestionPlan();

				panelCentral.removeAll();
				panelCentral.setLayout(new BorderLayout());
				panelCentral.add(panel, BorderLayout.CENTER);

				panelCentral.revalidate();
				panelCentral.repaint();
			}

		});

		planesMenu.add(mntmConsultarPlanes);

		JMenu serviciosMenu = new JMenu("Servicios");
		serviciosMenu.setFont(new Font("Dialog", Font.BOLD | Font.ITALIC, 12));
		serviciosMenu.setBackground(new Color(139, 0, 139));
		menuBar.add(serviciosMenu);

		JMenuItem mntmRegistrarUnServicio = new JMenuItem("Registrar un servicio");
		mntmRegistrarUnServicio.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				PanelServicio panel = new PanelServicio();
				panelCentral.removeAll();
				panelCentral.add(panel, BorderLayout.CENTER);
				panelCentral.revalidate();
				panelCentral.repaint();
			}
		});
		serviciosMenu.add(mntmRegistrarUnServicio);

		JMenuItem mntmConsultarServicios = new JMenuItem("Consultar servicios");

		mntmConsultarServicios.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {

				PanelGestionServicio panel = new PanelGestionServicio();

				panelCentral.removeAll();
				panelCentral.setLayout(new BorderLayout());
				panelCentral.add(panel, BorderLayout.CENTER);

				panelCentral.revalidate();
				panelCentral.repaint();
			}

		});

		serviciosMenu.add(mntmConsultarServicios);
		JMenu mnNewMenu_1 = new JMenu("Facturas");
		mnNewMenu_1.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 12));
		mnNewMenu_1.setBackground(new Color(139, 0, 139));
		menuBar.add(mnNewMenu_1);

		JMenuItem mntmNewMenuItem_2 = new JMenuItem("Facturar Contrato");
		mntmNewMenuItem_2.addActionListener(e -> {

			mntmNewMenuItem_2.setEnabled(false);

			boolean iniciado = HilosFacturacion.iniciar(new Date(), 15,

					error -> SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog( // hace que el aviso final
																								// se ejecute en el hilo
																								// de la interfaz
																								// gráfica, que es donde
																								// Swing espera que se
																								// actualicen las
																								// ventanas y se
																								// muestren los
																								// mensajes.
							this, "Ocurrió un error al generar las facturas:\n" + error.getMessage(),
							"Error de facturación", JOptionPane.ERROR_MESSAGE)),

					() -> SwingUtilities.invokeLater(() -> {
						mntmNewMenuItem_2.setEnabled(true);

						JOptionPane.showMessageDialog(this, "El proceso de facturación terminó.", "Facturación",
								JOptionPane.INFORMATION_MESSAGE);
					}));

			if (iniciado) {
				JOptionPane.showMessageDialog(this, "Se inició el proceso de facturación.", "Facturación",
						JOptionPane.INFORMATION_MESSAGE);
			} else {
				mntmNewMenuItem_2.setEnabled(true);

				JOptionPane.showMessageDialog(this, "Ya hay un proceso de facturación en ejecución.", "Facturación",
						JOptionPane.WARNING_MESSAGE);
			}
		});
		mnNewMenu_1.add(mntmNewMenuItem_2);

		JMenuItem mntmNewMenuItem_3 = new JMenuItem("Consultar una Factura");
		mntmNewMenuItem_3.addActionListener(e -> mostrarPanelFacturas("Todas", false));
		mnNewMenu_1.add(mntmNewMenuItem_3);

		JMenu contratosMenu = new JMenu("Contratos");
		contratosMenu.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 12));
		contratosMenu.setBackground(new Color(139, 0, 139));
		menuBar.add(contratosMenu);

		JMenuItem mntmRegistrarUnContrato = new JMenuItem("Registrar un contrato");
		contratosMenu.add(mntmRegistrarUnContrato);

		mntmRegistrarUnContrato.addActionListener(e -> {
			PanelContratos panel = new PanelContratos();

			panelCentral.removeAll();
			panelCentral.add(panel, BorderLayout.CENTER);

			panelCentral.revalidate();
			panelCentral.repaint();
		});

		JMenuItem mntmConsultarContratos = new JMenuItem("Consultar contratos");
		mntmConsultarContratos.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {

				PanelGestionContrato panel = new PanelGestionContrato();

				panelCentral.removeAll();
				panelCentral.setLayout(new BorderLayout());
				panelCentral.add(panel, BorderLayout.CENTER);

				panelCentral.revalidate();
				panelCentral.repaint();
			}
		});
		contratosMenu.add(mntmConsultarContratos);

		JMenu consultasMenu = new JMenu("Consultas");
		consultasMenu.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 12));
		consultasMenu.setBackground(new Color(139, 0, 139));
		menuBar.add(consultasMenu);

		JMenuItem mntmFacturasPendientes = new JMenuItem("Facturas pendientes");
		mntmFacturasPendientes.addActionListener(e -> mostrarPanelFacturas("Pendientes", false));
		consultasMenu.add(mntmFacturasPendientes);

		JMenuItem mntmContratosPorEstado = new JMenuItem("Contratos por estado");
		mntmContratosPorEstado.addActionListener(e -> mostrarPanel(new PanelGestionContrato()));
		consultasMenu.add(mntmContratosPorEstado);

		JMenu reportesMenu = new JMenu("Reportes");
		reportesMenu.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 12));
		reportesMenu.setBackground(new Color(139, 0, 139));
		menuBar.add(reportesMenu);

		JMenuItem mntmReportePorPeriodo = new JMenuItem("Reporte por período");
		mntmReportePorPeriodo.addActionListener(e -> mostrarPanelFacturas("Todas", true));
		reportesMenu.add(mntmReportePorPeriodo);

		JMenuItem mntmReportePorLocal = new JMenuItem("Reporte por local");
		mntmReportePorLocal.addActionListener(e -> JOptionPane.showMessageDialog(this,
				"El modelo actual no registra sucursales o locales. Para generar este reporte habría que ampliar el modelo de datos y su persistencia.",
				"Reporte por local", JOptionPane.INFORMATION_MESSAGE));
		reportesMenu.add(mntmReportePorLocal);

		JMenuItem menuRespaldo = new JMenuItem("Respaldo por red");
		menuRespaldo.addActionListener(e -> mostrarPanel(new PanelRespaldo()));
		menuBar.add(menuRespaldo);

		// Aplicar el nuevo diseño visual a toda la barra de menú
		estilizarMenuBar(menuBar);

		contentPane = new JPanel();
		contentPane.setBackground(new Color(112, 128, 144));
		contentPane.setBorder(new MatteBorder(5, 5, 5, 5, new Color(245, 245, 220)));
		contentPane.setLayout(new BorderLayout(0, 0));
		setContentPane(contentPane);

		// Panel central donde se mostrarán las diferentes pantallas
		panelCentral = new JPanel();
		panelCentral.setLayout(new BorderLayout(0, 0));
		panelCentral.addContainerListener(new ContainerAdapter() {
			@Override
			public void componentRemoved(ContainerEvent e) {
				if (e.getChild() instanceof PanelDashboard) {
					((PanelDashboard) e.getChild()).detener();
					if (panelDashboard == e.getChild()) {
						panelDashboard = null;
					}
				}
			}
		});

		// Se conserva la imagen original del menú principal
		panelInicio = new PanelFondo("/img/fondo_main.png");
		panelInicio.setLayout(null);

		panelCentral.add(panelInicio, BorderLayout.CENTER);
		contentPane.add(panelCentral, BorderLayout.CENTER);

		// Barra inferior: datos de la sesion y boton de cerrar sesion
		JPanel barraInferior = new JPanel();
		barraInferior.setBackground(new Color(0, 96, 254));
		barraInferior.setBorder(new EmptyBorder(10, 24, 10, 24));
		barraInferior.setLayout(new BorderLayout(0, 0));
		contentPane.add(barraInferior, BorderLayout.SOUTH);

		JLabel lblSesion = new JLabel(
				sesion == null ? "Sin sesión" : "Sesión iniciada: " + sesion.getUsuario() + "  |  " + nombreRol());
		lblSesion.setForeground(Color.WHITE);
		lblSesion.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		barraInferior.add(lblSesion, BorderLayout.WEST);

		BotonRedondeado btnCerrarSesion = new BotonRedondeado("Cerrar sesión", Color.WHITE, new Color(0, 96, 254));
		btnCerrarSesion.setPreferredSize(new Dimension(170, 42));
		btnCerrarSesion.addActionListener(e -> cerrarSesion());
		barraInferior.add(btnCerrarSesion, BorderLayout.EAST);
	}

	private void mostrarMenuPrincipal() {

		panelCentral.removeAll();

		panelCentral.add(panelInicio, BorderLayout.CENTER);

		panelCentral.revalidate();
		panelCentral.repaint();
	}

	private void mostrarDashboard() {
		panelDashboard = new PanelDashboard();
		mostrarPanel(panelDashboard);
	}

	private void mostrarPanel(java.awt.Component panel) {
		panelCentral.removeAll();
		panelCentral.setLayout(new BorderLayout());
		panelCentral.add(panel, BorderLayout.CENTER);
		panelCentral.revalidate();
		panelCentral.repaint();
	}

	private void mostrarPanelPersonal() {
		PanelPersonal panel = new PanelPersonal(sesion);
		panel.setSoloLectura(!esAdministrador());
		mostrarPanel(panel);
	}

	private void mostrarPanelFacturas(String estado, boolean aplicarPeriodo) {
		PanelFacturas panel = new PanelFacturas(estado, aplicarPeriodo);
		panel.setSoloLectura(!esAdministrador());
		mostrarPanel(panel);
	}

	private void estilizarMenuBar(JMenuBar menuBar) {

		Color AZUL_OSCURO = new Color(13, 71, 161);
		Color AZUL_CLARO = new Color(227, 242, 253);
		Color BLANCO = Color.WHITE;
		Color BORDE = new Color(210, 222, 235);

		menuBar.setOpaque(true);
		menuBar.setBackground(BLANCO);
		menuBar.setBorder(new MatteBorder(0, 0, 1, 0, BORDE));
		menuBar.setPreferredSize(new Dimension(menuBar.getPreferredSize().width, 48));

		UIManager.put("Menu.selectionBackground", AZUL_CLARO);
		UIManager.put("Menu.selectionForeground", AZUL_OSCURO);
		UIManager.put("MenuItem.selectionBackground", AZUL_CLARO);
		UIManager.put("MenuItem.selectionForeground", AZUL_OSCURO);

		for (Component componente : menuBar.getComponents()) {

			if (componente instanceof JMenu) {

				estilizarMenu((JMenu) componente, AZUL_OSCURO, AZUL_CLARO, BLANCO, BORDE);

			} else if (componente instanceof JMenuItem) {

				JMenuItem item = (JMenuItem) componente;

				item.setOpaque(true);
				item.setBackground(BLANCO);
				item.setForeground(AZUL_OSCURO);
				item.setFont(new Font("Segoe UI", Font.BOLD, 13));
				item.setBorder(new EmptyBorder(0, 12, 0, 12));
			}
		}
	}

	private void mostrarPanelGestionComerciales() {

		panelCentral.removeAll();

		panelCentral.add(new PanelGestionComerciales(), BorderLayout.CENTER);

		panelCentral.revalidate();
		panelCentral.repaint();
	}

	private void estilizarMenu(JMenu menu, Color azulOscuro, Color azulClaro, Color blanco, Color borde) {

		menu.setOpaque(true);
		menu.setBackground(blanco);
		menu.setForeground(azulOscuro);
		menu.setFont(new Font("Segoe UI", Font.BOLD, 13));
		menu.setBorder(new EmptyBorder(0, 12, 0, 12));

		javax.swing.JPopupMenu popup = menu.getPopupMenu();
		popup.setBackground(blanco);
		popup.setBorder(new MatteBorder(1, 1, 1, 1, borde));

		for (Component componente : menu.getMenuComponents()) {

			if (componente instanceof JMenu) {

				estilizarMenu((JMenu) componente, azulOscuro, azulClaro, blanco, borde);

			} else if (componente instanceof JMenuItem) {

				JMenuItem item = (JMenuItem) componente;

				item.setOpaque(true);
				item.setBackground(blanco);
				item.setForeground(new Color(45, 55, 72));
				item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
				item.setBorder(new EmptyBorder(9, 16, 9, 16));
			}
		}
	}

	private String nombreRol() {
		if (sesion == null) {
			return "";
		}
		boolean esAdmin = sesion instanceof Empleado && ((Empleado) sesion).isEsAdmin();
		return esAdmin ? "Administrador" : "Comercial";
	}

	private boolean esAdministrador() {
		return sesion instanceof Empleado && ((Empleado) sesion).isEsAdmin();
	}

	// Intenta guardar los datos usando HilosGuardar, para que la interfaz no se
	// quede bloqueada mientras se escribe el archivo. Cuando termina el guardado,
	// decide si debe continuar con la acción que le pasaste, como cerrar el
	// programa o cerrar sesión.
	private void guardarDatos(Runnable alGuardar) {

		boolean iniciado = HilosGuardar.iniciar(hilo -> {

			if (hilo.isGuardadoExitoso()) {
				alGuardar.run();

			} else {
				int opcion = JOptionPane.showConfirmDialog(this,
						"No se pudieron guardar los datos:\n" + hilo.getError().getMessage()
								+ "\n\n¿Continuar de todos modos?",
						"Error al guardar", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);

				if (opcion == JOptionPane.YES_OPTION) {
					alGuardar.run();
				}
			}
		});

		if (!iniciado) {
			JOptionPane.showMessageDialog(this, "Ya hay un proceso de guardado en ejecución.", "Guardado",
					JOptionPane.WARNING_MESSAGE);
		}
	}

	private void mostrarPanelGestionClientes() {

		PanelGestionClientes panel = new PanelGestionClientes();

		panelCentral.removeAll();

		panelCentral.add(panel, BorderLayout.CENTER);

		panelCentral.revalidate();

		panelCentral.repaint();
	}

	// Boton de cerrar de la ventana: guarda y cierra el programa
	private void salir() {
		guardarDatos(() -> {
			detenerDashboard();
			if (hiloMorosidad != null) {
				hiloMorosidad.detenerHilo();
			}
			dispose();
			System.exit(0);
		});
	}

	private void cerrarSesion() {
		guardarDatos(() -> {
			detenerDashboard();
			dispose();
			new Login().setVisible(true);
		});
	}

	private void detenerDashboard() {
		if (panelDashboard != null) {
			panelDashboard.detener();
			panelDashboard = null;
		}
	}

}
