
package visual;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import javax.swing.BorderFactory;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

import logico.Altice;
import logico.Plan;
import logico.Servicio;

public class PanelPlan extends JPanel {

	private static final long serialVersionUID = 1L;

	// ==========================================================
	// PALETA DE COLORES
	// ==========================================================

	private final Color AZUL_OSCURO = new Color(13, 71, 161);
	private final Color AZUL_PRINCIPAL = new Color(25, 118, 210);
	private final Color AZUL_CLARO = new Color(227, 242, 253);
	private final Color FONDO = new Color(243, 247, 252);
	private final Color BLANCO = Color.WHITE;
	private final Color TEXTO = new Color(45, 55, 72);
	private final Color GRIS = new Color(110, 120, 135);
	private final Color BORDE = new Color(215, 225, 238);

	// ==========================================================
	// COMPONENTES
	// ==========================================================

	private JTextField txtNombre;
	private JTextField txtDescripcion;
	private JTextField txtDescuento;

	private JComboBox<OpcionCombo> comboPlan;
	private JComboBox<OpcionCombo> comboServicio;

	private JTable tablaPlanes;
	private JTable tablaServiciosPlan;

	private Altice altice;

	private boolean cargandoComboPlan = false;

	// ==========================================================
	// CONSTRUCTOR
	// ==========================================================

