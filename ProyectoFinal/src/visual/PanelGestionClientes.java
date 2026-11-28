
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
import logico.Cliente;

public class PanelGestionClientes extends JPanel {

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

    public PanelGestionClientes() {

        altice = Altice.getInstancia();

        setPreferredSize(new Dimension(1050, 710));
        setMinimumSize(new Dimension(1050, 710));
        setLayout(null);
        setBackground(FONDO);

        construirInterfaz();

        cargarClientes();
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

        JLabel lblTitulo = new JLabel("GESTIÓN DE CLIENTES");
        lblTitulo.setBounds(30, 12, 500, 32);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        lblTitulo.setForeground(BLANCO);

        panelTitulo.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel(
                "Consulta, modifica y administra los clientes registrados"
        );

        lblSubtitulo.setBounds(32, 45, 700, 20);
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSubtitulo.setForeground(new Color(210, 225, 245));

        panelTitulo.add(lblSubtitulo);

        // PANEL DE BÚSQUEDA

        JPanel panelBusqueda = new JPanel(null);

        panelBusqueda.setBounds(25, 110, 1000, 90);
        panelBusqueda.setBackground(BLANCO);
        panelBusqueda.setBorder(
                new LineBorder(BORDE, 1, true)
        );

        add(panelBusqueda);

        JLabel lblBuscar = new JLabel("Buscar cliente");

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

        lblCantidad = new JLabel("Clientes registrados: 0");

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
        panelListado.setBorder(
                new LineBorder(BORDE, 1, true)
        );

        add(panelListado);

        JLabel lblListado = new JLabel("  Clientes registrados");

        lblListado.setPreferredSize(new Dimension(980, 42));
        lblListado.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblListado.setForeground(AZUL_OSCURO);
        lblListado.setBorder(
                new EmptyBorder(5, 10, 5, 5)
        );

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
                cargarClientes();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                cargarClientes();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                cargarClientes();
            }
        });
    }

    // =====================================================
    // CARGAR CLIENTES
    // =====================================================

    private void cargarClientes() {

        panelTarjetas.removeAll();

        ArrayList<Cliente> clientes = altice.obtenerClientes();

        String busqueda = txtBuscar.getText()
                .trim()
                .toLowerCase();

        int encontrados = 0;

        for (Cliente cliente : clientes) {

            if (coincideBusqueda(cliente, busqueda)) {

                JPanel tarjeta = crearTarjetaCliente(cliente);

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
                            ? "No hay clientes registrados."
                            : "No se encontraron clientes con esa búsqueda."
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
    // FILTRAR CLIENTES
    // =====================================================

    private boolean coincideBusqueda(
            Cliente cliente,
            String busqueda) {

        if (busqueda.isEmpty()) {
            return true;
        }

        return contiene(cliente.getCodigo(), busqueda)
                || contiene(cliente.getCedula(), busqueda)
                || contiene(cliente.getNombre(), busqueda)
                || contiene(cliente.getApellido(), busqueda)
                || contiene(cliente.getTelefono(), busqueda)
                || contiene(cliente.getCorreo(), busqueda)
                || contiene(cliente.getDireccion(), busqueda);
    }

    private boolean contiene(String valor, String busqueda) {

        if (valor == null) {
            return false;
        }

        return valor.toLowerCase().contains(busqueda);
    }

    // =====================================================
    // CREAR TARJETA DE CLIENTE
    // =====================================================

    private JPanel crearTarjetaCliente(Cliente cliente) {

        JPanel tarjeta = new JPanel(new BorderLayout(15, 5));

        tarjeta.setBackground(BLANCO);
        tarjeta.setBorder(
                new LineBorder(BORDE, 1, true)
        );

        tarjeta.setPreferredSize(
                new Dimension(950, 160)
        );

        tarjeta.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 160)
        );

        tarjeta.setMinimumSize(
                new Dimension(700, 160)
        );

        tarjeta.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDE, 1, true),
                        new EmptyBorder(12, 15, 12, 15)
                )
        );

        // INFORMACIÓN DEL CLIENTE

        JPanel panelInformacion = new JPanel(new BorderLayout(5, 8));

        panelInformacion.setBackground(BLANCO);

        JPanel panelSuperior = new JPanel(new BorderLayout());

        panelSuperior.setBackground(BLANCO);

        JLabel lblNombre = new JLabel(
                cliente.getNombre() + " " + cliente.getApellido()
        );

        lblNombre.setFont(
                new Font("SansSerif", Font.BOLD, 17)
        );

        lblNombre.setForeground(AZUL_OSCURO);

        panelSuperior.add(lblNombre, BorderLayout.WEST);

        // ESTADO

        JLabel lblEstado = new JLabel(
                cliente.isActivo() ? " ACTIVO " : " INACTIVO "
        );

        lblEstado.setFont(
                new Font("SansSerif", Font.BOLD, 11)
        );

        lblEstado.setOpaque(true);

        lblEstado.setBorder(
                new EmptyBorder(5, 9, 5, 9)
        );

        if (cliente.isActivo()) {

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

        // DATOS

        JPanel panelDatos = new JPanel(new GridLayout(3, 2, 15, 5));

        panelDatos.setBackground(BLANCO);

        agregarDato(
                panelDatos,
                "Código: ",
                cliente.getCodigo()
        );

        agregarDato(
                panelDatos,
                "Cédula: ",
                cliente.getCedula()
        );

        agregarDato(
                panelDatos,
                "Teléfono: ",
                cliente.getTelefono()
        );

        agregarDato(
                panelDatos,
                "Correo: ",
                cliente.getCorreo()
        );

        agregarDato(
                panelDatos,
                "Dirección: ",
                cliente.getDireccion()
        );

        agregarDato(
                panelDatos,
                "Fecha de registro: ",
                cliente.getFechaRegistro() != null
                        ? formatoFecha.format(cliente.getFechaRegistro())
                        : "Sin fecha"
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
            mostrarEdicion(tarjeta, cliente);
        });

        panelBotones.add(btnModificar);

        panelBotones.add(Box.createVerticalStrut(10));

        JButton btnEstado;

        if (cliente.isActivo()) {

            btnEstado = new JButton("Desactivar");

            configurarBotonPeligro(btnEstado);

            btnEstado.addActionListener(e -> {
                desactivarCliente(cliente);
            });

        } else {

            btnEstado = new JButton("Reactivar");

            configurarBotonExito(btnEstado);

            btnEstado.addActionListener(e -> {
                reactivarCliente(cliente);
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
    // MODIFICAR CLIENTE EN LA MISMA TARJETA
    // =====================================================

    private void mostrarEdicion(
            JPanel tarjeta,
            Cliente cliente) {

        tarjeta.removeAll();

        tarjeta.setLayout(new BorderLayout(10, 10));

        tarjeta.setPreferredSize(
                new Dimension(950, 255)
        );

        tarjeta.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 255)
        );

        tarjeta.setMinimumSize(
                new Dimension(700, 255)
        );

        tarjeta.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(AZUL, 1, true),
                        new EmptyBorder(12, 15, 12, 15)
                )
        );

        // ENCABEZADO DE EDICIÓN

        JLabel lblTitulo = new JLabel(
                "Modificar cliente: " + cliente.getCodigo()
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
                new GridLayout(3, 4, 12, 10)
        );

        panelCampos.setBackground(BLANCO);

        JTextField txtNombre = crearCampoEdicion(
                panelCampos,
                "Nombre:",
                cliente.getNombre()
        );

        JTextField txtApellido = crearCampoEdicion(
                panelCampos,
                "Apellido:",
                cliente.getApellido()
        );

        JTextField txtTelefono = crearCampoEdicion(
                panelCampos,
                "Teléfono:",
                cliente.getTelefono()
        );

        JTextField txtCorreo = crearCampoEdicion(
                panelCampos,
                "Correo:",
                cliente.getCorreo()
        );

        JTextField txtDireccion = crearCampoEdicion(
                panelCampos,
                "Dirección:",
                cliente.getDireccion()
        );

        panelCampos.add(new JLabel(""));
        panelCampos.add(new JLabel(""));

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

            if (nombre.isEmpty() || apellido.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "El nombre y el apellido son obligatorios.",
                        "Datos incompletos",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            boolean modificado = altice.modificarCliente(
                    cliente.getCodigo(),
                    nombre,
                    apellido,
                    telefono,
                    correo,
                    direccion
            );

            if (modificado) {

                JOptionPane.showMessageDialog(
                        this,
                        "Los datos del cliente fueron actualizados correctamente.",
                        "Modificación exitosa",
                        JOptionPane.INFORMATION_MESSAGE
                );

                cargarClientes();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "No fue posible modificar el cliente.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        // EVENTO CANCELAR

        btnCancelar.addActionListener(e -> {
            cargarClientes();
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
    // DESACTIVAR CLIENTE
    // =====================================================

    private void desactivarCliente(Cliente cliente) {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de que desea desactivar al cliente "
                        + cliente.getNombre() + " "
                        + cliente.getApellido() + "?\n\n"
                        + "Sus datos, contratos y facturas permanecerán "
                        + "almacenados en el sistema.",
                "Confirmar desactivación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        boolean desactivado = altice.desactivarCliente(
                cliente.getCodigo()
        );

        if (desactivado) {

            JOptionPane.showMessageDialog(
                    this,
                    "El cliente fue desactivado correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarClientes();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible desactivar el cliente.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =====================================================
    // REACTIVAR CLIENTE
    // =====================================================

    private void reactivarCliente(Cliente cliente) {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea reactivar al cliente "
                        + cliente.getNombre() + " "
                        + cliente.getApellido() + "?",
                "Confirmar reactivación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        boolean activado = altice.activarCliente(
                cliente.getCodigo()
        );

        if (activado) {

            JOptionPane.showMessageDialog(
                    this,
                    "El cliente fue reactivado correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarClientes();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible reactivar el cliente.",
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

