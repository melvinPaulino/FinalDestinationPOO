package visual;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import logico.Altice;
import logico.Plan;
import logico.Servicio;

public class PanelGestionPlan extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color FONDO = new Color(245, 247, 250);
    private static final Color AZUL_OSCURO = new Color(18, 43, 70);
    private static final Color AZUL = new Color(31, 78, 121);
    private static final Color AZUL_CLARO = new Color(230, 239, 248);
    private static final Color VERDE = new Color(40, 167, 69);
    private static final Color ROJO = new Color(220, 53, 69);
    private static final Color GRIS = new Color(108, 117, 125);

    private Altice altice;

    private JPanel panelTarjetas;
    private JLabel lblResultados;

    private JTextField txtBuscar;

    /**
     * Create the panel.
     */
    public PanelGestionPlan() {

        altice = Altice.getInstancia();

        setPreferredSize(new Dimension(1050, 710));
        setMinimumSize(new Dimension(1050, 710));
        setLayout(null);
        setBackground(FONDO);

        // =========================
        // PANEL DEL TITULO
        // =========================

        JPanel panelTitulo = new JPanel();
        panelTitulo.setLayout(null);
        panelTitulo.setBackground(AZUL_OSCURO);
        panelTitulo.setBounds(25, 18, 1000, 75);
        add(panelTitulo);

        JLabel lblTitulo = new JLabel("Gestión de planes");
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblTitulo.setBounds(25, 10, 500, 32);
        panelTitulo.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel("Consultar, modificar, activar, desactivar y eliminar planes");
        lblSubtitulo.setForeground(new Color(210, 220, 230));
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSubtitulo.setBounds(27, 43, 650, 20);
        panelTitulo.add(lblSubtitulo);

        // =========================
        // PANEL DE BUSQUEDA
        // =========================

        JPanel panelBusqueda = new JPanel();
        panelBusqueda.setLayout(null);
        panelBusqueda.setBackground(Color.WHITE);
        panelBusqueda.setBorder(BorderFactory.createLineBorder(new Color(220, 224, 230)));
        panelBusqueda.setBounds(25, 110, 1000, 90);
        add(panelBusqueda);

        JLabel lblBuscar = new JLabel("Buscar plan");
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

        lblResultados = new JLabel("0 planes");
        lblResultados.setForeground(GRIS);
        lblResultados.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblResultados.setHorizontalAlignment(JLabel.RIGHT);
        lblResultados.setBounds(850, 38, 125, 32);
        panelBusqueda.add(lblResultados);

        // =========================
        // PANEL DE LISTADO
        // =========================

        JPanel panelListado = new JPanel();
        panelListado.setLayout(null);
        panelListado.setBackground(Color.WHITE);
        panelListado.setBorder(BorderFactory.createLineBorder(new Color(220, 224, 230)));
        panelListado.setBounds(25, 215, 1000, 465);
        add(panelListado);

        JLabel lblListado = new JLabel("Planes registrados");
        lblListado.setForeground(AZUL_OSCURO);
        lblListado.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblListado.setBounds(20, 15, 300, 25);
        panelListado.add(lblListado);

        JScrollPane scroll = new JScrollPane();
        scroll.setBorder(null);
        scroll.setBounds(15, 50, 970, 400);
        panelListado.add(scroll);

        panelTarjetas = new JPanel();
        panelTarjetas.setLayout(new BoxLayout(panelTarjetas, BoxLayout.Y_AXIS));
        panelTarjetas.setBackground(FONDO);
        panelTarjetas.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        scroll.setViewportView(panelTarjetas);

        // =========================
        // EVENTOS
        // =========================

        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                cargarPlanes();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                cargarPlanes();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                cargarPlanes();
            }
        });

        btnLimpiar.addActionListener(e -> {
            txtBuscar.setText("");
            cargarPlanes();
        });

        cargarPlanes();
    }

    // ==========================================================
    // CARGAR PLANES
    // ==========================================================

    private void cargarPlanes() {

        panelTarjetas.removeAll();

        String busqueda = txtBuscar.getText().trim().toLowerCase();

        ArrayList<Plan> planes = altice.getLosPlanes();

        int encontrados = 0;

        for (Plan plan : planes) {

            String codigo = plan.getCodigo() != null ? plan.getCodigo().toLowerCase() : "";
            String nombre = plan.getNombre() != null ? plan.getNombre().toLowerCase() : "";
            String descripcion = plan.getDescripcion() != null ? plan.getDescripcion().toLowerCase() : "";

            if (!codigo.contains(busqueda)
                    && !nombre.contains(busqueda)
                    && !descripcion.contains(busqueda)) {
                continue;
            }

            panelTarjetas.add(crearTarjetaPlan(plan));
            panelTarjetas.add(Box.createVerticalStrut(10));

            encontrados++;
        }

        lblResultados.setText(encontrados + (encontrados == 1 ? " plan" : " planes"));

        panelTarjetas.revalidate();
        panelTarjetas.repaint();
    }

    // ==========================================================
    // CREAR TARJETA
    // ==========================================================

    private JPanel crearTarjetaPlan(Plan plan) {

        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(null);
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setPreferredSize(new Dimension(930, 175));
        tarjeta.setMinimumSize(new Dimension(930, 175));
        tarjeta.setMaximumSize(new Dimension(930, 175));

        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 230)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        // =========================
        // INFORMACION
        // =========================

        JLabel lblNombre = new JLabel(plan.getNombre());
        lblNombre.setForeground(AZUL_OSCURO);
        lblNombre.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblNombre.setBounds(20, 15, 430, 25);
        tarjeta.add(lblNombre);

        JLabel lblEstado = new JLabel(plan.isActivo() ? "ACTIVO" : "INACTIVO");
        lblEstado.setOpaque(true);
        lblEstado.setHorizontalAlignment(JLabel.CENTER);
        lblEstado.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblEstado.setForeground(Color.WHITE);
        lblEstado.setBackground(plan.isActivo() ? VERDE : ROJO);
        lblEstado.setBounds(370, 16, 80, 23);
        tarjeta.add(lblEstado);

        agregarDato(tarjeta, "Código:", plan.getCodigo(), 20, 50, 210);
        agregarDato(tarjeta, "Descuento:", String.format("%.2f%%", plan.getDescuento()),
                235, 50, 210);

        float precio = altice.calcularPrecioPlan(plan.getCodigo());

        agregarDato(tarjeta, "Precio:", String.format("RD$ %.2f", precio),
                20, 78, 210);

        int cantidadServicios = plan.getLosServicios() != null
                ? plan.getLosServicios().size()
                : 0;

        agregarDato(tarjeta, "Servicios:", String.valueOf(cantidadServicios),
                235, 78, 210);

        JLabel lblDescripcion = new JLabel(
                "<html><b>Descripción:</b> " +
                (plan.getDescripcion() == null || plan.getDescripcion().isBlank()
                        ? "Sin descripción"
                        : plan.getDescripcion()) +
                "</html>"
        );

        lblDescripcion.setForeground(new Color(80, 85, 90));
        lblDescripcion.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblDescripcion.setBounds(20, 108, 425, 45);
        tarjeta.add(lblDescripcion);

        // =========================
        // BOTONES
        // =========================

        JButton btnModificar = new JButton("Modificar");
        configurarBotonPrincipal(btnModificar);
        btnModificar.setBounds(650, 15, 115, 32);
        tarjeta.add(btnModificar);

        JButton btnEstado;

        if (plan.isActivo()) {

            btnEstado = new JButton("Desactivar");
            configurarBotonPeligro(btnEstado);

            btnEstado.addActionListener(e -> desactivarPlan(plan));

        } else {

            btnEstado = new JButton("Reactivar");
            configurarBotonVerde(btnEstado);

            btnEstado.addActionListener(e -> activarPlan(plan));
        }

        btnEstado.setBounds(775, 15, 115, 32);
        tarjeta.add(btnEstado);

        JButton btnEliminar = new JButton("Eliminar");
        configurarBotonPeligro(btnEliminar);
        btnEliminar.setBounds(650, 58, 240, 32);
        tarjeta.add(btnEliminar);

        // =========================
        // EVENTOS
        // =========================

        btnModificar.addActionListener(e -> modificarPlan(plan));

        btnEliminar.addActionListener(e -> eliminarPlan(plan));

        return tarjeta;
    }

    // ==========================================================
    // MODIFICAR
    // ==========================================================

    private void modificarPlan(Plan plan) {

        JTextField txtNombre = new JTextField(plan.getNombre());
        JTextField txtDescripcion = new JTextField(plan.getDescripcion());
        JTextField txtDescuento = new JTextField(String.valueOf(plan.getDescuento()));

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));

        panel.add(new JLabel("Nombre:"));
        panel.add(txtNombre);

        panel.add(new JLabel("Descripción:"));
        panel.add(txtDescripcion);

        panel.add(new JLabel("Descuento (%):"));
        panel.add(txtDescuento);

        int opcion = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Modificar plan " + plan.getCodigo(),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        String nombre = txtNombre.getText().trim();
        String descripcion = txtDescripcion.getText().trim();

        float descuento;

        try {
            descuento = Float.parseFloat(txtDescuento.getText().trim());

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "El descuento debe ser un número válido.",
                    "Datos inválidos",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (nombre.isBlank() || descuento < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "El nombre es obligatorio y el descuento no puede ser negativo.",
                    "Datos inválidos",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (altice.modificarPlan(
                plan.getCodigo(),
                nombre,
                descripcion,
                descuento)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Plan modificado correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarPlanes();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo modificar el plan.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ==========================================================
    // DESACTIVAR
    // ==========================================================

    private void desactivarPlan(Plan plan) {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de que desea desactivar el plan \""
                        + plan.getNombre() + "\"?\n\n"
                        + "El plan conservará toda su información y no podrá utilizarse para nuevos contratos.",
                "Desactivar plan",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        if (altice.desactivarPlan(plan.getCodigo())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Plan desactivado correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarPlanes();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo desactivar el plan.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ==========================================================
    // REACTIVAR
    // ==========================================================

    private void activarPlan(Plan plan) {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea reactivar el plan \"" + plan.getNombre() + "\"?",
                "Reactivar plan",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        if (altice.activarPlan(plan.getCodigo())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Plan reactivado correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarPlanes();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo reactivar el plan.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ==========================================================
    // ELIMINAR
    // ==========================================================

    private void eliminarPlan(Plan plan) {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de que desea eliminar el plan \""
                        + plan.getNombre() + "\"?\n\n"
                        + "Esta operación eliminará el plan permanentemente si no tiene contratos asociados.",
                "Eliminar plan",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        if (altice.eliminarPlan(plan.getCodigo())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Plan eliminado correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarPlanes();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se puede eliminar este plan porque está asociado "
                            + "a uno o más contratos.\n\n"
                            + "El plan debe conservarse y puede desactivarse en su lugar.",
                    "Plan en uso",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // ==========================================================
    // AGREGAR DATO
    // ==========================================================

    private void agregarDato(
            JPanel panel,
            String etiqueta,
            String valor,
            int x,
            int y,
            int ancho) {

        JLabel lbl = new JLabel(
                "<html><b>" + etiqueta + "</b> " + valor + "</html>"
        );

        lbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lbl.setForeground(new Color(80, 85, 90));
        lbl.setBounds(x, y, ancho, 25);

        panel.add(lbl);
    }

    // ==========================================================
    // ESTILOS DE BOTONES
    // ==========================================================

    private void configurarBotonPrincipal(JButton boton) {

        boton.setFont(new Font("SansSerif", Font.BOLD, 11));
        boton.setForeground(Color.WHITE);
        boton.setBackground(AZUL);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setMargin(new Insets(2, 8, 2, 8));
        boton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }

    private void configurarBotonSecundario(JButton boton) {

        boton.setFont(new Font("SansSerif", Font.BOLD, 11));
        boton.setForeground(AZUL_OSCURO);
        boton.setBackground(AZUL_CLARO);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createLineBorder(new Color(190, 205, 220)));
        boton.setMargin(new Insets(2, 8, 2, 8));
        boton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }

    private void configurarBotonPeligro(JButton boton) {

        boton.setFont(new Font("SansSerif", Font.BOLD, 11));
        boton.setForeground(Color.WHITE);
        boton.setBackground(ROJO);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setMargin(new Insets(2, 8, 2, 8));
        boton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }

    private void configurarBotonVerde(JButton boton) {

        boton.setFont(new Font("SansSerif", Font.BOLD, 11));
        boton.setForeground(Color.WHITE);
        boton.setBackground(VERDE);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setMargin(new Insets(2, 8, 2, 8));
        boton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }
}