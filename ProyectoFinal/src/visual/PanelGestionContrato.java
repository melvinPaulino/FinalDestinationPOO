
package visual;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import logico.Altice;
import logico.Comercial;
import logico.Contrato;
import logico.Empleado;
import logico.Plan;

public class PanelGestionContrato extends JPanel {

    private static final long serialVersionUID = 1L;

    // =====================================================
    // PALETA DE COLORES
    // =====================================================

    private final Color FONDO = new Color(245, 247, 250);
    private final Color AZUL_OSCURO = new Color(18, 43, 70);
    private final Color AZUL = new Color(31, 78, 121);
    private final Color AZUL_CLARO = new Color(230, 239, 248);
    private final Color VERDE = new Color(40, 167, 69);
    private final Color VERDE_CLARO = new Color(232, 245, 233);
    private final Color ROJO = new Color(220, 53, 69);
    private final Color ROJO_CLARO = new Color(255, 235, 238);
    private final Color NARANJA = new Color(230, 126, 34);
    private final Color NARANJA_CLARO = new Color(255, 243, 224);
    private final Color GRIS = new Color(108, 117, 125);
    private final Color BLANCO = Color.WHITE;
    private final Color TEXTO = new Color(80, 85, 90);
    private final Color BORDE = new Color(220, 224, 230);

    private Altice altice;

    private JPanel panelTarjetas;
    private JLabel lblResultados;
    private JTextField txtBuscar;

    private SimpleDateFormat formatoFecha =
            new SimpleDateFormat("dd/MM/yyyy");

    public PanelGestionContrato() {

        altice = Altice.getInstancia();

        setPreferredSize(new Dimension(1476, 710));
        setMinimumSize(new Dimension(1050, 650));
        setLayout(new BorderLayout(0, 14));
        setBackground(FONDO);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        construirInterfaz();

        cargarContratos();
    }

    // =====================================================
    // CONSTRUIR INTERFAZ PRINCIPAL
    // =====================================================

