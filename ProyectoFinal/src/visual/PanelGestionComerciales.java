
package visual;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.SimpleDateFormat;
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
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import logico.Altice;
import logico.Comercial;

public class PanelGestionComerciales extends JPanel {

    private static final long serialVersionUID = 1L;

    // PALETA DE COLORES

    private final Color AZUL_OSCURO = new Color(13, 71, 161);
    private final Color AZUL = new Color(25, 118, 210);
    private final Color AZUL_CLARO = new Color(227, 242, 253);
    private final Color FONDO = new Color(243, 247, 252);
    private final Color BLANCO = Color.WHITE;
    private final Color TEXTO = new Color(45, 55, 72);
    private final Color GRIS = new Color(110, 120, 135);
    private final Color BORDE = new Color(210, 222, 235);
    private final Color ROJO = new Color(198, 40, 40);
    private final Color ROJO_CLARO = new Color(255, 235, 238);
    private final Color VERDE = new Color(46, 125, 50);
    private final Color VERDE_CLARO = new Color(232, 245, 233);

    private Altice altice;

    private JTextField txtBuscar;

    private JPanel panelTarjetas;

    private JLabel lblCantidad;

    private SimpleDateFormat formatoFecha =
            new SimpleDateFormat("dd/MM/yyyy");

    public PanelGestionComerciales() {

        altice = Altice.getInstancia();

        setPreferredSize(new Dimension(1050, 710));
        setMinimumSize(new Dimension(1050, 710));
        setLayout(null);
        setBackground(FONDO);

        construirInterfaz();

        cargarComerciales();
    }

    // =====================================================
    // CONSTRUIR INTERFAZ PRINCIPAL
    // =====================================================

