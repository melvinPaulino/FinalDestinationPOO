package visual;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.util.ArrayList;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

// Plantilla de todas las pantallas de administracion (CRUD): titulo, buscador, filtros, botones de accion,
// tabla y un detalle opcional del registro seleccionado.
// Cada pantalla concreta solo dice QUE columnas y filas muestra y QUE hace cada boton (patron "metodo plantilla").
public abstract class PanelCrud extends JPanel {

	private static final long serialVersionUID = 1L;

	private static class Accion {
		BotonRedondeado boton;
		boolean requiereSeleccion;
		boolean modifica;
	}

	protected final DefaultTableModel modelo;
	protected final JTable tabla;
	protected final JPanel zonaFiltros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
	protected final JTextField txtBuscar = new JTextField();

	private final TableRowSorter<DefaultTableModel> ordenador;
	private final JPanel zonaAcciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
	private final JLabel lblEstado = new JLabel(" ");
	private final JTextArea txtDetalle;
	private final ArrayList<Accion> acciones = new ArrayList<>();
	private boolean soloLectura;

	protected PanelCrud(String titulo, String subtitulo, String[] columnas, boolean conDetalle) {
		setLayout(new BorderLayout(0, 12));
		setBackground(Estilo.FONDO);
		setBorder(new EmptyBorder(20, 24, 16, 24));

		// ---- encabezado: titulo a la izquierda, buscador a la derecha ----
		JPanel textos = new JPanel();
		textos.setOpaque(false);
		textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
		JLabel lblTitulo = new JLabel(titulo);
		lblTitulo.setFont(Estilo.fuente(Font.BOLD, 24));
		lblTitulo.setForeground(Estilo.TEXTO);
		JLabel lblSubtitulo = new JLabel(subtitulo);
		lblSubtitulo.setFont(Estilo.fuente(Font.PLAIN, 13));
		lblSubtitulo.setForeground(Estilo.GRIS);
		textos.add(lblTitulo);
		textos.add(lblSubtitulo);

		txtBuscar.setFont(Estilo.fuente(Font.PLAIN, 14));
		txtBuscar.setPreferredSize(new Dimension(260, 38));
		txtBuscar.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Estilo.BORDE, 1, true),
				new EmptyBorder(0, 12, 0, 12)));
		txtBuscar.setToolTipText("Escribe para filtrar la tabla");
		JLabel lblBuscar = new JLabel("Buscar:");
		lblBuscar.setFont(Estilo.fuente(Font.PLAIN, 13));
		lblBuscar.setForeground(Estilo.GRIS);
		JPanel buscador = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		buscador.setOpaque(false);
		buscador.add(lblBuscar);
		buscador.add(txtBuscar);

		JPanel encabezado = new JPanel(new BorderLayout());
		encabezado.setOpaque(false);
		encabezado.add(textos, BorderLayout.WEST);
		encabezado.add(buscador, BorderLayout.EAST);

		// ---- barra de acciones y filtros ----
		zonaAcciones.setOpaque(false);
		zonaFiltros.setOpaque(false);
		JPanel barra = new JPanel(new BorderLayout());
		barra.setOpaque(false);
		barra.add(zonaAcciones, BorderLayout.WEST);
		barra.add(zonaFiltros, BorderLayout.EAST);

		JPanel norte = new JPanel(new BorderLayout(0, 14));
		norte.setOpaque(false);
		norte.add(encabezado, BorderLayout.NORTH);
		norte.add(barra, BorderLayout.SOUTH);
		add(norte, BorderLayout.NORTH);

		// ---- tabla ----
		modelo = new DefaultTableModel(columnas, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};
		tabla = new JTable(modelo);
		Estilo.estilizarTabla(tabla);
		ordenador = new TableRowSorter<>(modelo);
		tabla.setRowSorter(ordenador);
		tabla.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				actualizarBotones();
				mostrarDetalleSeleccion();
			}
		});

		JScrollPane scrollTabla = new JScrollPane(tabla);
		scrollTabla.setBorder(new LineBorder(Estilo.BORDE, 1, true));
		scrollTabla.getViewport().setBackground(Color.WHITE);

		JPanel centro = new JPanel(new BorderLayout(0, 10));
		centro.setOpaque(false);
		centro.add(scrollTabla, BorderLayout.CENTER);

		if (conDetalle) {
			txtDetalle = new JTextArea(5, 40);
			txtDetalle.setEditable(false);
			txtDetalle.setLineWrap(true);
			txtDetalle.setWrapStyleWord(true);
			txtDetalle.setFont(Estilo.fuente(Font.PLAIN, 13));
			txtDetalle.setForeground(Estilo.TEXTO);
			txtDetalle.setBorder(new EmptyBorder(10, 14, 10, 14));
			JScrollPane scrollDetalle = new JScrollPane(txtDetalle);
			scrollDetalle.setBorder(BorderFactory.createTitledBorder(new LineBorder(Estilo.BORDE, 1, true),
					" Detalle del registro seleccionado ", 0, 0, Estilo.fuente(Font.BOLD, 12), Estilo.GRIS));
			scrollDetalle.setPreferredSize(new Dimension(0, 150));
			centro.add(scrollDetalle, BorderLayout.SOUTH);
		} else {
			txtDetalle = null;
		}
		add(centro, BorderLayout.CENTER);

		lblEstado.setFont(Estilo.fuente(Font.PLAIN, 12));
		lblEstado.setForeground(Estilo.GRIS);
		add(lblEstado, BorderLayout.SOUTH);

		txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				filtrar();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				filtrar();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				filtrar();
			}
		});
	}

	// ---------------- Lo que cada pantalla concreta define ----------------

	// Filas de la tabla (la primera columna debe ser la clave unica del registro, por ejemplo su codigo)
	protected abstract ArrayList<Object[]> cargarFilas();

	// Texto de detalle del registro seleccionado (solo si el panel se creo con detalle)
	protected String textoDetalle(String clave) {
		return "";
	}

	// ---------------- Servicios para las pantallas concretas ----------------

	protected BotonRedondeado agregarAccion(String texto, Estilo.TipoBoton tipo, boolean requiereSeleccion,
			boolean modifica, Runnable accion) {
		Accion a = new Accion();
		a.boton = Estilo.boton(texto, tipo);
		a.requiereSeleccion = requiereSeleccion;
		a.modifica = modifica;
		a.boton.addActionListener(e -> {
			try {
				accion.run();
			} catch (RuntimeException ex) {
				error("Ocurrió un error inesperado: " + ex.getMessage());
				ex.printStackTrace();
			}
			recargar();
		});
		acciones.add(a);
		zonaAcciones.add(a.boton);
		actualizarBotones();
		return a.boton;
	}

	// Los usuarios sin permisos solo pueden consultar: se ocultan los botones que modifican datos
	public void setSoloLectura(boolean soloLectura) {
		this.soloLectura = soloLectura;
		actualizarBotones();
	}

	protected String claveSeleccionada() {
		int fila = tabla.getSelectedRow();
		if (fila < 0) {
			return null;
		}
		return String.valueOf(modelo.getValueAt(tabla.convertRowIndexToModel(fila), 0));
	}

	protected Window ventana() {
		return SwingUtilities.getWindowAncestor(this);
	}

	protected void info(String mensaje) {
		JOptionPane.showMessageDialog(this, mensaje, "Altice", JOptionPane.INFORMATION_MESSAGE);
	}

	protected void error(String mensaje) {
		JOptionPane.showMessageDialog(this, mensaje, "Altice", JOptionPane.ERROR_MESSAGE);
	}

	protected boolean confirmar(String mensaje) {
		return JOptionPane.showConfirmDialog(this, mensaje, "Confirmar", JOptionPane.YES_NO_OPTION,
				JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
	}

	// Muestra un mensaje temporal en la barra inferior (se reemplaza al recargar). Util para procesos en segundo plano
	protected void mensajeEstado(String mensaje) {
		lblEstado.setText(mensaje);
	}

	// Vuelve a leer los datos del sistema conservando la fila seleccionada
	public void recargar() {
		String clave = claveSeleccionada();

		modelo.setRowCount(0);
		for (Object[] fila : cargarFilas()) {
			modelo.addRow(fila);
		}

		if (clave != null) {
			for (int i = 0; i < modelo.getRowCount(); i++) {
				if (clave.equals(String.valueOf(modelo.getValueAt(i, 0)))) {
					int vista = tabla.convertRowIndexToView(i);
					if (vista >= 0) {
						tabla.setRowSelectionInterval(vista, vista);
					}
					break;
				}
			}
		}

		actualizarEstado();
		actualizarBotones();
		mostrarDetalleSeleccion();
	}

	// ---------------- Internos ----------------

	private void filtrar() {
		String texto = txtBuscar.getText().trim();
		ordenador.setRowFilter(texto.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(texto)));
		actualizarEstado();
	}

	private void actualizarEstado() {
		lblEstado.setText(tabla.getRowCount() + " de " + modelo.getRowCount() + " registros");
	}

	private void actualizarBotones() {
		boolean haySeleccion = tabla.getSelectedRow() >= 0;

		for (Accion a : acciones) {
			a.boton.setVisible(!(soloLectura && a.modifica));
			a.boton.setEnabled(!a.requiereSeleccion || haySeleccion);
		}
	}

	private void mostrarDetalleSeleccion() {
		if (txtDetalle == null) {
			return;
		}

		String clave = claveSeleccionada();
		txtDetalle.setText(clave == null ? "Selecciona una fila para ver su detalle." : textoDetalle(clave));
		txtDetalle.setCaretPosition(0);
	}

}