    private void construirInterfaz() {

        // ENCABEZADO

        JPanel panelTitulo = new JPanel(null);

        panelTitulo.setPreferredSize(new Dimension(0, 75));
        panelTitulo.setBackground(AZUL_OSCURO);

        JLabel lblTitulo = new JLabel("GESTIÓN DE CONTRATOS");

        lblTitulo.setFont(
                new Font("SansSerif", Font.BOLD, 25)
        );

        lblTitulo.setForeground(BLANCO);
        lblTitulo.setBounds(30, 12, 500, 32);

        JLabel lblSubtitulo = new JLabel(
                "Consulta, modifica y administra los contratos registrados"
        );

        lblSubtitulo.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        lblSubtitulo.setForeground(
                new Color(210, 225, 245)
        );

        lblSubtitulo.setBounds(32, 45, 800, 20);

        panelTitulo.add(lblTitulo);
        panelTitulo.add(lblSubtitulo);

        add(panelTitulo, BorderLayout.NORTH);

        // CONTENIDO CENTRAL

        JPanel panelContenido = new JPanel(
                new BorderLayout(0, 14)
        );

        panelContenido.setOpaque(false);

        add(panelContenido, BorderLayout.CENTER);

        // =================================================
        // PANEL DE BÚSQUEDA
        // =================================================

        JPanel panelBusqueda = new JPanel(
                new BorderLayout(0, 8)
        );

        panelBusqueda.setBackground(BLANCO);

        panelBusqueda.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDE, 1, true),
                        new EmptyBorder(10, 16, 12, 16)
                )
        );

        panelBusqueda.setPreferredSize(
                new Dimension(0, 88)
        );

        JLabel lblBuscar = new JLabel("Buscar contrato");

        lblBuscar.setFont(
                new Font("SansSerif", Font.BOLD, 14)
        );

        lblBuscar.setForeground(AZUL_OSCURO);

        panelBusqueda.add(
                lblBuscar,
                BorderLayout.NORTH
        );

        // CONTROLES DE BÚSQUEDA

        JPanel panelControlesBusqueda = new JPanel(
                new BorderLayout(12, 0)
        );

        panelControlesBusqueda.setOpaque(false);

        panelBusqueda.add(
                panelControlesBusqueda,
                BorderLayout.CENTER
        );

        txtBuscar = new JTextField();

        configurarCampo(txtBuscar);

        txtBuscar.setPreferredSize(
                new Dimension(0, 34)
        );

        txtBuscar.setToolTipText(
                "Buscar por ID, cliente, plan, comercial o estado"
        );

        panelControlesBusqueda.add(
                txtBuscar,
                BorderLayout.CENTER
        );

        // ACCIONES DE BÚSQUEDA

        JPanel panelAccionesBusqueda = new JPanel(
                new GridBagLayout()
        );

        panelAccionesBusqueda.setOpaque(false);

        JButton btnLimpiar = new JButton("Limpiar búsqueda");

        configurarBotonSecundario(btnLimpiar);

        btnLimpiar.setPreferredSize(
                new Dimension(165, 32)
        );

        GridBagConstraints gbcBoton = new GridBagConstraints();

        gbcBoton.gridx = 0;
        gbcBoton.gridy = 0;
        gbcBoton.insets = new Insets(0, 0, 0, 10);

        panelAccionesBusqueda.add(
                btnLimpiar,
                gbcBoton
        );

        lblResultados = new JLabel("0 contratos");

        lblResultados.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        lblResultados.setForeground(GRIS);

        lblResultados.setHorizontalAlignment(
                SwingConstants.RIGHT
        );

        GridBagConstraints gbcResultados =
                new GridBagConstraints();

        gbcResultados.gridx = 1;
        gbcResultados.gridy = 0;

        panelAccionesBusqueda.add(
                lblResultados,
                gbcResultados
        );

        panelControlesBusqueda.add(
                panelAccionesBusqueda,
                BorderLayout.EAST
        );

        btnLimpiar.addActionListener(e -> {
            txtBuscar.setText("");
            txtBuscar.requestFocus();
        });

        panelContenido.add(
                panelBusqueda,
                BorderLayout.NORTH
        );

        // =================================================
        // PANEL DEL LISTADO
        // =================================================

        JPanel panelListado = new JPanel(
                new BorderLayout(0, 8)
        );

        panelListado.setBackground(BLANCO);

        panelListado.setBorder(
                new LineBorder(BORDE, 1, true)
        );

        JLabel lblListado = new JLabel(
                "Contratos registrados"
        );

        lblListado.setPreferredSize(
                new Dimension(0, 42)
        );

        lblListado.setFont(
                new Font("SansSerif", Font.BOLD, 17)
        );

        lblListado.setForeground(AZUL_OSCURO);

        lblListado.setBorder(
                new EmptyBorder(5, 10, 5, 5)
        );

        panelListado.add(
                lblListado,
                BorderLayout.NORTH
        );

        // CONTENEDOR DE TARJETAS

        panelTarjetas = new JPanel();

        panelTarjetas.setLayout(
                new BoxLayout(panelTarjetas, BoxLayout.Y_AXIS)
        );

        panelTarjetas.setBackground(FONDO);

        panelTarjetas.setBorder(
                new EmptyBorder(10, 12, 10, 12)
        );

        // ÚNICO SCROLL DEL LISTADO

        JScrollPane scrollTarjetas = new JScrollPane(
                panelTarjetas
        );

        scrollTarjetas.setBorder(null);

        scrollTarjetas.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollTarjetas.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS
        );

        scrollTarjetas.getVerticalScrollBar().setUnitIncrement(16);

        scrollTarjetas.getViewport().setBackground(FONDO);

        panelListado.add(
                scrollTarjetas,
                BorderLayout.CENTER
        );

        panelContenido.add(
                panelListado,
                BorderLayout.CENTER
        );

        // =================================================
        // BÚSQUEDA DINÁMICA
        // =================================================

        txtBuscar.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                cargarContratos();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                cargarContratos();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                cargarContratos();
            }
        });
    }

    // =====================================================
    // CARGAR CONTRATOS
    // =====================================================

    private void cargarContratos() {

        panelTarjetas.removeAll();

        String busqueda = txtBuscar.getText()
                .trim()
                .toLowerCase();

        ArrayList<Contrato> contratos =
                altice.obtenerContratos();

        int encontrados = 0;

        for (Contrato contrato : contratos) {

            if (coincideBusqueda(contrato, busqueda)) {

                JPanel tarjeta = crearTarjetaContrato(contrato);

                tarjeta.setAlignmentX(LEFT_ALIGNMENT);

                panelTarjetas.add(tarjeta);

                panelTarjetas.add(
                        Box.createVerticalStrut(10)
                );

                encontrados++;
            }
        }

        lblResultados.setText(
                encontrados
                        + (encontrados == 1
                                ? " contrato"
                                : " contratos")
        );

        if (encontrados == 0) {

            JLabel lblVacio = new JLabel(
                    busqueda.isEmpty()
                            ? "No hay contratos registrados."
                            : "No se encontraron contratos con esa búsqueda."
            );

            lblVacio.setFont(
                    new Font("SansSerif", Font.PLAIN, 15)
            );

            lblVacio.setForeground(GRIS);
            lblVacio.setAlignmentX(CENTER_ALIGNMENT);

            lblVacio.setBorder(
                    new EmptyBorder(35, 10, 35, 10)
            );

            panelTarjetas.add(lblVacio);
        }

        panelTarjetas.revalidate();
        panelTarjetas.repaint();
    }

    // =====================================================
    // FILTRAR CONTRATOS
    // =====================================================

    private boolean coincideBusqueda(
            Contrato contrato,
            String busqueda) {

        if (busqueda.isEmpty()) {
            return true;
        }

        String id = contrato.getIdContrato() != null
                ? contrato.getIdContrato().toLowerCase()
                : "";

        String cliente = obtenerNombreCliente(contrato)
                .toLowerCase();

        String plan = contrato.getPlan() != null
                ? String.valueOf(contrato.getPlan().getNombre())
                        .toLowerCase()
                : "";

        String comercial = obtenerNombreComercial(contrato)
                .toLowerCase();

        String estado = contrato.getEstadoContrato() != null
                ? contrato.getEstadoContrato().toLowerCase()
                : "";

        return id.contains(busqueda)
                || cliente.contains(busqueda)
                || plan.contains(busqueda)
                || comercial.contains(busqueda)
                || estado.contains(busqueda);
    }

    // =====================================================
    // CREAR TARJETA DE CONTRATO
    // =====================================================

    private JPanel crearTarjetaContrato(Contrato contrato) {

        JPanel tarjeta = new JPanel(
                new BorderLayout(15, 5)
        );

        tarjeta.setBackground(BLANCO);

        tarjeta.setPreferredSize(
                new Dimension(950, 205)
        );

        tarjeta.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 205)
        );

        tarjeta.setMinimumSize(
                new Dimension(700, 205)
        );

        tarjeta.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDE, 1, true),
                        new EmptyBorder(12, 15, 12, 15)
                )
        );

        // INFORMACIÓN DEL CONTRATO

        JPanel panelInformacion = new JPanel(
                new BorderLayout(5, 8)
        );

        panelInformacion.setBackground(BLANCO);

        // ENCABEZADO DE LA TARJETA

        JPanel panelSuperior = new JPanel(
                new BorderLayout()
        );

        panelSuperior.setBackground(BLANCO);

        JLabel lblId = new JLabel(
                contrato.getIdContrato()
        );

        lblId.setFont(
                new Font("SansSerif", Font.BOLD, 17)
        );

        lblId.setForeground(AZUL_OSCURO);

        panelSuperior.add(
                lblId,
                BorderLayout.WEST
        );

        // ESTADO DEL CONTRATO

        JLabel lblEstado = new JLabel(
                contrato.getEstadoContrato() != null
                        ? " " + contrato.getEstadoContrato().toUpperCase() + " "
                        : " SIN ESTADO "
        );

        lblEstado.setFont(
                new Font("SansSerif", Font.BOLD, 11)
        );

        lblEstado.setOpaque(true);

        lblEstado.setBorder(
                new EmptyBorder(5, 9, 5, 9)
        );

        lblEstado.setForeground(BLANCO);
        lblEstado.setBackground(obtenerColorEstado(contrato));

        panelSuperior.add(
                lblEstado,
                BorderLayout.EAST
        );

        panelInformacion.add(
                panelSuperior,
                BorderLayout.NORTH
        );

        // DATOS DEL CONTRATO

        JPanel panelDatos = new JPanel(
                new GridLayout(3, 2, 15, 8)
        );

        panelDatos.setBackground(BLANCO);

        String plan = contrato.getPlan() != null
                ? contrato.getPlan().getCodigo()
                        + " - "
                        + contrato.getPlan().getNombre()
                : "Sin plan";

        agregarDato(
                panelDatos,
                "Cliente: ",
                obtenerNombreCliente(contrato)
        );

        agregarDato(
                panelDatos,
                "Plan: ",
                plan
        );

        agregarDato(
                panelDatos,
                "Comercial: ",
                obtenerNombreComercial(contrato)
        );

        agregarDato(
                panelDatos,
                "Fecha inicial: ",
                contrato.getFechaInicial() != null
                        ? formatoFecha.format(contrato.getFechaInicial())
                        : "Sin fecha"
        );

        agregarDato(
                panelDatos,
                "Día de corte: ",
                String.valueOf(contrato.getDiaCorte())
        );

        agregarDato(
                panelDatos,
                "Cargo mensual: ",
                String.format(
                        "RD$ %.2f",
                        contrato.getCargoFijoMensual()
                )
        );

        panelInformacion.add(
                panelDatos,
                BorderLayout.CENTER
        );

        tarjeta.add(
                panelInformacion,
                BorderLayout.CENTER
        );

        // =================================================
        // BOTONES DE ACCIÓN
        // =================================================

        JPanel panelBotones = new JPanel();

        panelBotones.setLayout(
                new BoxLayout(panelBotones, BoxLayout.Y_AXIS)
        );

        panelBotones.setBackground(BLANCO);

        // MODIFICAR

        JButton btnModificar = new JButton("Modificar");

        configurarBotonPrincipal(btnModificar);
        configurarDimensionBoton(btnModificar);

        btnModificar.addActionListener(
                e -> modificarContrato(contrato)
        );

        panelBotones.add(btnModificar);

        panelBotones.add(
                Box.createVerticalStrut(5)
        );

        // SUSPENDER / REACTIVAR

        JButton btnEstado;

        if (contrato.estaActivo()) {

            btnEstado = new JButton("Suspender");

            configurarBotonNaranja(btnEstado);

            btnEstado.addActionListener(
                    e -> suspenderContrato(contrato)
            );

        } else if (contrato.estaSuspendido()) {

            btnEstado = new JButton("Reactivar");

            configurarBotonVerde(btnEstado);

            btnEstado.addActionListener(
                    e -> reactivarContrato(contrato)
            );

        } else {

            btnEstado = new JButton("Cancelado");

            configurarBotonSecundario(btnEstado);

            btnEstado.setEnabled(false);
        }

        configurarDimensionBoton(btnEstado);

        panelBotones.add(btnEstado);

        panelBotones.add(
                Box.createVerticalStrut(5)
        );

        // CANCELAR

        JButton btnCancelar = new JButton("Cancelar");

        configurarBotonPeligro(btnCancelar);
        configurarDimensionBoton(btnCancelar);

        if (contrato.estaCancelado()) {
            btnCancelar.setEnabled(false);
        }

        btnCancelar.addActionListener(
                e -> cancelarContrato(contrato)
        );

        panelBotones.add(btnCancelar);

        panelBotones.add(
                Box.createVerticalStrut(5)
        );

        // ELIMINAR

        JButton btnEliminar = new JButton("Eliminar");

        configurarBotonPeligro(btnEliminar);
        configurarDimensionBoton(btnEliminar);

        btnEliminar.addActionListener(
                e -> eliminarContrato(contrato)
        );

        panelBotones.add(btnEliminar);

        panelBotones.add(
                Box.createVerticalStrut(5)
        );

        // VER SERVICIOS

        JButton btnServicios = new JButton(
                "Ver servicios"
        );

        configurarBotonSecundario(btnServicios);
        configurarDimensionBoton(btnServicios);

        btnServicios.addActionListener(
                e -> mostrarServiciosContrato(contrato)
        );

        panelBotones.add(btnServicios);

        tarjeta.add(
                panelBotones,
                BorderLayout.EAST
        );

        return tarjeta;
    }

    // =====================================================
    // AGREGAR DATOS A LA TARJETA
    // =====================================================

    private void agregarDato(
            JPanel panel,
            String etiqueta,
            String valor) {

        JLabel lblDato = new JLabel(
                "<html><b>"
                        + etiqueta
                        + "</b>"
                        + (valor != null ? valor : "Sin información")
                        + "</html>"
        );

        lblDato.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        lblDato.setForeground(TEXTO);

        panel.add(lblDato);
    }

    // =====================================================
    // MODIFICAR CONTRATO
    // =====================================================

    private void modificarContrato(Contrato contrato) {

        ArrayList<Plan> planes = altice.getLosPlanes();

        ArrayList<Comercial> empleados =
                altice.obtenerEmpleadosPorTipo(Comercial.class);

        JComboBox<String> cmbPlan = new JComboBox<>();
        JComboBox<String> cmbComercial = new JComboBox<>();

        int indicePlan = -1;
        int indiceComercial = -1;

        for (Plan plan : planes) {

            if (plan.isActivo()
                    || plan == contrato.getPlan()) {

                cmbPlan.addItem(
                        plan.getCodigo()
                                + " - "
                                + plan.getNombre()
                );

                if (plan == contrato.getPlan()) {
                    indicePlan = cmbPlan.getItemCount() - 1;
                }
            }
        }

        for (Empleado empleado : empleados) {

            Comercial comercial = (Comercial) empleado;

            if (comercial.isActivo()
                    || comercial == contrato.getComercialAsignado()) {

                cmbComercial.addItem(
                        comercial.getCodigo()
                                + " - "
                                + comercial.getNombre()
                                + " "
                                + comercial.getApellido()
                );

                if (comercial == contrato.getComercialAsignado()) {

                    indiceComercial =
                            cmbComercial.getItemCount() - 1;
                }
            }
        }

        if (indicePlan >= 0) {
            cmbPlan.setSelectedIndex(indicePlan);
        }

        if (indiceComercial >= 0) {
            cmbComercial.setSelectedIndex(indiceComercial);
        }

        JTextField txtDiaCorte = new JTextField(
                String.valueOf(contrato.getDiaCorte())
        );

        configurarCampo(txtDiaCorte);

        JPanel panel = new JPanel(
                new GridLayout(0, 1, 5, 5)
        );

        panel.add(new JLabel("Plan:"));
        panel.add(cmbPlan);

        panel.add(new JLabel("Comercial:"));
        panel.add(cmbComercial);

        panel.add(new JLabel("Día de corte (1-28):"));
        panel.add(txtDiaCorte);

        int opcion = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Modificar contrato "
                        + contrato.getIdContrato(),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        if (cmbPlan.getSelectedIndex() < 0
                || cmbComercial.getSelectedIndex() < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Debe seleccionar un plan y un comercial.",
                    "Datos inválidos",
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
                    "El día de corte debe ser un número entero.",
                    "Datos inválidos",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (diaCorte < 1 || diaCorte > 28) {

            JOptionPane.showMessageDialog(
                    this,
                    "El día de corte debe estar entre 1 y 28.",
                    "Datos inválidos",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String codigoPlan = obtenerCodigoCombo(
                cmbPlan.getSelectedItem()
        );

        String codigoComercial = obtenerCodigoCombo(
                cmbComercial.getSelectedItem()
        );

        boolean modificado = altice.modificarContrato(
                contrato.getIdContrato(),
                codigoPlan,
                codigoComercial,
                diaCorte
        );

        if (modificado) {

            JOptionPane.showMessageDialog(
                    this,
                    "Contrato modificado correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarContratos();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo modificar el contrato.\n\n"
                            + "Verifique que el plan y el comercial sean válidos "
                            + "y que no exista otro contrato vigente con ese plan.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =====================================================
    // SUSPENDER CONTRATO
    // =====================================================

    private void suspenderContrato(Contrato contrato) {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de que desea suspender el contrato "
                        + "\"" + contrato.getIdContrato() + "\"?\n\n"
                        + "El contrato quedará en estado SUSPENDIDO.",
                "Suspender contrato",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        if (altice.suspenderContrato(
                contrato.getIdContrato())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Contrato suspendido correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarContratos();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo suspender el contrato.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =====================================================
    // REACTIVAR CONTRATO
    // =====================================================

    private void reactivarContrato(Contrato contrato) {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea reactivar el contrato "
                        + "\"" + contrato.getIdContrato() + "\"?",
                "Reactivar contrato",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        if (altice.reactivarContrato(
                contrato.getIdContrato())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Contrato reactivado correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarContratos();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo reactivar el contrato.\n\n"
                            + "Verifique que el cliente esté activo "
                            + "y que no tenga facturas vencidas.",
                    "No se puede reactivar",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // =====================================================
    // CANCELAR CONTRATO
    // =====================================================

    private void cancelarContrato(Contrato contrato) {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de que desea cancelar el contrato "
                        + "\"" + contrato.getIdContrato() + "\"?\n\n"
                        + "El contrato no será eliminado y permanecerá "
                        + "en el historial.",
                "Cancelar contrato",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        if (altice.cancelarContrato(
                contrato.getIdContrato())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Contrato cancelado correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarContratos();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo cancelar el contrato.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =====================================================
    // ELIMINAR CONTRATO
    // =====================================================

    private void eliminarContrato(Contrato contrato) {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de que desea eliminar el contrato "
                        + "\"" + contrato.getIdContrato() + "\"?\n\n"
                        + "El contrato solo puede eliminarse si "
                        + "no tiene facturas asociadas.",
                "Eliminar contrato",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        if (altice.eliminarContrato(
                contrato.getIdContrato())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Contrato eliminado correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarContratos();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se puede eliminar este contrato porque "
                            + "tiene una o más facturas asociadas.\n\n"
                            + "El contrato debe conservarse como parte "
                            + "del historial.",
                    "Contrato en uso",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // =====================================================
    // MOSTRAR SERVICIOS DEL CONTRATO
    // =====================================================

    private void mostrarServiciosContrato(Contrato contrato) {

        ArrayList<logico.Servicio> servicios =
                altice.obtenerServiciosContrato(
                        contrato.getIdContrato()
                );

        if (servicios.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Este contrato no tiene servicios asociados.",
                    "Servicios",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        StringBuilder texto = new StringBuilder();

        texto.append("Servicios del contrato ")
                .append(contrato.getIdContrato())
                .append(":\n\n");

        for (logico.Servicio servicio : servicios) {

            texto.append("• ")
                    .append(servicio.getCodigo())
                    .append(" - ")
                    .append(servicio.getNombre())
                    .append("\n");

            texto.append("  Precio: RD$ ")
                    .append(String.format(
                            "%.2f",
                            servicio.getPrecio()
                    ))
                    .append("\n\n");
        }

        JOptionPane.showMessageDialog(
                this,
                texto.toString(),
                "Servicios del contrato",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // =====================================================
    // HELPERS
    // =====================================================

    private String obtenerNombreCliente(Contrato contrato) {

        if (contrato.getCliente() == null) {
            return "Sin cliente";
        }

        return contrato.getCliente().getCodigo()
                + " - "
                + contrato.getCliente().getNombre()
                + " "
                + contrato.getCliente().getApellido();
    }

    private String obtenerNombreComercial(Contrato contrato) {

        if (contrato.getComercialAsignado() == null) {
            return "Sin comercial";
        }

        Comercial comercial = contrato.getComercialAsignado();

        return comercial.getCodigo()
                + " - "
                + comercial.getNombre()
                + " "
                + comercial.getApellido();
    }

    private Color obtenerColorEstado(Contrato contrato) {

        if (contrato.estaActivo()) {
            return VERDE;
        }

        if (contrato.estaSuspendido()) {
            return NARANJA;
        }

        if (contrato.estaCancelado()) {
            return ROJO;
        }

        return GRIS;
    }

    private String obtenerCodigoCombo(Object valor) {

        if (valor == null) {
            return "";
        }

        String texto = valor.toString();

        int posicion = texto.indexOf(" - ");

        if (posicion >= 0) {
            return texto.substring(0, posicion).trim();
        }

        return texto.trim();
    }

    // =====================================================
    // CONFIGURAR DIMENSIONES DE BOTONES DE TARJETA
    // =====================================================

    private void configurarDimensionBoton(JButton boton) {

        boton.setPreferredSize(
                new Dimension(160, 30)
        );

        boton.setMinimumSize(
                new Dimension(160, 30)
        );

        boton.setMaximumSize(
                new Dimension(160, 30)
        );

        boton.setAlignmentX(CENTER_ALIGNMENT);
    }

    // =====================================================
    // ESTILO DE CAMPOS
    // =====================================================

    private void configurarCampo(JTextField campo) {

        campo.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        campo.setForeground(TEXTO);
        campo.setBackground(BLANCO);

        campo.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDE, 1, true),
                        new EmptyBorder(5, 8, 5, 8)
                )
        );
    }

    // =====================================================
    // ESTILO DE BOTONES
    // =====================================================

    private void configurarBotonPrincipal(JButton boton) {

        boton.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        boton.setForeground(BLANCO);
        boton.setBackground(AZUL);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
    }

    private void configurarBotonSecundario(JButton boton) {

        boton.setFont(
                new Font("SansSerif", Font.BOLD, 11)
        );

        boton.setForeground(AZUL_OSCURO);
        boton.setBackground(AZUL_CLARO);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
    }

    private void configurarBotonPeligro(JButton boton) {

        boton.setFont(
                new Font("SansSerif", Font.BOLD, 11)
        );

        boton.setForeground(ROJO);
        boton.setBackground(ROJO_CLARO);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
    }

    private void configurarBotonVerde(JButton boton) {

        boton.setFont(
                new Font("SansSerif", Font.BOLD, 11)
        );

        boton.setForeground(VERDE);
        boton.setBackground(VERDE_CLARO);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
    }

    private void configurarBotonNaranja(JButton boton) {

        boton.setFont(
                new Font("SansSerif", Font.BOLD, 11)
        );

        boton.setForeground(NARANJA);
        boton.setBackground(NARANJA_CLARO);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
    }
}