    private void construirInterfaz() {

        // ENCABEZADO

        JPanel panelTitulo = new JPanel(null);

        panelTitulo.setBounds(25, 18, 1000, 75);
        panelTitulo.setBackground(AZUL_OSCURO);

        add(panelTitulo);

        JLabel lblTitulo = new JLabel("GESTIÓN DE COMERCIALES");

        lblTitulo.setBounds(30, 12, 600, 32);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        lblTitulo.setForeground(BLANCO);

        panelTitulo.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel(
                "Consulta, modifica y administra los comerciales registrados"
        );

        lblSubtitulo.setBounds(32, 45, 750, 20);
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSubtitulo.setForeground(new Color(210, 225, 245));

        panelTitulo.add(lblSubtitulo);

        // PANEL DE BÚSQUEDA

        JPanel panelBusqueda = new JPanel(null);

        panelBusqueda.setBounds(25, 110, 1000, 90);
        panelBusqueda.setBackground(BLANCO);
        panelBusqueda.setBorder(new LineBorder(BORDE, 1, true));

        add(panelBusqueda);

        JLabel lblBuscar = new JLabel("Buscar comercial");

        lblBuscar.setBounds(22, 12, 300, 25);
        lblBuscar.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblBuscar.setForeground(AZUL_OSCURO);

        panelBusqueda.add(lblBuscar);

        txtBuscar = new JTextField();

        txtBuscar.setBounds(22, 43, 650, 30);
        configurarCampo(txtBuscar);

        txtBuscar.setToolTipText(
                "Buscar por código, cédula, nombre, apellido, teléfono o correo"
        );

        panelBusqueda.add(txtBuscar);

        JButton btnLimpiar = new JButton("Limpiar búsqueda");

        btnLimpiar.setBounds(690, 43, 165, 30);
        configurarBotonSecundario(btnLimpiar);

        panelBusqueda.add(btnLimpiar);

        lblCantidad = new JLabel("Resultados: 0");

        lblCantidad.setBounds(855, 43, 135, 30);
        lblCantidad.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblCantidad.setForeground(GRIS);
        lblCantidad.setHorizontalAlignment(SwingConstants.RIGHT);

        panelBusqueda.add(lblCantidad);

        btnLimpiar.addActionListener(e -> {
            txtBuscar.setText("");
            txtBuscar.requestFocus();
        });

        // PANEL DEL LISTADO

        JPanel panelListado = new JPanel(new BorderLayout());

        panelListado.setBounds(25, 215, 1000, 465);
        panelListado.setBackground(BLANCO);
        panelListado.setBorder(new LineBorder(BORDE, 1, true));

        add(panelListado);

        JLabel lblListado = new JLabel("  Comerciales registrados");

        lblListado.setPreferredSize(new Dimension(980, 42));
        lblListado.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblListado.setForeground(AZUL_OSCURO);
        lblListado.setBorder(new EmptyBorder(5, 10, 5, 5));

        panelListado.add(lblListado, BorderLayout.NORTH);

        // CONTENEDOR DE TARJETAS

        panelTarjetas = new JPanel();

        panelTarjetas.setLayout(
                new BoxLayout(panelTarjetas, BoxLayout.Y_AXIS)
        );

        panelTarjetas.setBackground(FONDO);
        panelTarjetas.setBorder(
                new EmptyBorder(10, 12, 10, 12)
        );

        JScrollPane scrollPane = new JScrollPane(panelTarjetas);

        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(FONDO);

        panelListado.add(scrollPane, BorderLayout.CENTER);

        // BÚSQUEDA DINÁMICA

        txtBuscar.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                cargarComerciales();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                cargarComerciales();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                cargarComerciales();
            }
        });
    }

    // =====================================================
    // CARGAR COMERCIALES
    // =====================================================

    private void cargarComerciales() {

        panelTarjetas.removeAll();

        ArrayList<Comercial> comerciales =
                altice.obtenerEmpleadosPorTipo(Comercial.class);

        String busqueda = txtBuscar.getText()
                .trim()
                .toLowerCase();

        int encontrados = 0;

        for (Comercial comercial : comerciales) {

            if (coincideBusqueda(comercial, busqueda)) {

                JPanel tarjeta = crearTarjetaComercial(comercial);

                tarjeta.setAlignmentX(LEFT_ALIGNMENT);

                panelTarjetas.add(tarjeta);

                panelTarjetas.add(Box.createVerticalStrut(10));

                encontrados++;
            }
        }

        lblCantidad.setText(
                "Resultados: " + encontrados
        );

        if (encontrados == 0) {

            JLabel lblVacio = new JLabel(
                    busqueda.isEmpty()
                            ? "No hay comerciales registrados."
                            : "No se encontraron comerciales con esa búsqueda."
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
    // FILTRAR COMERCIALES
    // =====================================================

    private boolean coincideBusqueda(
            Comercial comercial,
            String busqueda) {

        if (busqueda.isEmpty()) {
            return true;
        }

        return contiene(comercial.getCodigo(), busqueda)
                || contiene(comercial.getCedula(), busqueda)
                || contiene(comercial.getNombre(), busqueda)
                || contiene(comercial.getApellido(), busqueda)
                || contiene(comercial.getTelefono(), busqueda)
                || contiene(comercial.getCorreo(), busqueda)
                || contiene(comercial.getDireccion(), busqueda)
                || contiene(comercial.getUsuario(), busqueda);
    }

    private boolean contiene(String valor, String busqueda) {

        if (valor == null) {
            return false;
        }

        return valor.toLowerCase().contains(busqueda);
    }

    // =====================================================
    // CREAR TARJETA DE COMERCIAL
    // =====================================================

    private JPanel crearTarjetaComercial(Comercial comercial) {

        JPanel tarjeta = new JPanel(new BorderLayout(15, 5));

        tarjeta.setBackground(BLANCO);

        tarjeta.setPreferredSize(
                new Dimension(950, 190)
        );

        tarjeta.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 190)
        );

        tarjeta.setMinimumSize(
                new Dimension(700, 190)
        );

        tarjeta.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDE, 1, true),
                        new EmptyBorder(12, 15, 12, 15)
                )
        );

        // INFORMACIÓN DEL COMERCIAL

        JPanel panelInformacion = new JPanel(new BorderLayout(5, 8));

        panelInformacion.setBackground(BLANCO);

        JPanel panelSuperior = new JPanel(new BorderLayout());

        panelSuperior.setBackground(BLANCO);

        JLabel lblNombre = new JLabel(
                comercial.getNombre() + " " + comercial.getApellido()
        );

        lblNombre.setFont(
                new Font("SansSerif", Font.BOLD, 17)
        );

        lblNombre.setForeground(AZUL_OSCURO);

        panelSuperior.add(lblNombre, BorderLayout.WEST);

        // ESTADO

        JLabel lblEstado = new JLabel(
                comercial.isActivo() ? " ACTIVO " : " INACTIVO "
        );

        lblEstado.setFont(
                new Font("SansSerif", Font.BOLD, 11)
        );

        lblEstado.setOpaque(true);

        lblEstado.setBorder(
                new EmptyBorder(5, 9, 5, 9)
        );

        if (comercial.isActivo()) {

            lblEstado.setBackground(VERDE_CLARO);
            lblEstado.setForeground(VERDE);

        } else {

            lblEstado.setBackground(ROJO_CLARO);
            lblEstado.setForeground(ROJO);
        }

        panelSuperior.add(lblEstado, BorderLayout.EAST);

        panelInformacion.add(
                panelSuperior,
                BorderLayout.NORTH
        );

        // DATOS DEL COMERCIAL

        JPanel panelDatos = new JPanel(
                new GridLayout(5, 2, 15, 5)
        );

        panelDatos.setBackground(BLANCO);

        agregarDato(panelDatos, "Código: ", comercial.getCodigo());

        agregarDato(panelDatos, "Cédula: ", comercial.getCedula());

        agregarDato(panelDatos, "Teléfono: ", comercial.getTelefono());

        agregarDato(panelDatos, "Correo: ", comercial.getCorreo());

        agregarDato(panelDatos, "Dirección: ", comercial.getDireccion());

        agregarDato(
                panelDatos,
                "Salario base: ",
                "RD$ " + comercial.getSalarioBase()
        );

        agregarDato(
                panelDatos,
                "Meta mensual: ",
                "RD$ " + comercial.getMetaMensual()
        );

        agregarDato(
                panelDatos,
                "Comisión: ",
                comercial.getPorcientoComision() + "%"
        );

        agregarDato(
                panelDatos,
                "Fecha de ingreso: ",
                comercial.getFechaIngreso() != null
                        ? formatoFecha.format(comercial.getFechaIngreso())
                        : "Sin fecha"
        );

        int cantidadContratos = altice.obtenerContratosComercial(
                comercial.getCodigo()
        ).size();

        agregarDato(
                panelDatos,
                "Contratos asociados: ",
                String.valueOf(cantidadContratos)
        );

        panelInformacion.add(
                panelDatos,
                BorderLayout.CENTER
        );

        tarjeta.add(
                panelInformacion,
                BorderLayout.CENTER
        );

        // BOTONES DE ACCIÓN

        JPanel panelBotones = new JPanel();

        panelBotones.setLayout(
                new BoxLayout(panelBotones, BoxLayout.Y_AXIS)
        );

        panelBotones.setBackground(BLANCO);

        JButton btnModificar = new JButton("Modificar");

        configurarBotonPrincipal(btnModificar);

        btnModificar.setPreferredSize(
                new Dimension(125, 35)
        );

        btnModificar.setMaximumSize(
                new Dimension(125, 35)
        );

        btnModificar.addActionListener(e -> {
            mostrarEdicion(tarjeta, comercial);
        });

        panelBotones.add(btnModificar);

        panelBotones.add(Box.createVerticalStrut(10));

        JButton btnEstado;

        if (comercial.isActivo()) {

            btnEstado = new JButton("Desactivar");

            configurarBotonPeligro(btnEstado);

            btnEstado.addActionListener(e -> {
                desactivarComercial(comercial);
            });

        } else {

            btnEstado = new JButton("Reactivar");

            configurarBotonExito(btnEstado);

            btnEstado.addActionListener(e -> {
                reactivarComercial(comercial);
            });
        }

        btnEstado.setPreferredSize(
                new Dimension(125, 35)
        );

        btnEstado.setMaximumSize(
                new Dimension(125, 35)
        );

        panelBotones.add(btnEstado);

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
                "<html><b>" + etiqueta + "</b>"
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
    // MODIFICAR COMERCIAL EN LA MISMA TARJETA
    // =====================================================

    private void mostrarEdicion(
            JPanel tarjeta,
            Comercial comercial) {

        tarjeta.removeAll();

        tarjeta.setLayout(new BorderLayout(10, 10));

        tarjeta.setPreferredSize(
                new Dimension(950, 300)
        );

        tarjeta.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 300)
        );

        tarjeta.setMinimumSize(
                new Dimension(700, 300)
        );

        tarjeta.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(AZUL, 1, true),
                        new EmptyBorder(12, 15, 12, 15)
                )
        );

        // ENCABEZADO DE EDICIÓN

        JLabel lblTitulo = new JLabel(
                "Modificar comercial: " + comercial.getCodigo()
        );

        lblTitulo.setFont(
                new Font("SansSerif", Font.BOLD, 16)
        );

        lblTitulo.setForeground(AZUL_OSCURO);

        tarjeta.add(
                lblTitulo,
                BorderLayout.NORTH
        );

        // CAMPOS DE EDICIÓN

        JPanel panelCampos = new JPanel(
                new GridLayout(4, 4, 12, 10)
        );

        panelCampos.setBackground(BLANCO);

        JTextField txtNombre = crearCampoEdicion(
                panelCampos,
                "Nombre:",
                comercial.getNombre()
        );

        JTextField txtApellido = crearCampoEdicion(
                panelCampos,
                "Apellido:",
                comercial.getApellido()
        );

        JTextField txtTelefono = crearCampoEdicion(
                panelCampos,
                "Teléfono:",
                comercial.getTelefono()
        );

        JTextField txtCorreo = crearCampoEdicion(
                panelCampos,
                "Correo:",
                comercial.getCorreo()
        );

        JTextField txtDireccion = crearCampoEdicion(
                panelCampos,
                "Dirección:",
                comercial.getDireccion()
        );

        JTextField txtSalario = crearCampoEdicion(
                panelCampos,
                "Salario base:",
                String.valueOf(comercial.getSalarioBase())
        );

        JTextField txtMeta = crearCampoEdicion(
                panelCampos,
                "Meta mensual:",
                String.valueOf(comercial.getMetaMensual())
        );

        JTextField txtComision = crearCampoEdicion(
                panelCampos,
                "Comisión (%):",
                String.valueOf(comercial.getPorcientoComision())
        );

        tarjeta.add(
                panelCampos,
                BorderLayout.CENTER
        );

        // BOTONES

        JPanel panelAcciones = new JPanel();

        panelAcciones.setBackground(BLANCO);

        JButton btnGuardar = new JButton("Guardar cambios");

        configurarBotonPrincipal(btnGuardar);

        JButton btnCancelar = new JButton("Cancelar");

        configurarBotonSecundario(btnCancelar);

        panelAcciones.add(btnGuardar);
        panelAcciones.add(btnCancelar);

        tarjeta.add(
                panelAcciones,
                BorderLayout.SOUTH
        );

        // EVENTO GUARDAR

        btnGuardar.addActionListener(e -> {

            String nombre = txtNombre.getText().trim();
            String apellido = txtApellido.getText().trim();
            String telefono = txtTelefono.getText().trim();
            String correo = txtCorreo.getText().trim();
            String direccion = txtDireccion.getText().trim();

            if (nombre.isEmpty() || apellido.isEmpty()
                    || telefono.isEmpty() || correo.isEmpty()
                    || direccion.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Debe completar todos los campos.",
                        "Datos incompletos",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            float salario;
            float meta;
            float comision;

            try {

                salario = Float.parseFloat(
                        txtSalario.getText().trim()
                );

                meta = Float.parseFloat(
                        txtMeta.getText().trim()
                );

                comision = Float.parseFloat(
                        txtComision.getText().trim()
                );

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Salario, meta y comisión deben contener números válidos.",
                        "Valores incorrectos",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            if (!Float.isFinite(salario)
                    || !Float.isFinite(meta)
                    || !Float.isFinite(comision)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Los valores numéricos son demasiado grandes.",
                        "Valores incorrectos",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            if (salario <= 0 || meta <= 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "El salario y la meta mensual deben ser mayores que cero.",
                        "Valores incorrectos",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            if (comision < 0 || comision > 100) {

                JOptionPane.showMessageDialog(
                        this,
                        "La comisión debe estar entre 0 y 100.",
                        "Valores incorrectos",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            boolean modificado = altice.modificarComercial(
                    comercial.getCodigo(),
                    nombre,
                    apellido,
                    telefono,
                    correo,
                    direccion,
                    salario,
                    meta,
                    comision
            );

            if (modificado) {

                JOptionPane.showMessageDialog(
                        this,
                        "Los datos del comercial fueron actualizados correctamente.",
                        "Modificación exitosa",
                        JOptionPane.INFORMATION_MESSAGE
                );

                cargarComerciales();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "No fue posible modificar el comercial.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        // EVENTO CANCELAR

        btnCancelar.addActionListener(e -> {
            cargarComerciales();
        });

        tarjeta.revalidate();
        tarjeta.repaint();
    }

    // =====================================================
    // CREAR CAMPOS DEL FORMULARIO DE EDICIÓN
    // =====================================================

    private JTextField crearCampoEdicion(
            JPanel panel,
            String etiqueta,
            String valor) {

        JLabel lbl = new JLabel(etiqueta);

        lbl.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        lbl.setForeground(TEXTO);

        panel.add(lbl);

        JTextField campo = new JTextField(
                valor != null ? valor : ""
        );

        configurarCampo(campo);

        panel.add(campo);

        return campo;
    }

    // =====================================================
    // DESACTIVAR COMERCIAL
    // =====================================================

    private void desactivarComercial(Comercial comercial) {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de que desea desactivar al comercial "
                        + comercial.getNombre() + " "
                        + comercial.getApellido() + "?\n\n"
                        + "Sus datos y contratos permanecerán almacenados "
                        + "en el sistema.",
                "Confirmar desactivación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        boolean desactivado = altice.desactivarEmpleado(
                comercial.getCodigo()
        );

        if (desactivado) {

            JOptionPane.showMessageDialog(
                    this,
                    "El comercial fue desactivado correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarComerciales();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible desactivar el comercial.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =====================================================
    // REACTIVAR COMERCIAL
    // =====================================================

    private void reactivarComercial(Comercial comercial) {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea reactivar al comercial "
                        + comercial.getNombre() + " "
                        + comercial.getApellido() + "?",
                "Confirmar reactivación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        boolean activado = altice.activarEmpleado(
                comercial.getCodigo()
        );

        if (activado) {

            JOptionPane.showMessageDialog(
                    this,
                    "El comercial fue reactivado correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarComerciales();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible reactivar al comercial.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =====================================================
    // ESTILO DE LOS CAMPOS
    // =====================================================

    private void configurarCampo(JTextField campo) {

        campo.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        campo.setForeground(TEXTO);
        campo.setBackground(new Color(250, 252, 255));

        campo.setBorder(
                new LineBorder(BORDE, 1, true)
        );

        campo.setMargin(
                new java.awt.Insets(4, 10, 4, 10)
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
                new Font("SansSerif", Font.BOLD, 12)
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
                new Font("SansSerif", Font.BOLD, 12)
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

    private void configurarBotonExito(JButton boton) {

        boton.setFont(
                new Font("SansSerif", Font.BOLD, 12)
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
}
