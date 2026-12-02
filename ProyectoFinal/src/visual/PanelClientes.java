package visual;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.regex.Pattern;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.ListSelectionModel;
import javax.swing.BorderFactory;
import javax.swing.SwingConstants;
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
import logico.Cliente;

public class PanelClientes extends JPanel {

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

    private JTextField txtCedula;
    private JTextField txtNombre;
    private JTextField txtApellido;
    private JTextField txtTelefono;
    private JTextField txtCorreo;
    private JTextField txtDireccion;
    private JTextField txtUsuario;
    private JPasswordField txtClave;

    private JTable tablaClientes;

    private Altice altice;

    public PanelClientes() {

        altice = Altice.getInstancia();

        /*
         * ======================================================
         * CONFIGURACIÓN GENERAL
         * ======================================================
         *
         * El panel ahora aprovecha el espacio disponible de la
         * ventana en lugar de depender de posiciones rígidas.
         */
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

        JLabel lblTitulo = new JLabel("GESTIÓN DE CLIENTES");
        lblTitulo.setBounds(30, 12, 600, 32);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        lblTitulo.setForeground(BLANCO);
        panelTitulo.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel(
                "Administración y registro de clientes de Altice"
        );
        lblSubtitulo.setBounds(32, 45, 700, 20);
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
        // PANEL DEL FORMULARIO
        // ======================================================

        JPanel panelFormulario = new JPanel(new BorderLayout(0, 8));
        panelFormulario.setBackground(BLANCO);
        panelFormulario.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDE, 1, true),
                        new EmptyBorder(12, 20, 12, 20)
                )
        );

        JLabel lblDatos = new JLabel("Información del cliente");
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

        // ======================================================
        // FILA 1
        // ======================================================

        gbc.gridy = 0;

        agregarEtiquetaGrid(
                panelCampos,
                "Cédula:",
                0,
                gbc
        );

        txtCedula = crearCampoGrid(
                panelCampos,
                1,
                gbc
        );

        agregarEtiquetaGrid(
                panelCampos,
                "Correo electrónico:",
                2,
                gbc
        );

        txtCorreo = crearCampoGrid(
                panelCampos,
                3,
                gbc
        );

        // ======================================================
        // FILA 2
        // ======================================================

        gbc.gridy = 1;

        agregarEtiquetaGrid(
                panelCampos,
                "Nombre:",
                0,
                gbc
        );

        txtNombre = crearCampoGrid(
                panelCampos,
                1,
                gbc
        );

        agregarEtiquetaGrid(
                panelCampos,
                "Dirección:",
                2,
                gbc
        );

        txtDireccion = crearCampoGrid(
                panelCampos,
                3,
                gbc
        );

        // ======================================================
        // FILA 3
        // ======================================================

        gbc.gridy = 2;

        agregarEtiquetaGrid(
                panelCampos,
                "Apellido:",
                0,
                gbc
        );

        txtApellido = crearCampoGrid(
                panelCampos,
                1,
                gbc
        );

        agregarEtiquetaGrid(
                panelCampos,
                "Usuario:",
                2,
                gbc
        );

        txtUsuario = crearCampoGrid(
                panelCampos,
                3,
                gbc
        );

        // ======================================================
        // FILA 4
        // ======================================================

        gbc.gridy = 3;

        agregarEtiquetaGrid(
                panelCampos,
                "Teléfono:",
                0,
                gbc
        );

        txtTelefono = crearCampoGrid(
                panelCampos,
                1,
                gbc
        );

        agregarEtiquetaGrid(
                panelCampos,
                "Contraseña:",
                2,
                gbc
        );

        txtClave = new JPasswordField();
        configurarCampo(txtClave);

        GridBagConstraints campoClave = new GridBagConstraints();
        campoClave.gridx = 3;
        campoClave.gridy = 3;
        campoClave.weightx = 1.0;
        campoClave.fill = GridBagConstraints.HORIZONTAL;
        campoClave.insets = new Insets(5, 8, 5, 0);

        panelCampos.add(txtClave, campoClave);

        panelFormulario.add(panelCampos, BorderLayout.CENTER);

        // ======================================================
        // BOTONES
        // ======================================================

        JPanel panelBotones = new JPanel(new BorderLayout());
        panelBotones.setOpaque(false);

        JPanel panelBotonesDerecha = new JPanel();
        panelBotonesDerecha.setOpaque(false);

        JButton btnRegistrar = new JButton("Registrar cliente");
        btnRegistrar.setPreferredSize(new Dimension(175, 40));
        configurarBotonPrincipal(btnRegistrar);

        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setPreferredSize(new Dimension(140, 40));
        configurarBotonSecundario(btnLimpiar);

        panelBotonesDerecha.add(btnRegistrar);
        panelBotonesDerecha.add(btnLimpiar);

        panelBotones.add(panelBotonesDerecha, BorderLayout.EAST);

        panelFormulario.add(
                panelBotones,
                BorderLayout.SOUTH
        );

        panelCentro.add(
                panelFormulario,
                BorderLayout.NORTH
        );

        // ======================================================
        // VALIDACIONES AL ESCRIBIR
        // ======================================================

        configurarFiltros();

        // ======================================================
        // PANEL DE LA TABLA
        // ======================================================

        JPanel panelTabla = new JPanel(new BorderLayout(0, 8));
        panelTabla.setBackground(BLANCO);
        panelTabla.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDE, 1, true),
                        new EmptyBorder(12, 18, 15, 18)
                )
        );

        JLabel lblTabla = new JLabel("Clientes registrados");
        lblTabla.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblTabla.setForeground(AZUL_OSCURO);
        lblTabla.setPreferredSize(new Dimension(0, 28));

        panelTabla.add(lblTabla, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setBorder(new LineBorder(BORDE, 1));
        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        tablaClientes = new JTable();
        configurarTabla();

        scrollPane.setViewportView(tablaClientes);

        /*
         * BorderLayout.CENTER hace que la tabla ocupe todo el
         * espacio restante del panel, tanto horizontal como
         * verticalmente.
         */
        panelTabla.add(
                scrollPane,
                BorderLayout.CENTER
        );

        panelCentro.add(
                panelTabla,
                BorderLayout.CENTER
        );

        add(
                panelCentro,
                BorderLayout.CENTER
        );

        // ======================================================
        // CARGAR DATOS
        // ======================================================

        cargarTabla();

        // ======================================================
        // EVENTO REGISTRAR
        // ======================================================

        btnRegistrar.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                registrarCliente();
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
    }

    // ==========================================================
    // CREAR ETIQUETAS
    // ==========================================================

    private void agregarEtiquetaGrid(
            JPanel panel,
            String texto,
            int columna,
            GridBagConstraints base) {

        JLabel etiqueta = new JLabel(texto);

        etiqueta.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        etiqueta.setForeground(TEXTO);

        etiqueta.setHorizontalAlignment(
                SwingConstants.LEFT
        );

        GridBagConstraints gbc =
                (GridBagConstraints) base.clone();

        gbc.gridx = columna;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(
                5,
                columna == 0 ? 0 : 8,
                5,
                columna == 2 ? 8 : 20
        );

        panel.add(etiqueta, gbc);
    }

    // ==========================================================
    // CREAR CAMPOS
    // ==========================================================

    private JTextField crearCampoGrid(
            JPanel panel,
            int columna,
            GridBagConstraints base) {

        JTextField campo = new JTextField();

        configurarCampo(campo);

        GridBagConstraints gbc =
                (GridBagConstraints) base.clone();

        gbc.gridx = columna;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(
                5,
                8,
                5,
                columna == 1 ? 20 : 0
        );

        panel.add(campo, gbc);

        return campo;
    }

    // ==========================================================
    // ESTILO DE LOS CAMPOS
    // ==========================================================

    private void configurarCampo(JTextField campo) {

        campo.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );

        campo.setForeground(TEXTO);
        campo.setBackground(new Color(250, 252, 255));

        campo.setBorder(
                new LineBorder(BORDE, 1, true)
        );

        campo.setMargin(
                new java.awt.Insets(4, 10, 4, 10)
        );

        campo.setPreferredSize(
                new Dimension(0, 34)
        );
    }

    // ==========================================================
    // BOTÓN PRINCIPAL
    // ==========================================================

    private void configurarBotonPrincipal(
            JButton boton) {

        boton.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        boton.setForeground(BLANCO);
        boton.setBackground(AZUL_PRINCIPAL);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);

        boton.setCursor(
                new java.awt.Cursor(
                        java.awt.Cursor.HAND_CURSOR
                )
        );
    }

    // ==========================================================
    // BOTÓN SECUNDARIO
    // ==========================================================

    private void configurarBotonSecundario(
            JButton boton) {

        boton.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        boton.setForeground(AZUL_OSCURO);
        boton.setBackground(AZUL_CLARO);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);

        boton.setCursor(
                new java.awt.Cursor(
                        java.awt.Cursor.HAND_CURSOR
                )
        );
    }

    // ==========================================================
    // CONFIGURAR TABLA
    // ==========================================================

    private void configurarTabla() {

        tablaClientes.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        tablaClientes.setForeground(TEXTO);
        tablaClientes.setBackground(BLANCO);

        tablaClientes.setRowHeight(32);

        tablaClientes.setShowVerticalLines(false);
        tablaClientes.setShowHorizontalLines(true);

        tablaClientes.setGridColor(
                new Color(230, 236, 244)
        );

        tablaClientes.setSelectionBackground(
                AZUL_CLARO
        );

        tablaClientes.setSelectionForeground(
                AZUL_OSCURO
        );

        tablaClientes.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tablaClientes.setFillsViewportHeight(true);

        JTableHeader encabezado =
                tablaClientes.getTableHeader();

        encabezado.setBackground(AZUL_OSCURO);
        encabezado.setForeground(BLANCO);

        encabezado.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        encabezado.setPreferredSize(
                new Dimension(0, 38)
        );

        encabezado.setReorderingAllowed(false);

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
                                new EmptyBorder(
                                        0,
                                        8,
                                        0,
                                        8
                                )
                        );

                        if (isSelected) {

                            setBackground(AZUL_CLARO);
                            setForeground(AZUL_OSCURO);

                        } else {

                            if (row % 2 == 0) {
                                setBackground(BLANCO);
                            } else {
                                setBackground(
                                        new Color(
                                                246,
                                                249,
                                                253
                                        )
                                );
                            }

                            setForeground(TEXTO);
                        }

                        return this;
                    }
                };

        tablaClientes.setDefaultRenderer(
                Object.class,
                renderizador
        );
    }

    // ==========================================================
    // CONFIGURAR FILTROS DE LOS CAMPOS
    // ==========================================================

    private void configurarFiltros() {

        aplicarFiltro(
                txtCedula,
                "[0-9/-]*",
                13
        );

        aplicarFiltro(
                txtNombre,
                "[\\p{L} .'-]*",
                40
        );

        aplicarFiltro(
                txtApellido,
                "[\\p{L} .'-]*",
                40
        );

        aplicarFiltro(
                txtTelefono,
                "[0-9/-]*",
                12
        );

        aplicarFiltro(
                txtCorreo,
                "[A-Za-z0-9._%+@-]*",
                100
        );

        aplicarFiltro(
                txtDireccion,
                "[\\p{L}\\p{N} .,/#'-]*",
                150
        );

        aplicarFiltro(
                txtUsuario,
                "[A-Za-z0-9._-]*",
                30
        );
    }

    // ==========================================================
    // MÉTODO GENERAL PARA FILTRAR ENTRADAS
    // ==========================================================

    private void aplicarFiltro(
            JTextField campo,
            String expresion,
            int longitudMaxima) {

        AbstractDocument documento =
                (AbstractDocument) campo.getDocument();

        documento.setDocumentFilter(
                new FiltroEntrada(
                        expresion,
                        longitudMaxima
                )
        );
    }

    // ==========================================================
    // FILTRO PERSONALIZADO
    // ==========================================================

    private class FiltroEntrada
            extends DocumentFilter {

        private Pattern patron;
        private int longitudMaxima;

        public FiltroEntrada(
                String expresion,
                int longitudMaxima) {

            patron = Pattern.compile(expresion);
            this.longitudMaxima = longitudMaxima;
        }

        @Override
        public void insertString(
                FilterBypass fb,
                int offset,
                String texto,
                AttributeSet attr)
                throws BadLocationException {

            reemplazar(
                    fb,
                    offset,
                    0,
                    texto,
                    attr
            );
        }

        @Override
        public void replace(
                FilterBypass fb,
                int offset,
                int length,
                String texto,
                AttributeSet attrs)
                throws BadLocationException {

            reemplazar(
                    fb,
                    offset,
                    length,
                    texto,
                    attrs
            );
        }

        private void reemplazar(
                FilterBypass fb,
                int offset,
                int length,
                String texto,
                AttributeSet attrs)
                throws BadLocationException {

            if (texto == null) {
                return;
            }

            String actual =
                    fb.getDocument().getText(
                            0,
                            fb.getDocument().getLength()
                    );

            String nuevo =
                    actual.substring(0, offset)
                            + texto
                            + actual.substring(
                                    offset + length
                            );

            if (nuevo.length() <= longitudMaxima
                    && patron.matcher(nuevo).matches()) {

                fb.replace(
                        offset,
                        length,
                        texto,
                        attrs
                );
            }
        }
    }

    // ==========================================================
    // REGISTRAR CLIENTE
    // ==========================================================

    private void registrarCliente() {

        String cedula =
                txtCedula.getText().trim();

        String nombre =
                txtNombre.getText().trim();

        String apellido =
                txtApellido.getText().trim();

        String telefono =
                txtTelefono.getText().trim();

        String correo =
                txtCorreo.getText().trim();

        String direccion =
                txtDireccion.getText().trim();

        String usuario =
                txtUsuario.getText().trim();

        char[] claveCaracteres =
                txtClave.getPassword();

        String clave =
                new String(claveCaracteres).trim();

        if (cedula.isEmpty()
                || nombre.isEmpty()
                || apellido.isEmpty()
                || telefono.isEmpty()
                || correo.isEmpty()
                || direccion.isEmpty()
                || usuario.isEmpty()
                || clave.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Debe completar todos los campos.",
                    "Datos incompletos",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (!validarCedulaDominicana(cedula)) {

            JOptionPane.showMessageDialog(
                    this,
                    "La cédula dominicana no es válida.\n"
                            + "Debe contener 11 dígitos y tener "
                            + "un dígito verificador correcto.",
                    "Cédula incorrecta",
                    JOptionPane.ERROR_MESSAGE
            );

            txtCedula.requestFocus();
            return;
        }

        if (!validarNombre(nombre)
                || !validarNombre(apellido)) {

            JOptionPane.showMessageDialog(
                    this,
                    "El nombre y el apellido deben contener "
                            + "al menos una letra y tener un formato válido.",
                    "Nombre incorrecto",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        if (!validarTelefonoDominicano(telefono)) {

            JOptionPane.showMessageDialog(
                    this,
                    "El teléfono debe tener 10 dígitos "
                            + "y comenzar con 809, 829 o 849.",
                    "Teléfono incorrecto",
                    JOptionPane.ERROR_MESSAGE
            );

            txtTelefono.requestFocus();
            return;
        }

        if (!validarCorreo(correo)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Introduzca un correo electrónico válido.",
                    "Correo incorrecto",
                    JOptionPane.ERROR_MESSAGE
            );

            txtCorreo.requestFocus();
            return;
        }

        if (direccion.length() < 5) {

            JOptionPane.showMessageDialog(
                    this,
                    "La dirección debe contener al menos 5 caracteres.",
                    "Dirección incorrecta",
                    JOptionPane.ERROR_MESSAGE
            );

            txtDireccion.requestFocus();
            return;
        }

        if (usuario.length() < 4) {

            JOptionPane.showMessageDialog(
                    this,
                    "El usuario debe tener al menos 4 caracteres.",
                    "Usuario incorrecto",
                    JOptionPane.ERROR_MESSAGE
            );

            txtUsuario.requestFocus();
            return;
        }

        if (!validarClave(clave)) {

            JOptionPane.showMessageDialog(
                    this,
                    "La contraseña debe tener al menos 8 caracteres, "
                            + "una letra y un número.",
                    "Contraseña incorrecta",
                    JOptionPane.ERROR_MESSAGE
            );

            txtClave.requestFocus();
            return;
        }

        // ======================================================
        // NORMALIZAR DATOS
        // ======================================================

        cedula = formatearCedula(cedula);
        telefono = formatearTelefono(telefono);

        // ======================================================
        // GENERAR CÓDIGO
        // ======================================================

        int id = Altice.getGeneradorIdPersona();
        String codigo;

        boolean repetido;

        do {

            codigo = "CLI-" + id;
            repetido = false;

            for (Cliente c : altice.obtenerClientes()) {

                if (c.getCodigo()
                        .equalsIgnoreCase(codigo)) {

                    id++;
                    repetido = true;
                    break;
                }
            }

        } while (repetido);

        Altice.setGeneradorIdPersona(id + 1);

        // ======================================================
        // CREAR CLIENTE
        // ======================================================

        Cliente cliente =
                new Cliente(
                        cedula,
                        nombre,
                        apellido,
                        telefono,
                        correo,
                        direccion,
                        codigo,
                        new Date()
                );

        // ======================================================
        // CONFIGURAR CREDENCIALES
        // ======================================================

        cliente.setUsuario(usuario);
        cliente.setClave(clave);

        // ======================================================
        // REGISTRAR EN ALTICE
        // ======================================================

        boolean registrado =
                altice.registrarCliente(cliente);

        if (registrado) {

            JOptionPane.showMessageDialog(
                    this,
                    "Cliente registrado correctamente.\n"
                            + "Código: "
                            + cliente.getCodigo(),
                    "Registro exitoso",
                    JOptionPane.INFORMATION_MESSAGE
            );

            limpiarCampos();
            cargarTabla();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo registrar el cliente.\n"
                            + "Verifique que la cédula, usuario "
                            + "o código no estén repetidos.",
                    "Error de registro",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        java.util.Arrays.fill(
                claveCaracteres,
                '\0'
        );
    }

    // ==========================================================
    // VALIDAR CÉDULA DOMINICANA
    // ==========================================================

    private boolean validarCedulaDominicana(
            String cedula) {

        String numero =
                cedula.replaceAll("[/-]", "");

        if (!numero.matches("[0-9]{11}")) {
            return false;
        }

        if (numero.matches("(\\d)\\1{10}")) {
            return false;
        }

        int suma = 0;

        for (int i = 0; i < 10; i++) {

            int digito =
                    Character.getNumericValue(
                            numero.charAt(i)
                    );

            int multiplicador =
                    (i % 2 == 0) ? 1 : 2;

            int resultado =
                    digito * multiplicador;

            if (resultado > 9) {
                resultado -= 9;
            }

            suma += resultado;
        }

        int verificador =
                (10 - (suma % 10)) % 10;

        int ultimoDigito =
                Character.getNumericValue(
                        numero.charAt(10)
                );

        return verificador == ultimoDigito;
    }

    // ==========================================================
    // FORMATEAR CÉDULA
    // ==========================================================

    private String formatearCedula(
            String cedula) {

        String numero =
                cedula.replaceAll("[/-]", "");

        return numero.substring(0, 3)
                + "-"
                + numero.substring(3, 10)
                + "-"
                + numero.substring(10);
    }

    // ==========================================================
    // VALIDAR TELÉFONO DOMINICANO
    // ==========================================================

    private boolean validarTelefonoDominicano(
            String telefono) {

        String numero =
                telefono.replaceAll("[/-]", "");

        if (!numero.matches("[0-9]{10}")) {
            return false;
        }

        String prefijo =
                numero.substring(0, 3);

        return prefijo.equals("809")
                || prefijo.equals("829")
                || prefijo.equals("849");
    }

    // ==========================================================
    // FORMATEAR TELÉFONO
    // ==========================================================

    private String formatearTelefono(
            String telefono) {

        String numero =
                telefono.replaceAll("[/-]", "");

        return numero.substring(0, 3)
                + "-"
                + numero.substring(3, 6)
                + "-"
                + numero.substring(6);
    }

    // ==========================================================
    // VALIDAR NOMBRE Y APELLIDO
    // ==========================================================

    private boolean validarNombre(
            String nombre) {

        return nombre.matches(
                "[\\p{L}]+([ .'-][\\p{L}]+)*"
        );
    }

    // ==========================================================
    // VALIDAR CORREO
    // ==========================================================

    private boolean validarCorreo(
            String correo) {

        if (correo.length() > 100) {
            return false;
        }

        return Pattern.matches(
                "^[A-Za-z0-9_%+.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
                correo
        );
    }

    // ==========================================================
    // VALIDAR CONTRASEÑA
    // ==========================================================

    private boolean validarClave(
            String clave) {

        if (clave.length() < 8
                || clave.length() > 64) {

            return false;
        }

        boolean tieneLetra = false;
        boolean tieneNumero = false;

        for (int i = 0;
                i < clave.length();
                i++) {

            char caracter =
                    clave.charAt(i);

            if (Character.isLetter(caracter)) {
                tieneLetra = true;
            }

            if (Character.isDigit(caracter)) {
                tieneNumero = true;
            }
        }

        return tieneLetra && tieneNumero;
    }

    // ==========================================================
    // CARGAR TABLA
    // ==========================================================

    private void cargarTabla() {

        DefaultTableModel modelo =
                new DefaultTableModel() {

                    private static final long serialVersionUID = 1L;

                    @Override
                    public boolean isCellEditable(
                            int fila,
                            int columna) {

                        return false;
                    }
                };

        modelo.addColumn("Código");
        modelo.addColumn("Cédula");
        modelo.addColumn("Nombre");
        modelo.addColumn("Apellido");
        modelo.addColumn("Teléfono");
        modelo.addColumn("Correo");
        modelo.addColumn("Usuario");
        modelo.addColumn("Estado");
        modelo.addColumn("Fecha registro");

        ArrayList<Cliente> clientes =
                altice.obtenerClientes();

        SimpleDateFormat formatoFecha =
                new SimpleDateFormat(
                        "dd/MM/yyyy"
                );

        for (Cliente cliente : clientes) {

            modelo.addRow(
                    new Object[]{

                            cliente.getCodigo(),
                            cliente.getCedula(),
                            cliente.getNombre(),
                            cliente.getApellido(),
                            cliente.getTelefono(),
                            cliente.getCorreo(),
                            cliente.getUsuario(),
                            cliente.isActivo()
                                    ? "Activo"
                                    : "Inactivo",
                            cliente.getFechaRegistro() != null
                                    ? formatoFecha.format(
                                            cliente.getFechaRegistro()
                                    )
                                    : "Sin fecha"

                    }
            );
        }

        tablaClientes.setModel(modelo);

        configurarTabla();

        /*
         * ======================================================
         * ANCHOS INICIALES DE LAS COLUMNAS
         * ======================================================
         *
         * Estos valores evitan que las columnas importantes
         * queden excesivamente comprimidas.
         */
        int[] anchos = {
                90,   // Código
                115,  // Cédula
                140,  // Nombre
                140,  // Apellido
                125,  // Teléfono
                240,  // Correo
                120,  // Usuario
                100,  // Estado
                130   // Fecha
        };

        for (int i = 0;
                i < anchos.length
                && i < tablaClientes.getColumnCount();
                i++) {

            tablaClientes
                    .getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(
                            anchos[i]
                    );
        }
    }

    // ==========================================================
    // LIMPIAR CAMPOS
    // ==========================================================

    private void limpiarCampos() {

        txtCedula.setText("");
        txtNombre.setText("");
        txtApellido.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        txtDireccion.setText("");
        txtUsuario.setText("");
        txtClave.setText("");

        txtCedula.requestFocus();
    }
}