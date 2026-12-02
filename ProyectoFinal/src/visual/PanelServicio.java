
package visual;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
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
import javax.swing.JTextField;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

import logico.Altice;
import logico.Servicio;

public class PanelServicio extends JPanel {

    private static final long serialVersionUID = 1L;

    // PALETA DE COLORES

    private final Color AZUL_OSCURO = new Color(13, 71, 161);
    private final Color AZUL_PRINCIPAL = new Color(25, 118, 210);
    private final Color AZUL_CLARO = new Color(227, 242, 253);
    private final Color FONDO = new Color(243, 247, 252);
    private final Color BLANCO = Color.WHITE;
    private final Color TEXTO = new Color(45, 55, 72);
    private final Color BORDE = new Color(215, 225, 238);

    private JTextField txtNombre;
    private JTextField txtDescripcion;
    private JTextField txtPrecio;

    private JTable tablaServicios;

    private Altice altice;

    public PanelServicio() {

        altice = Altice.getInstancia();

        setLayout(new BorderLayout(0, 15));
        setBorder(new EmptyBorder(18, 22, 18, 22));
        setBackground(FONDO);

        // PANEL SUPERIOR

        JPanel panelSuperior = new JPanel(new BorderLayout(0, 15));
        panelSuperior.setBackground(FONDO);

        // ENCABEZADO

        JPanel panelTitulo = new JPanel(new BorderLayout());
        panelTitulo.setPreferredSize(new Dimension(0, 75));
        panelTitulo.setBackground(AZUL_OSCURO);
        panelTitulo.setBorder(new EmptyBorder(10, 25, 10, 20));

        JLabel lblTitulo = new JLabel("GESTIÓN DE SERVICIOS");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        lblTitulo.setForeground(BLANCO);

        JLabel lblSubtitulo = new JLabel(
                "Administración y registro de servicios de Altice"
        );
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSubtitulo.setForeground(new Color(210, 225, 245));

        JPanel textosTitulo = new JPanel();
        textosTitulo.setLayout(
                new BoxLayout(textosTitulo, BoxLayout.Y_AXIS)
        );
        textosTitulo.setOpaque(false);
        textosTitulo.add(lblTitulo);
        textosTitulo.add(Box.createVerticalStrut(3));
        textosTitulo.add(lblSubtitulo);

        panelTitulo.add(textosTitulo, BorderLayout.CENTER);

        panelSuperior.add(panelTitulo, BorderLayout.NORTH);

        // CONTENEDOR DEL FORMULARIO Y LOS BOTONES

        JPanel panelContenidoSuperior = new JPanel(
                new BorderLayout(0, 10)
        );
        panelContenidoSuperior.setOpaque(false);

        // PANEL DEL FORMULARIO

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBackground(BLANCO);
        panelFormulario.setBorder(
                new LineBorder(BORDE, 1, true)
        );
        panelFormulario.setPreferredSize(new Dimension(0, 225));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(9, 18, 9, 18);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblDatos = new JLabel("Información del servicio");
        lblDatos.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblDatos.setForeground(AZUL_OSCURO);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        panelFormulario.add(lblDatos, gbc);

        // NOMBRE

        agregarEtiqueta(
                panelFormulario,
                "Nombre del servicio:",
                0,
                1
        );

        txtNombre = crearCampo(
                panelFormulario,
                1,
                1
        );

        // DESCRIPCIÓN

        agregarEtiqueta(
                panelFormulario,
                "Descripción:",
                0,
                2
        );

        txtDescripcion = crearCampo(
                panelFormulario,
                1,
                2
        );

        // PRECIO

        agregarEtiqueta(
                panelFormulario,
                "Precio:",
                0,
                3
        );

        txtPrecio = crearCampo(
                panelFormulario,
                1,
                3
        );

        panelContenidoSuperior.add(
                panelFormulario,
                BorderLayout.CENTER
        );

        // VALIDACIONES AL ESCRIBIR

        aplicarFiltro(txtNombre, "[^\\p{Cntrl}]*", 80);
        aplicarFiltro(txtDescripcion, "[^\\p{Cntrl}]*", 500);
        aplicarFiltro(txtPrecio, "\\d*(\\.\\d{0,2})?", 12);

        // BOTONES

        JPanel panelBotones = new JPanel(new BorderLayout());
        panelBotones.setOpaque(false);
        panelBotones.setPreferredSize(new Dimension(0, 50));

        JPanel panelBotonesDerecha = new JPanel();
        panelBotonesDerecha.setLayout(
                new BoxLayout(panelBotonesDerecha, BoxLayout.X_AXIS)
        );
        panelBotonesDerecha.setOpaque(false);

        JButton btnRegistrar = new JButton("Registrar servicio");
        configurarBotonPrincipal(btnRegistrar);
        btnRegistrar.setPreferredSize(new Dimension(175, 40));
        btnRegistrar.setMaximumSize(new Dimension(175, 40));

        JButton btnLimpiar = new JButton("Limpiar");
        configurarBotonSecundario(btnLimpiar);
        btnLimpiar.setPreferredSize(new Dimension(150, 40));
        btnLimpiar.setMaximumSize(new Dimension(150, 40));

        panelBotonesDerecha.add(btnRegistrar);
        panelBotonesDerecha.add(Box.createHorizontalStrut(12));
        panelBotonesDerecha.add(btnLimpiar);

        panelBotones.add(
                panelBotonesDerecha,
                BorderLayout.EAST
        );

        panelContenidoSuperior.add(
                panelBotones,
                BorderLayout.SOUTH
        );

        panelSuperior.add(
                panelContenidoSuperior,
                BorderLayout.CENTER
        );

        // PANEL DE SERVICIOS REGISTRADOS

        JPanel panelTabla = new JPanel(new BorderLayout(0, 10));
        panelTabla.setBackground(BLANCO);
        panelTabla.setBorder(
                new EmptyBorder(15, 18, 15, 18)
        );

        JLabel lblTabla = new JLabel("Servicios registrados");
        lblTabla.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblTabla.setForeground(AZUL_OSCURO);

        panelTabla.add(lblTabla, BorderLayout.NORTH);

        tablaServicios = new JTable();
        configurarTabla();

        // TABLA ESTÁTICA: SIN SCROLLPANE

        JTableHeader encabezado = tablaServicios.getTableHeader();

        JPanel panelContenidoTabla = new JPanel(new BorderLayout());
        panelContenidoTabla.setBackground(BLANCO);
        panelContenidoTabla.setBorder(
                new LineBorder(BORDE, 1)
        );

        panelContenidoTabla.add(encabezado, BorderLayout.NORTH);
        panelContenidoTabla.add(tablaServicios, BorderLayout.CENTER);

        panelTabla.add(panelContenidoTabla, BorderLayout.CENTER);

        // DISTRIBUCIÓN PRINCIPAL DE LA PANTALLA

        add(panelSuperior, BorderLayout.NORTH);
        add(panelTabla, BorderLayout.CENTER);

        // CARGAR DATOS

        cargarTabla();

        // EVENTO REGISTRAR

        btnRegistrar.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                registrarServicio();
            }
        });

        // EVENTO LIMPIAR

        btnLimpiar.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                limpiarCampos();
            }
        });
    }

    // CREAR ETIQUETAS

    private void agregarEtiqueta(
            JPanel panel,
            String texto,
            int columna,
            int fila) {

        JLabel etiqueta = new JLabel(texto);

        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 13));
        etiqueta.setForeground(TEXTO);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = columna;
        gbc.gridy = fila;
        gbc.insets = new Insets(9, 18, 9, 18);
        gbc.anchor = GridBagConstraints.WEST;

        panel.add(etiqueta, gbc);
    }

    // CREAR CAMPOS

    private JTextField crearCampo(
            JPanel panel,
            int columna,
            int fila) {

        JTextField campo = new JTextField();

        configurarCampo(campo);

        campo.setPreferredSize(new Dimension(200, 34));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = columna;
        gbc.gridy = fila;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(9, 18, 9, 18);

        panel.add(campo, gbc);

        return campo;
    }

    // ESTILO DE LOS CAMPOS

    private void configurarCampo(JTextField campo) {

        campo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        campo.setForeground(TEXTO);
        campo.setBackground(new Color(250, 252, 255));

        campo.setBorder(
                new LineBorder(BORDE, 1, true)
        );

        campo.setMargin(new Insets(4, 10, 4, 10));
    }

    // BOTÓN PRINCIPAL

    private void configurarBotonPrincipal(JButton boton) {

        boton.setFont(new Font("SansSerif", Font.BOLD, 13));
        boton.setForeground(BLANCO);
        boton.setBackground(AZUL_PRINCIPAL);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);
        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
    }

    // BOTÓN SECUNDARIO

    private void configurarBotonSecundario(JButton boton) {

        boton.setFont(new Font("SansSerif", Font.BOLD, 13));
        boton.setForeground(AZUL_OSCURO);
        boton.setBackground(AZUL_CLARO);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);
        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
    }

    // CONFIGURAR TABLA

    private void configurarTabla() {

        tablaServicios.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        tablaServicios.setForeground(TEXTO);
        tablaServicios.setBackground(BLANCO);

        tablaServicios.setRowHeight(32);
        tablaServicios.setShowVerticalLines(false);
        tablaServicios.setShowHorizontalLines(true);

        tablaServicios.setGridColor(
                new Color(230, 236, 244)
        );

        tablaServicios.setSelectionBackground(AZUL_CLARO);
        tablaServicios.setSelectionForeground(AZUL_OSCURO);

        tablaServicios.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tablaServicios.setFillsViewportHeight(false);
        tablaServicios.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS
        );

        JTableHeader encabezado = tablaServicios.getTableHeader();

        encabezado.setBackground(AZUL_OSCURO);
        encabezado.setForeground(BLANCO);
        encabezado.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        encabezado.setPreferredSize(
                new Dimension(0, 35)
        );

        encabezado.setReorderingAllowed(false);

        // FILAS ALTERNADAS

        DefaultTableCellRenderer renderizador =
                new DefaultTableCellRenderer() {

            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                super.getTableCellRendererComponent(
                        table,
                        value,
                        isSelected,
                        hasFocus,
                        row,
                        column
                );

                setBorder(
                        new EmptyBorder(0, 8, 0, 8)
                );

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

        tablaServicios.setDefaultRenderer(
                Object.class,
                renderizador
        );
    }

    // REGISTRAR SERVICIO

    private void registrarServicio() {

        String nombre = txtNombre.getText().trim();

        String descripcion = txtDescripcion.getText().trim();

        String textoPrecio = txtPrecio.getText().trim();

        // VALIDAR CAMPOS VACÍOS

        if (nombre.isEmpty()
                || descripcion.isEmpty()
                || textoPrecio.isEmpty()) {

            mostrarError("Debe completar todos los campos.");
            return;
        }

        // VALIDAR NOMBRE

        if (nombre.length() < 2 || nombre.length() > 80
                || !nombre.matches(".*\\p{L}.*")) {

            mostrarError(
                    "El nombre debe tener entre 2 y 80 caracteres e incluir letras."
            );
            return;
        }

        // VALIDAR DESCRIPCIÓN

        if (descripcion.length() < 5 || descripcion.length() > 500) {

            mostrarError(
                    "La descripción debe tener entre 5 y 500 caracteres."
            );
            return;
        }

        // VALIDAR PRECIO

        BigDecimal precioDecimal;

        try {

            precioDecimal = new BigDecimal(textoPrecio);

        } catch (NumberFormatException e) {

            mostrarError("El precio debe ser un número válido.");
            return;
        }

        if (precioDecimal.compareTo(BigDecimal.ZERO) < 0) {

            mostrarError("El precio no puede ser negativo.");
            return;
        }

        if (precioDecimal.scale() > 2) {

            mostrarError(
                    "El precio solamente puede tener dos decimales."
            );
            return;
        }

        float precio = precioDecimal.floatValue();

        if (!Float.isFinite(precio)) {

            mostrarError(
                    "El precio introducido es demasiado grande."
            );
            return;
        }

        // GENERAR CÓDIGO AUTOMÁTICAMENTE

        String codigo = generarCodigoServicio();

        // CREAR SERVICIO

        Servicio servicio = new Servicio(
                codigo,
                nombre,
                descripcion,
                precio,
                true
        );

        // REGISTRAR SERVICIO

        boolean registrado = altice.registrarServicio(servicio);

        if (registrado) {

            JOptionPane.showMessageDialog(
                    this,
                    "Servicio registrado correctamente.\n"
                            + "Código generado: " + codigo,
                    "Registro exitoso",
                    JOptionPane.INFORMATION_MESSAGE
            );

            limpiarCampos();

            cargarTabla();

        } else {

            mostrarError(
                    "No se pudo registrar el servicio. "
                            + "Verifique los datos e inténtelo nuevamente."
            );
        }
    }

    // GENERAR CÓDIGO AUTOMÁTICAMENTE

    private String generarCodigoServicio() {

        ArrayList<Servicio> servicios = altice.obtenerServicios();

        Set<String> codigos = new HashSet<>();

        int siguiente = 1;

        Pattern patron = Pattern.compile(
                "SER-(\\d+)",
                Pattern.CASE_INSENSITIVE
        );

        for (Servicio servicio : servicios) {

            if (servicio.getCodigo() == null) {
                continue;
            }

            String codigoExistente =
                    servicio.getCodigo().trim().toUpperCase();

            codigos.add(codigoExistente);

            Matcher matcher = patron.matcher(codigoExistente);

            if (matcher.matches()) {

                try {

                    int numero = Integer.parseInt(matcher.group(1));

                    if (numero >= siguiente && numero < Integer.MAX_VALUE) {
                        siguiente = numero + 1;
                    }

                } catch (NumberFormatException e) {
                    // Ignorar códigos antiguos que no sean numéricos.
                }
            }
        }

        String codigo;

        do {

            codigo = String.format("SER-%04d", siguiente);
            siguiente++;

        } while (codigos.contains(codigo));

        return codigo;
    }

    // FILTROS DE ENTRADA

    private void aplicarFiltro(
            JTextField campo,
            String expresion,
            int maximoCaracteres) {

        AbstractDocument documento =
                (AbstractDocument) campo.getDocument();

        documento.setDocumentFilter(new DocumentFilter() {

            @Override
            public void insertString(
                    FilterBypass fb,
                    int offset,
                    String texto,
                    AttributeSet attr)
                    throws BadLocationException {

                if (texto == null) return;

                String actual = fb.getDocument().getText(
                        0,
                        fb.getDocument().getLength()
                );

                StringBuilder nuevo = new StringBuilder(actual);

                nuevo.insert(offset, texto);

                String resultado = nuevo.toString();

                if (resultado.length() <= maximoCaracteres
                        && resultado.matches(expresion)) {

                    super.insertString(fb, offset, texto, attr);
                }
            }

            @Override
            public void replace(
                    FilterBypass fb,
                    int offset,
                    int length,
                    String texto,
                    AttributeSet attr)
                    throws BadLocationException {

                if (texto == null) texto = "";

                String actual = fb.getDocument().getText(
                        0,
                        fb.getDocument().getLength()
                );

                StringBuilder nuevo = new StringBuilder(actual);

                nuevo.replace(offset, offset + length, texto);

                String resultado = nuevo.toString();

                if (resultado.length() <= maximoCaracteres
                        && resultado.matches(expresion)) {

                    super.replace(fb, offset, length, texto, attr);
                }
            }
        });
    }

    // MOSTRAR ERRORES

    private void mostrarError(String mensaje) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Validación",
                JOptionPane.WARNING_MESSAGE
        );
    }

    // CARGAR TABLA

    private void cargarTabla() {

        DefaultTableModel modelo = new DefaultTableModel() {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        modelo.addColumn("Código");
        modelo.addColumn("Nombre");
        modelo.addColumn("Descripción");
        modelo.addColumn("Precio");
        modelo.addColumn("Estado");

        ArrayList<Servicio> servicios = altice.obtenerServicios();

        for (Servicio servicio : servicios) {

            modelo.addRow(new Object[] {

                    servicio.getCodigo(),
                    servicio.getNombre(),
                    servicio.getDescripcion(),
                    servicio.getPrecio(),
                    servicio.isEstado() ? "Activo" : "Inactivo"

            });
        }

        tablaServicios.setModel(modelo);

        // RESTAURAR EL ESTILO DESPUÉS DE ACTUALIZAR EL MODELO

        configurarTabla();
    }

    // LIMPIAR CAMPOS

    private void limpiarCampos() {

        txtNombre.setText("");
        txtDescripcion.setText("");
        txtPrecio.setText("");

        txtNombre.requestFocus();
    }
}
