package visual;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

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
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import logico.Altice;
import logico.Comercial;
import logico.Contrato;
import logico.Empleado;
import logico.Plan;

public class PanelGestionContrato extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color FONDO = new Color(245, 247, 250);
    private static final Color AZUL_OSCURO = new Color(18, 43, 70);
    private static final Color AZUL = new Color(31, 78, 121);
    private static final Color AZUL_CLARO = new Color(230, 239, 248);
    private static final Color VERDE = new Color(40, 167, 69);
    private static final Color ROJO = new Color(220, 53, 69);
    private static final Color NARANJA = new Color(230, 126, 34);
    private static final Color GRIS = new Color(108, 117, 125);

    private Altice altice;

    private JPanel panelTarjetas;
    private JLabel lblResultados;
    private JTextField txtBuscar;

    private SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy");

    public PanelGestionContrato() {

        altice = Altice.getInstancia();

        setPreferredSize(new Dimension(1050, 710));
        setMinimumSize(new Dimension(1050, 710));
        setLayout(null);
        setBackground(FONDO);

        // =========================
        // TÍTULO
        // =========================

        JPanel panelTitulo = new JPanel();
        panelTitulo.setLayout(null);
        panelTitulo.setBackground(AZUL_OSCURO);
        panelTitulo.setBounds(25, 18, 1000, 75);
        add(panelTitulo);

        JLabel lblTitulo = new JLabel("Gestión de contratos");
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblTitulo.setBounds(25, 10, 500, 32);
        panelTitulo.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel(
                "Consultar, modificar, suspender, reactivar, cancelar y eliminar contratos");
        lblSubtitulo.setForeground(new Color(210, 220, 230));
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSubtitulo.setBounds(27, 43, 850, 20);
        panelTitulo.add(lblSubtitulo);

        // =========================
        // BÚSQUEDA
        // =========================

        JPanel panelBusqueda = new JPanel();
        panelBusqueda.setLayout(null);
        panelBusqueda.setBackground(Color.WHITE);
        panelBusqueda.setBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 230)));
        panelBusqueda.setBounds(25, 110, 1000, 90);
        add(panelBusqueda);

        JLabel lblBuscar = new JLabel("Buscar contrato");
        lblBuscar.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblBuscar.setForeground(AZUL_OSCURO);
        lblBuscar.setBounds(20, 13, 200, 20);
        panelBusqueda.add(lblBuscar);

        txtBuscar = new JTextField();
        txtBuscar.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtBuscar.setBounds(20, 38, 700, 32);
        panelBusqueda.add(txtBuscar);

        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setBounds(735, 38, 105, 32);
        configurarBotonSecundario(btnLimpiar);
        panelBusqueda.add(btnLimpiar);

        lblResultados = new JLabel("0 contratos");
        lblResultados.setForeground(GRIS);
        lblResultados.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblResultados.setHorizontalAlignment(JLabel.RIGHT);
        lblResultados.setBounds(850, 38, 125, 32);
        panelBusqueda.add(lblResultados);

        // =========================
        // LISTADO
        // =========================

        JPanel panelListado = new JPanel();
        panelListado.setLayout(null);
        panelListado.setBackground(Color.WHITE);
        panelListado.setBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 230)));
        panelListado.setBounds(25, 215, 1000, 465);
        add(panelListado);

        JLabel lblListado = new JLabel("Contratos registrados");
        lblListado.setForeground(AZUL_OSCURO);
        lblListado.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblListado.setBounds(20, 15, 300, 25);
        panelListado.add(lblListado);

        JScrollPane scroll = new JScrollPane();
        scroll.setBorder(null);
        scroll.setBounds(15, 50, 970, 400);
        panelListado.add(scroll);

        panelTarjetas = new JPanel();
        panelTarjetas.setLayout(
                new BoxLayout(panelTarjetas, BoxLayout.Y_AXIS));
        panelTarjetas.setBackground(FONDO);
        panelTarjetas.setBorder(
                BorderFactory.createEmptyBorder(5, 5, 5, 5));

        scroll.setViewportView(panelTarjetas);

        // =========================
        // EVENTOS
        // =========================

        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {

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

        btnLimpiar.addActionListener(e -> {
            txtBuscar.setText("");
            cargarContratos();
        });

        cargarContratos();
    }

    // ==========================================================
    // CARGAR CONTRATOS
    // ==========================================================

    private void cargarContratos() {

        panelTarjetas.removeAll();

        String busqueda = txtBuscar.getText().trim().toLowerCase();

        ArrayList<Contrato> contratos = altice.obtenerContratos();

        int encontrados = 0;

        for (Contrato contrato : contratos) {

            String id = contrato.getIdContrato() != null
                    ? contrato.getIdContrato().toLowerCase()
                    : "";

            String cliente = contrato.getCliente() != null
                    ? obtenerNombreCliente(contrato).toLowerCase()
                    : "";

            String plan = contrato.getPlan() != null
                    ? contrato.getPlan().getNombre().toLowerCase()
                    : "";

            String comercial = contrato.getComercialAsignado() != null
                    ? obtenerNombreComercial(contrato).toLowerCase()
                    : "";

            String estado = contrato.getEstadoContrato() != null
                    ? contrato.getEstadoContrato().toLowerCase()
                    : "";

            if (!id.contains(busqueda)
                    && !cliente.contains(busqueda)
                    && !plan.contains(busqueda)
                    && !comercial.contains(busqueda)
                    && !estado.contains(busqueda)) {
                continue;
            }

            panelTarjetas.add(crearTarjetaContrato(contrato));
            panelTarjetas.add(Box.createVerticalStrut(10));

            encontrados++;
        }

        lblResultados.setText(
                encontrados + (encontrados == 1 ? " contrato" : " contratos"));

        panelTarjetas.revalidate();
        panelTarjetas.repaint();
    }

    // ==========================================================
    // TARJETA
    // ==========================================================

    private JPanel crearTarjetaContrato(Contrato contrato) {

        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(null);
        tarjeta.setBackground(Color.WHITE);

        tarjeta.setPreferredSize(new Dimension(930, 205));
        tarjeta.setMinimumSize(new Dimension(930, 205));
        tarjeta.setMaximumSize(new Dimension(930, 205));

        tarjeta.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(220, 224, 230)),
                        BorderFactory.createEmptyBorder(
                                5, 5, 5, 5)));

        // ID

        JLabel lblId = new JLabel(contrato.getIdContrato());
        lblId.setForeground(AZUL_OSCURO);
        lblId.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblId.setBounds(20, 15, 200, 25);
        tarjeta.add(lblId);

        // ESTADO

        JLabel lblEstado = new JLabel(
                contrato.getEstadoContrato() != null
                        ? contrato.getEstadoContrato().toUpperCase()
                        : "SIN ESTADO");

        lblEstado.setOpaque(true);
        lblEstado.setHorizontalAlignment(JLabel.CENTER);
        lblEstado.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblEstado.setForeground(Color.WHITE);
        lblEstado.setBackground(obtenerColorEstado(contrato));
        lblEstado.setBounds(230, 16, 105, 23);

        tarjeta.add(lblEstado);

        // DATOS

        String cliente = obtenerNombreCliente(contrato);
        String plan = contrato.getPlan() != null
                ? contrato.getPlan().getCodigo()
                        + " - "
                        + contrato.getPlan().getNombre()
                : "Sin plan";

        String comercial = obtenerNombreComercial(contrato);

        agregarDato(
                tarjeta,
                "Cliente:",
                cliente,
                20, 50, 430);

        agregarDato(
                tarjeta,
                "Plan:",
                plan,
                20, 78, 430);

        agregarDato(
                tarjeta,
                "Comercial:",
                comercial,
                20, 106, 430);

        agregarDato(
                tarjeta,
                "Fecha inicial:",
                formatoFecha.format(contrato.getFechaInicial()),
                20, 134, 210);

        agregarDato(
                tarjeta,
                "Día de corte:",
                String.valueOf(contrato.getDiaCorte()),
                235, 134, 210);

        agregarDato(
                tarjeta,
                "Cargo mensual:",
                String.format(
                        "RD$ %.2f",
                        contrato.getCargoFijoMensual()),
                20, 162, 210);

        // =========================
        // BOTONES
        // =========================

        JButton btnModificar = new JButton("Modificar");
        configurarBotonPrincipal(btnModificar);
        btnModificar.setBounds(650, 15, 115, 32);
        tarjeta.add(btnModificar);

        btnModificar.addActionListener(
                e -> modificarContrato(contrato));

        JButton btnEstado;

        if (contrato.estaActivo()) {

            btnEstado = new JButton("Suspender");
            configurarBotonNaranja(btnEstado);

            btnEstado.addActionListener(
                    e -> suspenderContrato(contrato));

        } else if (contrato.estaSuspendido()) {

            btnEstado = new JButton("Reactivar");
            configurarBotonVerde(btnEstado);

            btnEstado.addActionListener(
                    e -> reactivarContrato(contrato));

        } else {

            btnEstado = new JButton("Cancelado");
            configurarBotonSecundario(btnEstado);
            btnEstado.setEnabled(false);
        }

        btnEstado.setBounds(775, 15, 115, 32);
        tarjeta.add(btnEstado);

        // CANCELAR

        JButton btnCancelar = new JButton("Cancelar");
        configurarBotonPeligro(btnCancelar);
        btnCancelar.setBounds(650, 58, 240, 32);
        tarjeta.add(btnCancelar);

        if (contrato.estaCancelado()) {
            btnCancelar.setEnabled(false);
        }

        btnCancelar.addActionListener(
                e -> cancelarContrato(contrato));

        // ELIMINAR

        JButton btnEliminar = new JButton("Eliminar");
        configurarBotonPeligro(btnEliminar);
        btnEliminar.setBounds(650, 101, 240, 32);
        tarjeta.add(btnEliminar);

        btnEliminar.addActionListener(
                e -> eliminarContrato(contrato));

        // SERVICIOS

        JButton btnServicios = new JButton("Ver servicios del contrato");
        configurarBotonSecundario(btnServicios);
        btnServicios.setBounds(650, 144, 240, 32);
        tarjeta.add(btnServicios);

        btnServicios.addActionListener(
                e -> mostrarServiciosContrato(contrato));

        return tarjeta;
    }

    // ==========================================================
    // MODIFICAR
    // ==========================================================

    private void modificarContrato(Contrato contrato) {

        ArrayList<Plan> planes = altice.getLosPlanes();
        ArrayList<Comercial> empleados = altice.obtenerEmpleadosPorTipo(Comercial.class);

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
                                + plan.getNombre());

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
                                + comercial.getApellido());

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

        JTextField txtDiaCorte =
                new JTextField(String.valueOf(contrato.getDiaCorte()));

        JPanel panel = new JPanel(
                new GridLayout(0, 1, 5, 5));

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
                JOptionPane.PLAIN_MESSAGE);

        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        if (cmbPlan.getSelectedIndex() < 0
                || cmbComercial.getSelectedIndex() < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Debe seleccionar un plan y un comercial.",
                    "Datos inválidos",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        int diaCorte;

        try {
            diaCorte = Integer.parseInt(
                    txtDiaCorte.getText().trim());

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "El día de corte debe ser un número entero.",
                    "Datos inválidos",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        if (diaCorte < 1 || diaCorte > 28) {

            JOptionPane.showMessageDialog(
                    this,
                    "El día de corte debe estar entre 1 y 28.",
                    "Datos inválidos",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        String codigoPlan =
                obtenerCodigoCombo(
                        cmbPlan.getSelectedItem());

        String codigoComercial =
                obtenerCodigoCombo(
                        cmbComercial.getSelectedItem());

        boolean modificado =
                altice.modificarContrato(
                        contrato.getIdContrato(),
                        codigoPlan,
                        codigoComercial,
                        diaCorte);

        if (modificado) {

            JOptionPane.showMessageDialog(
                    this,
                    "Contrato modificado correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE);

            cargarContratos();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo modificar el contrato.\n\n"
                    + "Verifique que el plan y el comercial sean válidos "
                    + "y que no exista otro contrato vigente con ese plan.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==========================================================
    // SUSPENDER
    // ==========================================================

    private void suspenderContrato(Contrato contrato) {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de que desea suspender el contrato "
                        + "\"" + contrato.getIdContrato() + "\"?\n\n"
                        + "El contrato quedará en estado SUSPENDIDO.",
                "Suspender contrato",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        if (altice.suspenderContrato(
                contrato.getIdContrato())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Contrato suspendido correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE);

            cargarContratos();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo suspender el contrato.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==========================================================
    // REACTIVAR
    // ==========================================================

    private void reactivarContrato(Contrato contrato) {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea reactivar el contrato "
                        + "\"" + contrato.getIdContrato() + "\"?",
                "Reactivar contrato",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        if (altice.reactivarContrato(
                contrato.getIdContrato())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Contrato reactivado correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE);

            cargarContratos();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo reactivar el contrato.\n\n"
                    + "Verifique que el cliente esté activo "
                    + "y que no tenga facturas vencidas.",
                    "No se puede reactivar",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    // ==========================================================
    // CANCELAR
    // ==========================================================

    private void cancelarContrato(Contrato contrato) {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de que desea cancelar el contrato "
                        + "\"" + contrato.getIdContrato() + "\"?\n\n"
                        + "El contrato no será eliminado y permanecerá "
                        + "en el historial.",
                "Cancelar contrato",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        if (altice.cancelarContrato(
                contrato.getIdContrato())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Contrato cancelado correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE);

            cargarContratos();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo cancelar el contrato.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==========================================================
    // ELIMINAR
    // ==========================================================

    private void eliminarContrato(Contrato contrato) {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de que desea eliminar el contrato "
                        + "\"" + contrato.getIdContrato() + "\"?\n\n"
                        + "El contrato solo puede eliminarse si "
                        + "no tiene facturas asociadas.",
                "Eliminar contrato",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        if (altice.eliminarContrato(
                contrato.getIdContrato())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Contrato eliminado correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE);

            cargarContratos();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se puede eliminar este contrato porque "
                            + "tiene una o más facturas asociadas.\n\n"
                            + "El contrato debe conservarse como parte "
                            + "del historial.",
                    "Contrato en uso",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    // ==========================================================
    // SERVICIOS
    // ==========================================================

    private void mostrarServiciosContrato(Contrato contrato) {

        ArrayList<logico.Servicio> servicios =
                altice.obtenerServiciosContrato(
                        contrato.getIdContrato());

        if (servicios.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Este contrato no tiene servicios asociados.",
                    "Servicios",
                    JOptionPane.INFORMATION_MESSAGE);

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
                            servicio.getPrecio()))
                    .append("\n\n");
        }

        JOptionPane.showMessageDialog(
                this,
                texto.toString(),
                "Servicios del contrato",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ==========================================================
    // HELPERS
    // ==========================================================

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

        Comercial comercial =
                contrato.getComercialAsignado();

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

    private void agregarDato(
            JPanel panel,
            String etiqueta,
            String valor,
            int x,
            int y,
            int ancho) {

        JLabel lbl = new JLabel(
                "<html><b>"
                        + etiqueta
                        + "</b> "
                        + valor
                        + "</html>");

        lbl.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        lbl.setForeground(
                new Color(80, 85, 90));

        lbl.setBounds(x, y, ancho, 25);

        panel.add(lbl);
    }

    private void configurarBotonPrincipal(
            JButton boton) {

        boton.setFont(
                new Font("SansSerif", Font.BOLD, 11));

        boton.setForeground(Color.WHITE);
        boton.setBackground(AZUL);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setMargin(
                new Insets(2, 8, 2, 8));

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR));
    }

    private void configurarBotonSecundario(
            JButton boton) {

        boton.setFont(
                new Font("SansSerif", Font.BOLD, 11));

        boton.setForeground(AZUL_OSCURO);
        boton.setBackground(AZUL_CLARO);
        boton.setFocusPainted(false);

        boton.setBorder(
                BorderFactory.createLineBorder(
                        new Color(190, 205, 220)));

        boton.setMargin(
                new Insets(2, 8, 2, 8));

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR));
    }

    private void configurarBotonPeligro(
            JButton boton) {

        boton.setFont(
                new Font("SansSerif", Font.BOLD, 11));

        boton.setForeground(Color.WHITE);
        boton.setBackground(ROJO);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);

        boton.setMargin(
                new Insets(2, 8, 2, 8));

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR));
    }

    private void configurarBotonVerde(
            JButton boton) {

        boton.setFont(
                new Font("SansSerif", Font.BOLD, 11));

        boton.setForeground(Color.WHITE);
        boton.setBackground(VERDE);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);

        boton.setMargin(
                new Insets(2, 8, 2, 8));

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR));
    }

    private void configurarBotonNaranja(
            JButton boton) {

        boton.setFont(
                new Font("SansSerif", Font.BOLD, 11));

        boton.setForeground(Color.WHITE);
        boton.setBackground(NARANJA);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);

        boton.setMargin(
                new Insets(2, 8, 2, 8));

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR));
    }
}