	public PanelPlan() {

		altice = Altice.getInstancia();

		setPreferredSize(new Dimension(1476, 710));
		setMinimumSize(new Dimension(1050, 650));
		setBorder(new EmptyBorder(15, 20, 15, 20));
		setLayout(new BorderLayout(0, 15));
		setBackground(FONDO);

		// ======================================================
		// ENCABEZADO
		// ======================================================

		JPanel panelTitulo = new JPanel(null);
		panelTitulo.setPreferredSize(new Dimension(0, 75));
		panelTitulo.setBackground(AZUL_OSCURO);

		JLabel lblTitulo = new JLabel("GESTIÓN DE PLANES");
		lblTitulo.setBounds(30, 12, 600, 32);
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 25));
		lblTitulo.setForeground(BLANCO);
		panelTitulo.add(lblTitulo);

		JLabel lblSubtitulo = new JLabel("Registre planes y administre los servicios asociados");
		lblSubtitulo.setBounds(32, 45, 850, 20);
		lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
		lblSubtitulo.setForeground(new Color(210, 225, 245));
		panelTitulo.add(lblSubtitulo);

		add(panelTitulo, BorderLayout.NORTH);

		// ======================================================
		// CONTENIDO CENTRAL
		// ======================================================

		JPanel panelCentro = new JPanel(new BorderLayout(0, 14));
		panelCentro.setOpaque(false);

		// ======================================================
		// PANEL SUPERIOR
		// ======================================================

		JPanel panelSuperior = new JPanel();
		panelSuperior.setLayout(new javax.swing.BoxLayout(panelSuperior, javax.swing.BoxLayout.Y_AXIS));
		panelSuperior.setOpaque(false);

		// ======================================================
		// PANEL DEL FORMULARIO
		// ======================================================

		JPanel panelFormulario = new JPanel(new BorderLayout(0, 8));
		panelFormulario.setBackground(BLANCO);
		panelFormulario.setBorder(
				BorderFactory.createCompoundBorder(new LineBorder(BORDE, 1, true), new EmptyBorder(12, 20, 12, 20)));
		panelFormulario.setPreferredSize(new Dimension(0, 190));
		panelFormulario.setMinimumSize(new Dimension(0, 190));
		panelFormulario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));

		JLabel lblDatos = new JLabel("Información del plan");
		lblDatos.setFont(new Font("SansSerif", Font.BOLD, 17));
		lblDatos.setForeground(AZUL_OSCURO);
		lblDatos.setPreferredSize(new Dimension(0, 28));

		panelFormulario.add(lblDatos, BorderLayout.NORTH);

		JPanel panelCampos = new JPanel(new GridBagLayout());
		panelCampos.setOpaque(false);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 8, 5, 20);
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.anchor = GridBagConstraints.WEST;

		// FILA 1

		gbc.gridy = 0;

		agregarEtiquetaGrid(panelCampos, "Nombre del plan:", 0, gbc);

		txtNombre = crearCampoGrid(panelCampos, 1, gbc);

		agregarEtiquetaGrid(panelCampos, "Descuento (%):", 2, gbc);

		txtDescuento = crearCampoGrid(panelCampos, 3, gbc);

		// FILA 2

		gbc.gridy = 1;

		agregarEtiquetaGrid(panelCampos, "Descripción:", 0, gbc);

		txtDescripcion = crearCampoGrid(panelCampos, 1, gbc);

		GridBagConstraints espacio = new GridBagConstraints();
		espacio.gridx = 2;
		espacio.gridy = 1;
		espacio.weightx = 0.0;
		panelCampos.add(new JLabel(""), espacio);

		GridBagConstraints espacio2 = new GridBagConstraints();
		espacio2.gridx = 3;
		espacio2.gridy = 1;
		espacio2.weightx = 0.0;
		panelCampos.add(new JLabel(""), espacio2);

		panelFormulario.add(panelCampos, BorderLayout.CENTER);

		// ======================================================
		// BOTONES DEL FORMULARIO
		// ======================================================

		JPanel panelBotones = new JPanel(new BorderLayout());
		panelBotones.setOpaque(false);

		JPanel panelBotonesDerecha = new JPanel();
		panelBotonesDerecha.setOpaque(false);

		JButton btnRegistrar = new JButton("Registrar plan");
		btnRegistrar.setPreferredSize(new Dimension(175, 40));
		configurarBotonPrincipal(btnRegistrar);

		JButton btnLimpiar = new JButton("Limpiar");
		btnLimpiar.setPreferredSize(new Dimension(140, 40));
		configurarBotonSecundario(btnLimpiar);

		panelBotonesDerecha.add(btnRegistrar);
		panelBotonesDerecha.add(btnLimpiar);

		panelBotones.add(panelBotonesDerecha, BorderLayout.EAST);

		panelFormulario.add(panelBotones, BorderLayout.SOUTH);

		panelSuperior.add(panelFormulario);

		// ======================================================
		// PANEL DE ASOCIACIÓN DE SERVICIOS
		// ======================================================

		JPanel panelAsociacion = new JPanel(new BorderLayout(0, 8));
		panelAsociacion.setBackground(BLANCO);
		panelAsociacion.setBorder(
				BorderFactory.createCompoundBorder(new LineBorder(BORDE, 1, true), new EmptyBorder(10, 20, 10, 20)));

		panelAsociacion.setPreferredSize(new Dimension(0, 115));
		panelAsociacion.setMinimumSize(new Dimension(0, 115));
		panelAsociacion.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));

		JLabel lblAsociacion = new JLabel("Administrar servicios del plan");
		lblAsociacion.setFont(new Font("SansSerif", Font.BOLD, 16));
		lblAsociacion.setForeground(AZUL_OSCURO);
		lblAsociacion.setPreferredSize(new Dimension(0, 25));

		panelAsociacion.add(lblAsociacion, BorderLayout.NORTH);

		JPanel panelControles = new JPanel(new GridBagLayout());
		panelControles.setOpaque(false);

		GridBagConstraints gbcControles = new GridBagConstraints();
		gbcControles.gridy = 0;
		gbcControles.insets = new Insets(0, 0, 0, 12);
		gbcControles.anchor = GridBagConstraints.CENTER;
		gbcControles.fill = GridBagConstraints.HORIZONTAL;

		// COMBO PLAN

		agregarEtiquetaGrid(panelControles, "Plan:", 0, gbcControles);

		comboPlan = crearComboGrid(panelControles, 1, gbcControles);

		// COMBO SERVICIO

		agregarEtiquetaGrid(panelControles, "Servicio:", 2, gbcControles);

		comboServicio = crearComboGrid(panelControles, 3, gbcControles);

		// BOTÓN AGREGAR

		JButton btnAgregarServicio = new JButton("Agregar servicio");

		btnAgregarServicio.setPreferredSize(new Dimension(155, 36));
		configurarBotonPrincipal(btnAgregarServicio);

		GridBagConstraints gbcAgregar = new GridBagConstraints();
		gbcAgregar.gridx = 4;
		gbcAgregar.gridy = 0;
		gbcAgregar.insets = new Insets(0, 5, 0, 8);

		panelControles.add(btnAgregarServicio, gbcAgregar);

		// BOTÓN QUITAR

		JButton btnQuitarServicio = new JButton("Quitar servicio");

		btnQuitarServicio.setPreferredSize(new Dimension(155, 36));
		configurarBotonPeligro(btnQuitarServicio);

		GridBagConstraints gbcQuitar = new GridBagConstraints();
		gbcQuitar.gridx = 5;
		gbcQuitar.gridy = 0;
		gbcQuitar.insets = new Insets(0, 5, 0, 8);

		panelControles.add(btnQuitarServicio, gbcQuitar);

		// BOTÓN ACTUALIZAR

		JButton btnActualizarServicios = new JButton("Actualizar servicios disponibles");

		btnActualizarServicios.setPreferredSize(new Dimension(230, 36));
		configurarBotonSecundario(btnActualizarServicios);

		GridBagConstraints gbcActualizar = new GridBagConstraints();
		gbcActualizar.gridx = 6;
		gbcActualizar.gridy = 0;
		gbcActualizar.insets = new Insets(0, 5, 0, 0);

		panelControles.add(btnActualizarServicios, gbcActualizar);

		panelAsociacion.add(panelControles, BorderLayout.CENTER);

		panelSuperior.add(javax.swing.Box.createVerticalStrut(14));

		panelSuperior.add(panelAsociacion);

		panelCentro.add(panelSuperior, BorderLayout.NORTH);

		// ======================================================
		// PANEL DE TABLAS
		// ======================================================

		JPanel panelTablas = new JPanel(new GridLayout(1, 2, 14, 0));
		panelTablas.setOpaque(false);

		// ======================================================
		// TABLA DE PLANES
		// ======================================================

		JPanel panelListadoPlanes = crearPanelTabla("Planes registrados");

		JScrollPane scrollPlanes = new JScrollPane();
		scrollPlanes.setBorder(new LineBorder(BORDE, 1));

		// Solo se permite desplazamiento vertical.
		scrollPlanes.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPlanes.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

		tablaPlanes = new JTable();
		configurarTabla(tablaPlanes);

		scrollPlanes.setViewportView(tablaPlanes);

		panelListadoPlanes.add(scrollPlanes, BorderLayout.CENTER);

		panelTablas.add(panelListadoPlanes);

		// ======================================================
		// TABLA DE SERVICIOS ASOCIADOS
		// ======================================================

		JPanel panelListadoServicios = crearPanelTabla("Servicios del plan seleccionado");

		JScrollPane scrollServicios = new JScrollPane();
		scrollServicios.setBorder(new LineBorder(BORDE, 1));

		// Solo se permite desplazamiento vertical.
		scrollServicios.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scrollServicios.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

		tablaServiciosPlan = new JTable();
		configurarTabla(tablaServiciosPlan);

		scrollServicios.setViewportView(tablaServiciosPlan);

		panelListadoServicios.add(scrollServicios, BorderLayout.CENTER);

		panelTablas.add(panelListadoServicios);

		panelCentro.add(panelTablas, BorderLayout.CENTER);

		add(panelCentro, BorderLayout.CENTER);

		// ======================================================
		// FILTROS DE ENTRADA
		// ======================================================

		aplicarFiltro(txtNombre, "[^\\p{Cntrl}]*", 80);

		aplicarFiltro(txtDescripcion, "[^\\p{Cntrl}]*", 500);

		aplicarFiltro(txtDescuento, "\\d*(\\.\\d{0,2})?", 6);

		// ======================================================
		// EVENTO REGISTRAR
		// ======================================================

		btnRegistrar.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				registrarPlan();
			}
		});

		// ======================================================
		// EVENTO LIMPIAR
		// ======================================================

		btnLimpiar.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				limpiarCampos();
			}
		});

		// ======================================================
		// EVENTO AGREGAR SERVICIO
		// ======================================================

		btnAgregarServicio.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				agregarServicio();
			}
		});

		// ======================================================
		// EVENTO QUITAR SERVICIO
		// ======================================================

		btnQuitarServicio.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				quitarServicio();
			}
		});

		// ======================================================
		// EVENTO ACTUALIZAR SERVICIOS
		// ======================================================

		btnActualizarServicios.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				cargarServiciosDisponibles();
			}
		});

		// ======================================================
		// EVENTO SELECCIÓN DE PLAN
		// ======================================================

		comboPlan.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {

				if (!cargandoComboPlan) {
					cargarServiciosAsociados();
				}
			}
		});

		// ======================================================
		// CARGA INICIAL
		// ======================================================

		cargarTablaPlanes();
		cargarCombosPlanes();
		cargarServiciosDisponibles();
	}

	// ==========================================================
	// CREAR PANEL DE TABLA
	// ==========================================================

	private JPanel crearPanelTabla(String titulo) {

		JPanel panel = new JPanel(new BorderLayout(0, 8));
		panel.setBackground(BLANCO);
		panel.setBorder(
				BorderFactory.createCompoundBorder(new LineBorder(BORDE, 1, true), new EmptyBorder(12, 18, 15, 18)));

		JLabel lblTitulo = new JLabel(titulo);
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 17));
		lblTitulo.setForeground(AZUL_OSCURO);
		lblTitulo.setPreferredSize(new Dimension(0, 28));

		panel.add(lblTitulo, BorderLayout.NORTH);

		return panel;
	}

	// ==========================================================
	// CREAR ETIQUETAS EN GRID
	// ==========================================================

	private void agregarEtiquetaGrid(JPanel panel, String texto, int columna, GridBagConstraints base) {

		JLabel etiqueta = new JLabel(texto);

		etiqueta.setFont(new Font("SansSerif", Font.BOLD, 13));

		etiqueta.setForeground(TEXTO);

		etiqueta.setHorizontalAlignment(SwingConstants.LEFT);

		GridBagConstraints gbc = (GridBagConstraints) base.clone();

		gbc.gridx = columna;
		gbc.weightx = 0.0;
		gbc.fill = GridBagConstraints.NONE;
		gbc.insets = new Insets(5, columna == 0 ? 0 : 8, 5, columna == 2 ? 8 : 20);

		panel.add(etiqueta, gbc);
	}

	// ==========================================================
	// CREAR CAMPOS EN GRID
	// ==========================================================

	private JTextField crearCampoGrid(JPanel panel, int columna, GridBagConstraints base) {

		JTextField campo = new JTextField();

		configurarCampo(campo);

		GridBagConstraints gbc = (GridBagConstraints) base.clone();

		gbc.gridx = columna;
		gbc.weightx = 1.0;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.insets = new Insets(5, 8, 5, columna == 1 ? 20 : 0);

		panel.add(campo, gbc);

		return campo;
	}

	// ==========================================================
	// CREAR COMBOBOX EN GRID
	// ==========================================================

	private JComboBox<OpcionCombo> crearComboGrid(JPanel panel, int columna, GridBagConstraints base) {

		JComboBox<OpcionCombo> combo = new JComboBox<OpcionCombo>();

		combo.setFont(new Font("SansSerif", Font.PLAIN, 13));

		combo.setBackground(BLANCO);
		combo.setForeground(TEXTO);
		combo.setBorder(new LineBorder(BORDE, 1, true));

		combo.setPreferredSize(new Dimension(150, 36));

		GridBagConstraints gbc = (GridBagConstraints) base.clone();

		gbc.gridx = columna;
		gbc.weightx = 1.0;
		gbc.fill = GridBagConstraints.HORIZONTAL;

		panel.add(combo, gbc);

		return combo;
	}

	// ==========================================================
	// ESTILO DE LOS CAMPOS
	// ==========================================================

	private void configurarCampo(JTextField campo) {

		campo.setFont(new Font("SansSerif", Font.PLAIN, 14));

		campo.setForeground(TEXTO);
		campo.setBackground(new Color(250, 252, 255));

		campo.setBorder(new LineBorder(BORDE, 1, true));

		campo.setMargin(new Insets(4, 10, 4, 10));

		campo.setPreferredSize(new Dimension(0, 34));
	}

	// ==========================================================
	// BOTÓN PRINCIPAL
	// ==========================================================

	private void configurarBotonPrincipal(JButton boton) {

		boton.setFont(new Font("SansSerif", Font.BOLD, 13));

		boton.setForeground(BLANCO);
		boton.setBackground(AZUL_PRINCIPAL);
		boton.setFocusPainted(false);
		boton.setBorderPainted(false);
		boton.setOpaque(true);

		boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
	}

	// ==========================================================
	// BOTÓN SECUNDARIO
	// ==========================================================

	private void configurarBotonSecundario(JButton boton) {

		boton.setFont(new Font("SansSerif", Font.BOLD, 13));

		boton.setForeground(AZUL_OSCURO);
		boton.setBackground(AZUL_CLARO);
		boton.setFocusPainted(false);
		boton.setBorderPainted(false);
		boton.setOpaque(true);

		boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
	}

	// ==========================================================
	// BOTÓN DE PELIGRO
	// ==========================================================

	private void configurarBotonPeligro(JButton boton) {

		boton.setFont(new Font("SansSerif", Font.BOLD, 13));

		boton.setForeground(BLANCO);
		boton.setBackground(new Color(198, 40, 40));
		boton.setFocusPainted(false);
		boton.setBorderPainted(false);
		boton.setOpaque(true);

		boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
	}

	// ==========================================================
	// CONFIGURAR TABLA
	// ==========================================================

	private void configurarTabla(JTable tabla) {

		tabla.setFont(new Font("SansSerif", Font.PLAIN, 13));

		tabla.setForeground(TEXTO);
		tabla.setBackground(BLANCO);

		tabla.setRowHeight(32);

		tabla.setShowVerticalLines(false);
		tabla.setShowHorizontalLines(true);

		tabla.setGridColor(new Color(230, 236, 244));

		tabla.setSelectionBackground(AZUL_CLARO);
		tabla.setSelectionForeground(AZUL_OSCURO);

		tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

		tabla.setFillsViewportHeight(true);

		// Ajustar automáticamente las columnas al ancho del contenedor.
		tabla.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

		JTableHeader encabezado = tabla.getTableHeader();

		encabezado.setBackground(AZUL_OSCURO);
		encabezado.setForeground(BLANCO);

		encabezado.setFont(new Font("SansSerif", Font.BOLD, 13));

		encabezado.setPreferredSize(new Dimension(0, 38));

		// Impedir que el usuario cambie el orden de las columnas.
		encabezado.setReorderingAllowed(false);

		// Impedir que el usuario redimensione las columnas manualmente.
		encabezado.setResizingAllowed(false);

		DefaultTableCellRenderer renderizador = new DefaultTableCellRenderer() {

			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {

				super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

				setBorder(new EmptyBorder(0, 8, 0, 8));

				if (isSelected) {

					setBackground(AZUL_CLARO);
					setForeground(AZUL_OSCURO);

				} else {

					if (row % 2 == 0) {
						setBackground(BLANCO);
					} else {
						setBackground(new Color(246, 249, 253));
					}

					setForeground(TEXTO);
				}

				return this;
			}
		};

		tabla.setDefaultRenderer(Object.class, renderizador);

		// Definir anchos preferidos según el contenido de cada tabla.
		// El modo AUTO_RESIZE_ALL_COLUMNS los adapta al espacio disponible.

		if (tabla.getColumnModel().getColumnCount() == 7) {

			int[] anchos = { 75, 100, 125, 90, 75, 75, 75 };

			for (int i = 0; i < anchos.length; i++) {

				TableColumn columna = tabla.getColumnModel().getColumn(i);
				columna.setPreferredWidth(anchos[i]);
				columna.setResizable(false);
			}

		} else if (tabla.getColumnModel().getColumnCount() == 4) {

			int[] anchos = { 80, 125, 200, 85 };

			for (int i = 0; i < anchos.length; i++) {

				TableColumn columna = tabla.getColumnModel().getColumn(i);
				columna.setPreferredWidth(anchos[i]);
				columna.setResizable(false);
			}
		}
	}

	// ==========================================================
	// REGISTRAR PLAN
	// ==========================================================

	private void registrarPlan() {

		String nombre = txtNombre.getText().trim();
		String descripcion = txtDescripcion.getText().trim();
		String textoDescuento = txtDescuento.getText().trim();

		if (nombre.isEmpty() || descripcion.isEmpty() || textoDescuento.isEmpty()) {

			mostrarError("Debe completar todos los campos.");
			return;
		}

		if (nombre.length() < 2 || nombre.length() > 80 || !nombre.matches(".*\\p{L}.*")) {

			mostrarError("El nombre debe tener entre 2 y 80 caracteres e incluir letras.");
			return;
		}

		if (descripcion.length() < 5 || descripcion.length() > 500) {

			mostrarError("La descripción debe tener entre 5 y 500 caracteres.");
			return;
		}

		BigDecimal descuentoDecimal;

		try {

			descuentoDecimal = new BigDecimal(textoDescuento);

		} catch (NumberFormatException e) {

			mostrarError("El descuento debe ser un número válido.");
			return;
		}

		if (descuentoDecimal.compareTo(BigDecimal.ZERO) < 0 || descuentoDecimal.compareTo(new BigDecimal("100")) > 0) {

			mostrarError("El descuento debe estar entre 0 y 100 %.");
			return;
		}

		float descuento = descuentoDecimal.floatValue();

		if (!Float.isFinite(descuento)) {

			mostrarError("El descuento introducido no es válido.");
			return;
		}

		String codigo = generarCodigoPlan();

		Plan plan = new Plan(codigo, nombre, descripcion, descuento);

		boolean registrado = altice.registrarPlan(plan);

		if (registrado) {

			JOptionPane.showMessageDialog(this, "Plan registrado correctamente.\n" + "Código generado: " + codigo,
					"Registro exitoso", JOptionPane.INFORMATION_MESSAGE);

			limpiarCampos();

			cargarTablaPlanes();
			cargarCombosPlanes();

			seleccionarPlan(codigo);

		} else {

			mostrarError("No se pudo registrar el plan. " + "Compruebe los datos e inténtelo nuevamente.");
		}
	}

	// ==========================================================
	// GENERAR CÓDIGO DEL PLAN
	// ==========================================================

	private String generarCodigoPlan() {

		ArrayList<Plan> planes = altice.getLosPlanes();

		Set<String> codigos = new HashSet<>();

		int siguiente = 1;

		Pattern patron = Pattern.compile("PLN-(\\d+)", Pattern.CASE_INSENSITIVE);

		for (Plan plan : planes) {

			if (plan.getCodigo() == null) {
				continue;
			}

			String codigoExistente = plan.getCodigo().trim().toUpperCase();

			codigos.add(codigoExistente);

			Matcher matcher = patron.matcher(codigoExistente);

			if (matcher.matches()) {

				try {

					int numero = Integer.parseInt(matcher.group(1));

					if (numero >= siguiente && numero < Integer.MAX_VALUE) {
						siguiente = numero + 1;
					}

				} catch (NumberFormatException e) {
					// Ignorar códigos antiguos no numéricos.
				}
			}
		}

		String codigo;

		do {

			codigo = String.format("PLN-%04d", siguiente);
			siguiente++;

		} while (codigos.contains(codigo));

		return codigo;
	}

	// ==========================================================
	// CARGAR TABLA DE PLANES
	// ==========================================================

	private void cargarTablaPlanes() {

		DefaultTableModel modelo = new DefaultTableModel() {

			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};

		modelo.addColumn("Código");
		modelo.addColumn("Nombre");
		modelo.addColumn("Descripción");
		modelo.addColumn("Descuento");
		modelo.addColumn("Servicios");
		modelo.addColumn("Precio");
		modelo.addColumn("Estado");

		ArrayList<Plan> planes = altice.getLosPlanes();

		for (Plan plan : planes) {

			int cantidadServicios = altice.obtenerServiciosPlan(plan.getCodigo()).size();

			modelo.addRow(new Object[] { plan.getCodigo(), plan.getNombre(), plan.getDescripcion(), plan.getDescuento(),
					cantidadServicios, plan.calcularPrecio(), plan.isActivo() ? "Activo" : "Inactivo" });
		}

		tablaPlanes.setModel(modelo);
		configurarTabla(tablaPlanes);
	}

	// ==========================================================
	// CARGAR COMBO DE PLANES
	// ==========================================================

	private void cargarCombosPlanes() {

		String codigoSeleccionado = obtenerCodigoSeleccionado(comboPlan);

		cargandoComboPlan = true;

		comboPlan.removeAllItems();

		ArrayList<Plan> planes = altice.getLosPlanes();

		for (Plan plan : planes) {

			comboPlan.addItem(new OpcionCombo(plan.getCodigo(), plan.getNombre()));
		}

		if (codigoSeleccionado != null) {
			seleccionarPlan(codigoSeleccionado);
		}

		cargandoComboPlan = false;

		cargarServiciosAsociados();
	}

	// ==========================================================
	// CARGAR SERVICIOS DISPONIBLES
	// ==========================================================

	private void cargarServiciosDisponibles() {

		comboServicio.removeAllItems();

		ArrayList<Servicio> servicios = altice.obtenerServiciosActivos();

		for (Servicio servicio : servicios) {

			comboServicio.addItem(new OpcionCombo(servicio.getCodigo(), servicio.getNombre()));
		}
	}

	// ==========================================================
	// AGREGAR SERVICIO AL PLAN
	// ==========================================================

	private void agregarServicio() {

		OpcionCombo planSeleccionado = (OpcionCombo) comboPlan.getSelectedItem();

		OpcionCombo servicioSeleccionado = (OpcionCombo) comboServicio.getSelectedItem();

		if (planSeleccionado == null) {

			mostrarError("Primero debe registrar y seleccionar un plan.");
			return;
		}

		if (servicioSeleccionado == null) {

			mostrarError("No hay servicios activos disponibles para agregar.");
			return;
		}

		boolean agregado = altice.agregarServicioPlan(planSeleccionado.getCodigo(), servicioSeleccionado.getCodigo());

		if (agregado) {

			JOptionPane.showMessageDialog(this, "Servicio agregado correctamente al plan.", "Operación exitosa",
					JOptionPane.INFORMATION_MESSAGE);

			cargarServiciosAsociados();
			cargarTablaPlanes();

		} else {

			mostrarError("No se pudo agregar el servicio. " + "Compruebe que el plan y el servicio estén activos "
					+ "y que el servicio no esté agregado anteriormente.");
		}
	}

	// ==========================================================
	// QUITAR SERVICIO DEL PLAN
	// ==========================================================

	private void quitarServicio() {

		OpcionCombo planSeleccionado = (OpcionCombo) comboPlan.getSelectedItem();

		int fila = tablaServiciosPlan.getSelectedRow();

		if (planSeleccionado == null) {

			mostrarError("Seleccione un plan.");
			return;
		}

		if (fila == -1) {

			mostrarError("Seleccione un servicio de la tabla.");
			return;
		}

		String codigoServicio = tablaServiciosPlan.getValueAt(fila, 0).toString();

		boolean eliminado = altice.quitarServicioPlan(planSeleccionado.getCodigo(), codigoServicio);

		if (eliminado) {

			JOptionPane.showMessageDialog(this, "Servicio retirado del plan correctamente.", "Operación exitosa",
					JOptionPane.INFORMATION_MESSAGE);

			cargarServiciosAsociados();
			cargarTablaPlanes();

		} else {

			mostrarError("No se pudo retirar el servicio.");
		}
	}

	// ==========================================================
	// MOSTRAR SERVICIOS ASOCIADOS AL PLAN
	// ==========================================================

	private void cargarServiciosAsociados() {

		DefaultTableModel modelo = new DefaultTableModel() {

			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};

		modelo.addColumn("Código");
		modelo.addColumn("Nombre");
		modelo.addColumn("Descripción");
		modelo.addColumn("Precio");

		OpcionCombo planSeleccionado = (OpcionCombo) comboPlan.getSelectedItem();

		if (planSeleccionado != null) {

			ArrayList<Servicio> servicios = altice.obtenerServiciosPlan(planSeleccionado.getCodigo());

			for (Servicio servicio : servicios) {

				modelo.addRow(new Object[] { servicio.getCodigo(), servicio.getNombre(), servicio.getDescripcion(),
						servicio.getPrecio() });
			}
		}

		tablaServiciosPlan.setModel(modelo);
		configurarTabla(tablaServiciosPlan);
	}

	// ==========================================================
	// SELECCIONAR PLAN POR CÓDIGO
	// ==========================================================

	private void seleccionarPlan(String codigo) {

		for (int i = 0; i < comboPlan.getItemCount(); i++) {

			OpcionCombo opcion = comboPlan.getItemAt(i);

			if (opcion.getCodigo().equals(codigo)) {
				comboPlan.setSelectedIndex(i);
				return;
			}
		}
	}

	// ==========================================================
	// OBTENER CÓDIGO DEL ELEMENTO SELECCIONADO
	// ==========================================================

	private String obtenerCodigoSeleccionado(JComboBox<OpcionCombo> combo) {

		OpcionCombo seleccionado = (OpcionCombo) combo.getSelectedItem();

		return seleccionado == null ? null : seleccionado.getCodigo();
	}

	// ==========================================================
	// FILTRO DE ENTRADA
	// ==========================================================

	private void aplicarFiltro(JTextField campo, String expresion, int maximoCaracteres) {

		AbstractDocument documento = (AbstractDocument) campo.getDocument();

		documento.setDocumentFilter(new DocumentFilter() {

			@Override
			public void insertString(FilterBypass fb, int offset, String texto, AttributeSet attr)
					throws BadLocationException {

				if (texto == null) {
					return;
				}

				String actual = fb.getDocument().getText(0, fb.getDocument().getLength());

				StringBuilder nuevo = new StringBuilder(actual);
				nuevo.insert(offset, texto);

				String resultado = nuevo.toString();

				if (resultado.length() <= maximoCaracteres && resultado.matches(expresion)) {

					super.insertString(fb, offset, texto, attr);
				}
			}

			@Override
			public void replace(FilterBypass fb, int offset, int length, String texto, AttributeSet attr)
					throws BadLocationException {

				if (texto == null) {
					texto = "";
				}

				String actual = fb.getDocument().getText(0, fb.getDocument().getLength());

				StringBuilder nuevo = new StringBuilder(actual);
				nuevo.replace(offset, offset + length, texto);

				String resultado = nuevo.toString();

				if (resultado.length() <= maximoCaracteres && resultado.matches(expresion)) {

					super.replace(fb, offset, length, texto, attr);
				}
			}
		});
	}

	// ==========================================================
	// MOSTRAR ERRORES
	// ==========================================================

	private void mostrarError(String mensaje) {

		JOptionPane.showMessageDialog(this, mensaje, "Validación", JOptionPane.WARNING_MESSAGE);
	}

	// ==========================================================
	// LIMPIAR CAMPOS
	// ==========================================================

	private void limpiarCampos() {

		txtNombre.setText("");
		txtDescripcion.setText("");
		txtDescuento.setText("");

		txtNombre.requestFocus();
	}

	// ==========================================================
	// ELEMENTO INTERNO PARA LOS COMBOBOX
	// ==========================================================

	private class OpcionCombo {

		private String codigo;
		private String nombre;

		public OpcionCombo(String codigo, String nombre) {
			this.codigo = codigo;
			this.nombre = nombre;
		}

		public String getCodigo() {
			return codigo;
		}

		@Override
		public String toString() {
			return nombre + " (" + codigo + ")";
		}
	}
}
