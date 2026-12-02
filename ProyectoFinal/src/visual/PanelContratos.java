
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
import java.util.ArrayList;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JList;
import javax.swing.DefaultListCellRenderer;
import javax.swing.BorderFactory;
import javax.swing.SwingConstants;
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
import logico.Cliente;
import logico.Comercial;
import logico.Contrato;
import logico.Plan;

public class PanelContratos extends JPanel {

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

    private JTextField txtDiaCorte;

    private JComboBox<Cliente> comboCliente;
    private JComboBox<Plan> comboPlan;
    private JComboBox<Comercial> comboComercial;

    private JTable tablaContratos;

    private Altice altice;

    // ==========================================================
    // CONSTRUCTOR
    // ==========================================================

    public PanelContratos() {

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

        JLabel lblTitulo = new JLabel("GESTIÓN DE CONTRATOS");
        lblTitulo.setBounds(30, 12, 600, 32);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        lblTitulo.setForeground(BLANCO);
        panelTitulo.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel(
                "Registre nuevos contratos y consulte los servicios contratados"
        );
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
        // TARJETA DE REGISTRO
        // ======================================================

        JPanel panelRegistro = new JPanel(new BorderLayout(0, 8));
        panelRegistro.setBackground(BLANCO);
        panelRegistro.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDE, 1, true),
                        new EmptyBorder(12, 20, 12, 20)
                )
        );

        panelRegistro.setPreferredSize(new Dimension(0, 225));
        panelRegistro.setMinimumSize(new Dimension(0, 225));
        panelRegistro.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 225)
        );

        JLabel lblRegistro = new JLabel(
                "Información para el nuevo contrato"
        );
        lblRegistro.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblRegistro.setForeground(AZUL_OSCURO);
        lblRegistro.setPreferredSize(new Dimension(0, 28));

        panelRegistro.add(lblRegistro, BorderLayout.NORTH);

        // ======================================================
        // CAMPOS DEL FORMULARIO
        // ======================================================

        JPanel panelCampos = new JPanel(new GridBagLayout());
        panelCampos.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(9, 8, 9, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // FILA 1: CLIENTE Y PLAN

        gbc.gridy = 0;

        agregarEtiquetaGrid(panelCampos, "Cliente:", 0, gbc);

        comboCliente = crearComboGrid(panelCampos, 1, gbc);
        configurarRendererCliente();

        agregarEtiquetaGrid(panelCampos, "Plan:", 2, gbc);

        comboPlan = crearComboGrid(panelCampos, 3, gbc);
        configurarRendererPlan();

        // FILA 2: COMERCIAL Y DÍA DE CORTE

        gbc.gridy = 1;

        agregarEtiquetaGrid(panelCampos, "Comercial:", 0, gbc);

        comboComercial = crearComboGrid(panelCampos, 1, gbc);
        configurarRendererComercial();

        agregarEtiquetaGrid(panelCampos, "Día de corte:", 2, gbc);

        txtDiaCorte = crearCampoGrid(panelCampos, 3, gbc);
        aplicarFiltroDiaCorte();

        panelRegistro.add(panelCampos, BorderLayout.CENTER);

        // ======================================================
        // INDICACIÓN Y BOTONES
        // ======================================================

        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setOpaque(false);

        JLabel lblAyudaCorte = new JLabel(
                "El día de corte debe estar comprendido entre el 1 y el 28."
        );
        lblAyudaCorte.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lblAyudaCorte.setForeground(GRIS);

        panelInferior.add(lblAyudaCorte, BorderLayout.WEST);

        JPanel panelBotones = new JPanel();
        panelBotones.setOpaque(false);

        JButton btnCrear = new JButton("Crear contrato");
        btnCrear.setPreferredSize(new Dimension(175, 40));
        configurarBotonPrincipal(btnCrear);

        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setPreferredSize(new Dimension(155, 40));
        configurarBotonSecundario(btnLimpiar);

        panelBotones.add(btnCrear);
        panelBotones.add(btnLimpiar);

        panelInferior.add(panelBotones, BorderLayout.EAST);

        panelRegistro.add(panelInferior, BorderLayout.SOUTH);

        panelCentro.add(panelRegistro, BorderLayout.NORTH);

        // ======================================================
        // TARJETA DE CONTRATOS REGISTRADOS
        // ======================================================

        JPanel panelListado = new JPanel(new BorderLayout(0, 8));
        panelListado.setBackground(BLANCO);
        panelListado.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDE, 1, true),
                        new EmptyBorder(12, 18, 15, 18)
                )
        );

        JLabel lblContratos = new JLabel("Contratos registrados");
        lblContratos.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblContratos.setForeground(AZUL_OSCURO);
        lblContratos.setPreferredSize(new Dimension(0, 28));

        panelListado.add(lblContratos, BorderLayout.NORTH);

        // ======================================================
        // TABLA
        // ======================================================

        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setBorder(new LineBorder(BORDE, 1));

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        tablaContratos = new JTable();
        configurarTabla(tablaContratos);

        scrollPane.setViewportView(tablaContratos);

        panelListado.add(scrollPane, BorderLayout.CENTER);

        panelCentro.add(panelListado, BorderLayout.CENTER);

        add(panelCentro, BorderLayout.CENTER);

        // ======================================================
        // CARGA INICIAL
        // ======================================================

        cargarCombos();
        cargarTabla();

        // ======================================================
        // EVENTO CREAR CONTRATO
        // ======================================================

        btnCrear.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                crearContrato();
            }
        });

        // ======================================================
        // EVENTO LIMPIAR CAMPOS
        // ======================================================

        btnLimpiar.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                limpiarCampos();
            }
        });
    }

    // ==========================================================
    // CREAR ETIQUETAS EN GRID
    // ==========================================================

    private void agregarEtiquetaGrid(
            JPanel panel,
            String texto,
            int columna,
            GridBagConstraints base
    ) {

        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 13));
        etiqueta.setForeground(TEXTO);
        etiqueta.setHorizontalAlignment(SwingConstants.LEFT);

        GridBagConstraints gbc = (GridBagConstraints) base.clone();

        gbc.gridx = columna;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;

        gbc.insets = new Insets(
                9,
                columna == 0 ? 0 : 8,
                9,
                columna == 2 ? 8 : 20
        );

        panel.add(etiqueta, gbc);
    }

    // ==========================================================
    // CREAR COMBOBOX EN GRID
    // ==========================================================

    private <T> JComboBox<T> crearComboGrid(
            JPanel panel,
            int columna,
            GridBagConstraints base
    ) {

        JComboBox<T> combo = new JComboBox<T>();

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
    // CREAR CAMPO EN GRID
    // ==========================================================

    private JTextField crearCampoGrid(
            JPanel panel,
            int columna,
            GridBagConstraints base
    ) {

        JTextField campo = new JTextField();

        campo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        campo.setForeground(TEXTO);
        campo.setBackground(new Color(250, 252, 255));
        campo.setBorder(new LineBorder(BORDE, 1, true));
        campo.setMargin(new Insets(4, 10, 4, 10));
        campo.setPreferredSize(new Dimension(0, 36));

        GridBagConstraints gbc = (GridBagConstraints) base.clone();

        gbc.gridx = columna;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        panel.add(campo, gbc);

        return campo;
    }

    // ==========================================================
    // RENDERER DEL COMBO DE CLIENTES
    // ==========================================================

    private void configurarRendererCliente() {

        comboCliente.setRenderer(new DefaultListCellRenderer() {

            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus
            ) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                );

                if (value instanceof Cliente) {
                    Cliente cliente = (Cliente) value;

                    setText(
                            cliente.getNombre() + " "
                                    + cliente.getApellido()
                    );
                }

                return this;
            }
        });
    }

    // ==========================================================
    // RENDERER DEL COMBO DE PLANES
    // ==========================================================

    private void configurarRendererPlan() {

        comboPlan.setRenderer(new DefaultListCellRenderer() {

            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus
            ) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                );

                if (value instanceof Plan) {
                    Plan plan = (Plan) value;
                    setText(plan.getNombre());
                }

                return this;
            }
        });
    }

    // ==========================================================
    // RENDERER DEL COMBO DE COMERCIALES
    // ==========================================================

    private void configurarRendererComercial() {

        comboComercial.setRenderer(new DefaultListCellRenderer() {

            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus
            ) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                );

                if (value instanceof Comercial) {
                    Comercial comercial = (Comercial) value;

                    setText(
                            comercial.getNombre() + " "
                                    + comercial.getApellido()
                    );
                }

                return this;
            }
        });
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

        tabla.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tabla.setFillsViewportHeight(true);

        // Sin ordenamiento automático de columnas.
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader encabezado = tabla.getTableHeader();

        encabezado.setBackground(AZUL_OSCURO);
        encabezado.setForeground(BLANCO);
        encabezado.setFont(new Font("SansSerif", Font.BOLD, 12));
        encabezado.setPreferredSize(new Dimension(0, 38));
        encabezado.setReorderingAllowed(false);
        encabezado.setResizingAllowed(false);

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
                    int column
            ) {

                super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column
                );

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

        // Anchos preferidos para distribuir las columnas.

        if (tabla.getColumnModel().getColumnCount() == 7) {

            int[] anchos = {
                    90, 190, 165, 190, 100, 140, 100
            };

            for (int i = 0; i < anchos.length; i++) {

                TableColumn columna =
                        tabla.getColumnModel().getColumn(i);

                columna.setPreferredWidth(anchos[i]);
                columna.setResizable(false);
            }
        }
    }

    // ==========================================================
    // FILTRO DEL DÍA DE CORTE
    // ==========================================================

    private void aplicarFiltroDiaCorte() {

        AbstractDocument documento =
                (AbstractDocument) txtDiaCorte.getDocument();

        documento.setDocumentFilter(new DocumentFilter() {

            @Override
            public void insertString(
                    FilterBypass fb,
                    int offset,
                    String texto,
                    AttributeSet attr
            ) throws BadLocationException {

                if (texto == null) {
                    return;
                }

                String actual = fb.getDocument().getText(
                        0, fb.getDocument().getLength()
                );

                String nuevo = new StringBuilder(actual)
                        .insert(offset, texto)
                        .toString();

                if (nuevo.matches("[0-9]{0,2}")) {
                    super.insertString(fb, offset, texto, attr);
                }
            }

            @Override
            public void replace(
                    FilterBypass fb,
                    int offset,
                    int length,
                    String texto,
                    AttributeSet attr
            ) throws BadLocationException {

                if (texto == null) {
                    texto = "";
                }

                String actual = fb.getDocument().getText(
                        0, fb.getDocument().getLength()
                );

                StringBuilder nuevo = new StringBuilder(actual);

                nuevo.replace(offset, offset + length, texto);

                if (nuevo.toString().matches("[0-9]{0,2}")) {
                    super.replace(fb, offset, length, texto, attr);
                }
            }
        });
    }

    // ==========================================================
    // CARGAR COMBOS
    // ==========================================================

    private void cargarCombos() {

        comboCliente.removeAllItems();
        comboPlan.removeAllItems();
        comboComercial.removeAllItems();

        // CLIENTES ACTIVOS

        ArrayList<Cliente> clientes = altice.obtenerClientes();

        for (Cliente cliente : clientes) {
            if (cliente.isActivo()) {
                comboCliente.addItem(cliente);
            }
        }

        // PLANES ACTIVOS CON SERVICIOS

        ArrayList<Plan> planes = altice.getLosPlanes();

        for (Plan plan : planes) {
            if (plan.isActivo()
                    && !plan.getLosServicios().isEmpty()) {
                comboPlan.addItem(plan);
            }
        }

        // COMERCIALES ACTIVOS

        ArrayList<Comercial> comerciales =
                altice.obtenerEmpleadosPorTipo(Comercial.class);

        for (Comercial comercial : comerciales) {
            if (comercial.isActivo()) {
                comboComercial.addItem(comercial);
            }
        }
    }

    // ==========================================================
    // CREAR CONTRATO
    // ==========================================================

    private void crearContrato() {

        if (comboCliente.getSelectedItem() == null
                || comboPlan.getSelectedItem() == null
                || comboComercial.getSelectedItem() == null
                || txtDiaCorte.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Debe completar todos los campos.",
                    "Datos incompletos",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int diaCorte;

        try {
            diaCorte = Integer.parseInt(
                    txtDiaCorte.getText().trim()
            );
        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "El día de corte debe ser un número.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        if (diaCorte < 1 || diaCorte > 28) {

            JOptionPane.showMessageDialog(
                    this,
                    "El día de corte debe estar entre 1 y 28.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // OBTENER LOS OBJETOS SELECCIONADOS

        Cliente clienteSeleccionado =
                (Cliente) comboCliente.getSelectedItem();

        Plan planSeleccionado =
                (Plan) comboPlan.getSelectedItem();

        Comercial comercialSeleccionado =
                (Comercial) comboComercial.getSelectedItem();

        // UTILIZAR IDENTIFICADORES INTERNOS

        String cedulaCliente =
                clienteSeleccionado.getCedula();

        String codigoPlan =
                planSeleccionado.getCodigo();

        String codigoComercial =
                comercialSeleccionado.getCodigo();

        Contrato contrato = altice.registrarContrato(
                cedulaCliente,
                codigoPlan,
                codigoComercial,
                diaCorte
        );

        if (contrato != null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Contrato registrado correctamente.\n"
                            + "ID: " + contrato.getIdContrato(),
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE
            );

            limpiarCampos();
            cargarTabla();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo registrar el contrato.\n"
                            + "Verifique que los datos sean válidos "
                            + "y que el cliente no tenga ya un contrato con ese plan.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ==========================================================
    // CARGAR TABLA
    // ==========================================================

    private void cargarTabla() {

        DefaultTableModel modelo = new DefaultTableModel() {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        modelo.addColumn("ID");
        modelo.addColumn("Cliente");
        modelo.addColumn("Plan");
        modelo.addColumn("Comercial");
        modelo.addColumn("Estado");
        modelo.addColumn("Cargo mensual");
        modelo.addColumn("Día corte");

        ArrayList<Contrato> contratos =
                altice.obtenerContratos();

        for (Contrato contrato : contratos) {

            modelo.addRow(new Object[] {
                    contrato.getIdContrato(),

                    contrato.getCliente().getNombre() + " "
                            + contrato.getCliente().getApellido(),

                    contrato.getPlan().getNombre(),

                    contrato.getComercialAsignado().getNombre() + " "
                            + contrato.getComercialAsignado().getApellido(),

                    contrato.getEstadoContrato(),

                    contrato.getCargoFijoMensual(),

                    contrato.getDiaCorte()
            });
        }

        tablaContratos.setModel(modelo);
        configurarTabla(tablaContratos);
    }

    // ==========================================================
    // LIMPIAR CAMPOS
    // ==========================================================

    private void limpiarCampos() {

        if (comboCliente.getItemCount() > 0) {
            comboCliente.setSelectedIndex(0);
        }

        if (comboPlan.getItemCount() > 0) {
            comboPlan.setSelectedIndex(0);
        }

        if (comboComercial.getItemCount() > 0) {
            comboComercial.setSelectedIndex(0);
        }

        txtDiaCorte.setText("");
        txtDiaCorte.requestFocus();
    }
}
