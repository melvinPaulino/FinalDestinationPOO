package visual;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.ItemEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

// Ventana de formulario reutilizable: se le agregan los campos y devuelve los valores ya validados.
// Los campos obligatorios y sus validaciones se revisan al presionar el boton; los errores se muestran
// dentro de la misma ventana y el campo con problema se resalta en rojo.
public class DialogoFormulario extends JDialog {

	private static final long serialVersionUID = 1L;

	private static class Campo {
		String clave;
		String etiqueta;
		JComponent componente;
		JPanel fila;
		boolean requerido;
		Function<String, String> validador;
	}

	private static class Regla {
		String clave;
		String claveCombo;
		ArrayList<String> valores;
	}

	private final LinkedHashMap<String, Campo> campos = new LinkedHashMap<>();
	private final ArrayList<Regla> reglas = new ArrayList<>();
	private final JPanel cuerpo = new JPanel();
	private final JLabel lblError = new JLabel(" ");
	private final BotonRedondeado btnAceptar = Estilo.boton("Aceptar", Estilo.TipoBoton.PRIMARIO);
	private Function<Map<String, String>, String> validadorGlobal;
	private Map<String, String> resultado;
	private final JScrollPane scroll;

	public DialogoFormulario(Window dueno, String titulo, String subtitulo) {
		super(dueno, titulo, ModalityType.APPLICATION_MODAL);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		JPanel raiz = new JPanel(new BorderLayout(0, 10));
		raiz.setBackground(Color.WHITE);
		raiz.setBorder(new EmptyBorder(22, 26, 18, 26));
		setContentPane(raiz);

		JPanel cabecera = new JPanel();
		cabecera.setOpaque(false);
		cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
		JLabel lblTitulo = new JLabel(titulo);
		lblTitulo.setFont(Estilo.fuente(Font.BOLD, 20));
		lblTitulo.setForeground(Estilo.TEXTO);
		cabecera.add(lblTitulo);
		if (subtitulo != null && !subtitulo.isEmpty()) {
			JLabel lblSub = new JLabel(subtitulo);
			lblSub.setFont(Estilo.fuente(Font.PLAIN, 13));
			lblSub.setForeground(Estilo.GRIS);
			cabecera.add(lblSub);
		}
		raiz.add(cabecera, BorderLayout.NORTH);

		cuerpo.setOpaque(false);
		cuerpo.setLayout(new BoxLayout(cuerpo, BoxLayout.Y_AXIS));

		JPanel centro = new JPanel(new BorderLayout());
		centro.setOpaque(false);
		centro.add(cuerpo, BorderLayout.NORTH);
		scroll = new JScrollPane(centro, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
				ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.setBorder(null);
		scroll.setOpaque(false);
		scroll.getViewport().setOpaque(false);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		raiz.add(scroll, BorderLayout.CENTER);

		lblError.setFont(Estilo.fuente(Font.BOLD, 12));
		lblError.setForeground(Estilo.ROJO);

		BotonRedondeado btnCancelar = Estilo.boton("Cancelar", Estilo.TipoBoton.SECUNDARIO);
		btnCancelar.addActionListener(e -> dispose());
		btnAceptar.addActionListener(e -> aceptar());

		JPanel pie = new JPanel(new BorderLayout(0, 8));
		pie.setOpaque(false);
		pie.add(lblError, BorderLayout.NORTH);
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		botones.setOpaque(false);
		botones.add(btnCancelar);
		botones.add(btnAceptar);
		pie.add(botones, BorderLayout.SOUTH);
		raiz.add(pie, BorderLayout.SOUTH);

		getRootPane().setDefaultButton(btnAceptar);
	}

	// ---------------- Campos ----------------

	public DialogoFormulario texto(String clave, String etiqueta, String inicial, boolean requerido,
			Function<String, String> validador) {
		JTextField campo = new JTextField(inicial == null ? "" : inicial);
		return agregar(clave, etiqueta, campo, requerido, validador);
	}

	public DialogoFormulario clave(String clave, String etiqueta, boolean requerido,
			Function<String, String> validador) {
		return agregar(clave, etiqueta, new JPasswordField(), requerido, validador);
	}

	public DialogoFormulario combo(String clave, String etiqueta, String[] opciones, String inicial) {
		JComboBox<String> combo = new JComboBox<>(opciones);
		combo.setFont(Estilo.fuente(Font.PLAIN, 14));
		combo.setBackground(Color.WHITE);
		if (inicial != null) {
			combo.setSelectedItem(inicial);
		}
		return agregar(clave, etiqueta, combo, false, null);
	}

	public DialogoFormulario deshabilitar(String clave) {
		campos.get(clave).componente.setEnabled(false);
		return this;
	}

	// El campo "clave" solo se muestra (y se valida) cuando el combo "claveCombo" tiene uno de esos valores
	public DialogoFormulario visibleSi(String clave, String claveCombo, String... valores) {
		Regla regla = new Regla();
		regla.clave = clave;
		regla.claveCombo = claveCombo;
		regla.valores = new ArrayList<>(Arrays.asList(valores));
		reglas.add(regla);

		@SuppressWarnings("unchecked")
		JComboBox<String> combo = (JComboBox<String>) campos.get(claveCombo).componente;
		combo.addItemListener(e -> {
			if (e.getStateChange() == ItemEvent.SELECTED) {
				actualizarVisibilidad();
				ajustarTamano();
			}
		});
		actualizarVisibilidad();
		return this;
	}

	public DialogoFormulario validadorGlobal(Function<Map<String, String>, String> validador) {
		this.validadorGlobal = validador;
		return this;
	}

	private DialogoFormulario agregar(String clave, String etiqueta, JComponent componente, boolean requerido,
			Function<String, String> validador) {
		Campo campo = new Campo();
		campo.clave = clave;
		campo.etiqueta = etiqueta;
		campo.componente = componente;
		campo.requerido = requerido;
		campo.validador = validador;

		if (componente instanceof JTextField) {
			JTextField texto = (JTextField) componente;
			texto.setFont(Estilo.fuente(Font.PLAIN, 14));
			texto.setForeground(Estilo.TEXTO);
			marcar(texto, Estilo.BORDE);
			texto.getDocument().addDocumentListener(new DocumentListener() {
				@Override
				public void insertUpdate(DocumentEvent e) {
					limpiarError(texto);
				}

				@Override
				public void removeUpdate(DocumentEvent e) {
					limpiarError(texto);
				}

				@Override
				public void changedUpdate(DocumentEvent e) {
					limpiarError(texto);
				}
			});
		}
		componente.setPreferredSize(new Dimension(400, 38));

		JLabel lbl = new JLabel(etiqueta);
		lbl.setFont(Estilo.fuente(Font.BOLD, 13));
		lbl.setForeground(Estilo.TEXTO);

		campo.fila = new JPanel(new BorderLayout(0, 4));
		campo.fila.setOpaque(false);
		campo.fila.setBorder(new EmptyBorder(8, 0, 0, 0));
		campo.fila.add(lbl, BorderLayout.NORTH);
		campo.fila.add(componente, BorderLayout.CENTER);

		campos.put(clave, campo);
		cuerpo.add(campo.fila);
		return this;
	}

	private void limpiarError(JTextField campo) {
		marcar(campo, Estilo.BORDE);
		lblError.setText(" ");
	}

	private static void marcar(JComponent componente, Color color) {
		componente.setBorder(BorderFactory.createCompoundBorder(new LineBorder(color, 2, true),
				new EmptyBorder(0, 10, 0, 10)));
	}

	private void actualizarVisibilidad() {
		for (Regla regla : reglas) {
			@SuppressWarnings("unchecked")
			JComboBox<String> combo = (JComboBox<String>) campos.get(regla.claveCombo).componente;
			boolean visible = regla.valores.contains(String.valueOf(combo.getSelectedItem()));
			campos.get(regla.clave).fila.setVisible(visible);
		}
	}

	// ---------------- Mostrar y validar ----------------

	private String valor(Campo campo) {
		JComponent c = campo.componente;
		if (c instanceof JPasswordField) {
			return new String(((JPasswordField) c).getPassword());
		}
		if (c instanceof JTextField) {
			return ((JTextField) c).getText().trim();
		}
		Object elegido = ((JComboBox<?>) c).getSelectedItem();
		return elegido == null ? "" : elegido.toString();
	}

	private void error(Campo campo, String mensaje) {
		lblError.setText(mensaje);
		if (campo.componente instanceof JTextField) {
			marcar(campo.componente, Estilo.ROJO);
		}
		campo.componente.requestFocusInWindow();
	}

	private void aceptar() {
		LinkedHashMap<String, String> valores = new LinkedHashMap<>();

		for (Campo campo : campos.values()) {
			if (!campo.fila.isVisible()) {
				continue;
			}

			String valor = valor(campo);
			String nombre = campo.etiqueta.replace("*", "").trim();

			if (campo.requerido && valor.isEmpty()) {
				error(campo, "El campo \"" + nombre + "\" es obligatorio.");
				return;
			}
			if (campo.validador != null && (campo.requerido || !valor.isEmpty())) {
				String mensaje = campo.validador.apply(valor);
				if (mensaje != null) {
					error(campo, nombre + ": " + mensaje);
					return;
				}
			}
			valores.put(campo.clave, valor);
		}

		if (validadorGlobal != null) {
			String mensaje = validadorGlobal.apply(valores);
			if (mensaje != null) {
				lblError.setText(mensaje);
				return;
			}
		}

		resultado = valores;
		dispose();
	}

	private void ajustarTamano() {
		Dimension contenido = cuerpo.getPreferredSize();
		// El formulario usa como maximo el 70% del alto de la pantalla (con scroll si no cabe)
		int maximo = (int) (java.awt.Toolkit.getDefaultToolkit().getScreenSize().height * 0.7);
		scroll.setPreferredSize(new Dimension(contenido.width + 24, Math.min(contenido.height + 8, Math.max(maximo, 360))));
		pack();
		setLocationRelativeTo(getOwner());
	}

	// Muestra la ventana (modal). Devuelve los valores, o null si se cancelo
	public Map<String, String> mostrar(String textoBoton) {
		btnAceptar.setText(textoBoton);
		ajustarTamano();
		setVisible(true);
		return resultado;
	}

	// ---- Solo para pruebas automaticas (sin mostrar la ventana) ----

	Map<String, String> aceptarParaPrueba() {
		aceptar();
		return resultado;
	}

	String mensajeError() {
		return lblError.getText();
	}

	// Elige en un combo la primera opcion que empiece con el prefijo indicado
	void elegirPorPrefijo(String clave, String prefijo) {
		JComboBox<?> combo = (JComboBox<?>) campos.get(clave).componente;
		for (int i = 0; i < combo.getItemCount(); i++) {
			if (String.valueOf(combo.getItemAt(i)).startsWith(prefijo)) {
				combo.setSelectedIndex(i);
				return;
			}
		}
	}

	void poner(String clave, String texto) {
		JComponent c = campos.get(clave).componente;
		if (c instanceof JTextField) {
			((JTextField) c).setText(texto);
		} else {
			((JComboBox<?>) c).setSelectedItem(texto);
		}
	}

}
