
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
import logico.Servicio;

public class PanelGestionServicio extends JPanel {

    private static final long serialVersionUID = 1L;

    // =====================================================
    // PALETA DE COLORES
    // =====================================================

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

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public PanelGestionServicio() {

        altice = Altice.getInstancia();

        setPreferredSize(new Dimension(1476, 710));
        setMinimumSize(new Dimension(1050, 650));

        setLayout(new BorderLayout(0, 14));
        setBackground(FONDO);

        setBorder(new EmptyBorder(15, 20, 15, 20));

        construirInterfaz();

        cargarServicios();
    }

    // =====================================================
    // CONSTRUIR INTERFAZ PRINCIPAL
    // =====================================================

    private void construirInterfaz() {

        // ENCABEZADO

        JPanel panelTitulo = new JPanel(null);

        panelTitulo.setPreferredSize(new Dimension(0, 75));
        panelTitulo.setBackground(AZUL_OSCURO);

        JLabel lblTitulo = new JLabel("GESTIÓN DE SERVICIOS");

        lblTitulo.setBounds(30, 12, 500, 32);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        lblTitulo.setForeground(BLANCO);

        panelTitulo.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel(
                "Consulta, modifica y administra los servicios registrados"
        );

        lblSubtitulo.setBounds(32, 45, 700, 20);
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSubtitulo.setForeground(new Color(210, 225, 245));

        panelTitulo.add(lblSubtitulo);

        add(panelTitulo, BorderLayout.NORTH);

        // CONTENEDOR CENTRAL

        JPanel panelContenido = new JPanel(new BorderLayout(0, 14));

        panelContenido.setOpaque(false);

        add(panelContenido, BorderLayout.CENTER);

        // PANEL DE BÚSQUEDA

        JPanel panelBusqueda = new JPanel(new BorderLayout(0, 8));

        panelBusqueda.setBackground(BLANCO);

        panelBusqueda.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDE, 1, true),
                        new EmptyBorder(10, 16, 12, 16)
                )
        );

        panelBusqueda.setPreferredSize(new Dimension(0, 88));

        panelContenido.add(panelBusqueda, BorderLayout.NORTH);

        JLabel lblBuscar = new JLabel("Buscar servicio");

        lblBuscar.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblBuscar.setForeground(AZUL_OSCURO);

        panelBusqueda.add(lblBuscar, BorderLayout.NORTH);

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

        txtBuscar.setToolTipText(
                "Buscar por código, nombre, descripción o precio"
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

        btnLimpiar.setPreferredSize(new Dimension(165, 32));

        GridBagConstraints gbcLimpiar = new GridBagConstraints();

        gbcLimpiar.gridx = 0;
        gbcLimpiar.gridy = 0;
        gbcLimpiar.insets = new Insets(0, 0, 0, 10);

        panelAccionesBusqueda.add(btnLimpiar, gbcLimpiar);

        lblCantidad = new JLabel("Resultados: 0");

        lblCantidad.setFont(
                new Font("SansSerif", Font.BOLD, 11)
        );

        lblCantidad.setForeground(GRIS);

        lblCantidad.setHorizontalAlignment(SwingConstants.RIGHT);

        GridBagConstraints gbcCantidad = new GridBagConstraints();

        gbcCantidad.gridx = 1;
        gbcCantidad.gridy = 0;

        panelAccionesBusqueda.add(lblCantidad, gbcCantidad);

        panelControlesBusqueda.add(
                panelAccionesBusqueda,
                BorderLayout.EAST
        );

        // EVENTO LIMPIAR

        btnLimpiar.addActionListener(e -> {
            txtBuscar.setText("");
            txtBuscar.requestFocus();
        });

        // PANEL DEL LISTADO

        JPanel panelListado = new JPanel(
                new BorderLayout(0, 8)
        );

        panelListado.setBackground(BLANCO);
        panelListado.setBorder(new LineBorder(BORDE, 1, true));

        panelContenido.add(
                panelListado,
                BorderLayout.CENTER
        );

        JLabel lblListado = new JLabel("  Servicios registrados");

        lblListado.setPreferredSize(new Dimension(0, 42));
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
        panelTarjetas.setBorder(new EmptyBorder(10, 12, 10, 12));

        // ÚNICO SCROLL: TARJETAS

        JScrollPane scrollPane = new JScrollPane(panelTarjetas);

        scrollPane.setBorder(null);

        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS
        );

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        scrollPane.getViewport().setBackground(FONDO);

        panelListado.add(scrollPane, BorderLayout.CENTER);

        // BÚSQUEDA DINÁMICA

        txtBuscar.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        cargarServicios();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        cargarServicios();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        cargarServicios();
                    }
                }
        );
    }

    // =====================================================
    // CARGAR SERVICIOS
    // =====================================================

    private void cargarServicios() {

        panelTarjetas.removeAll();

        ArrayList<Servicio> servicios = altice.obtenerServicios();

        String busqueda = txtBuscar.getText()
                .trim()
                .toLowerCase();

        int encontrados = 0;

        for (Servicio servicio : servicios) {

            if (coincideBusqueda(servicio, busqueda)) {

                JPanel tarjeta = crearTarjetaServicio(servicio);

                tarjeta.setAlignmentX(LEFT_ALIGNMENT);

                panelTarjetas.add(tarjeta);
                panelTarjetas.add(Box.createVerticalStrut(10));

                encontrados++;
            }
        }

        lblCantidad.setText("Resultados: " + encontrados);

        if (encontrados == 0) {

            JLabel lblVacio = new JLabel(
                    busqueda.isEmpty()
                            ? "No hay servicios registrados."
                            : "No se encontraron servicios con esa búsqueda."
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
    // FILTRAR SERVICIOS
    // =====================================================

    private boolean coincideBusqueda(
            Servicio servicio,
            String busqueda
    ) {

        if (busqueda.isEmpty()) {
            return true;
        }

        return contiene(servicio.getCodigo(), busqueda)
                || contiene(servicio.getNombre(), busqueda)
                || contiene(servicio.getDescripcion(), busqueda)
                || contiene(String.valueOf(servicio.getPrecio()), busqueda);
    }

    private boolean contiene(String valor, String busqueda) {

        if (valor == null) {
            return false;
        }

        return valor.toLowerCase().contains(busqueda);
    }

    // =====================================================
    // CREAR TARJETA DE SERVICIO
    // =====================================================

    private JPanel crearTarjetaServicio(Servicio servicio) {

        JPanel tarjeta = new JPanel(new BorderLayout(15, 5));

        tarjeta.setBackground(BLANCO);

        tarjeta.setPreferredSize(new Dimension(950, 160));
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        tarjeta.setMinimumSize(new Dimension(700, 160));

        tarjeta.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDE, 1, true),
                        new EmptyBorder(12, 15, 12, 15)
                )
        );

        // INFORMACIÓN DEL SERVICIO

        JPanel panelInformacion = new JPanel(
                new BorderLayout(5, 8)
        );

        panelInformacion.setBackground(BLANCO);

        // ENCABEZADO DE LA TARJETA

        JPanel panelSuperior = new JPanel(new BorderLayout());

        panelSuperior.setBackground(BLANCO);

        JLabel lblNombre = new JLabel(servicio.getNombre());

        lblNombre.setFont(
                new Font("SansSerif", Font.BOLD, 17)
        );

        lblNombre.setForeground(AZUL_OSCURO);

        panelSuperior.add(lblNombre, BorderLayout.WEST);

        // ESTADO

        JLabel lblEstado = new JLabel(
                servicio.isEstado() ? " ACTIVO " : " INACTIVO "
        );

        lblEstado.setFont(
                new Font("SansSerif", Font.BOLD, 11)
        );

        lblEstado.setOpaque(true);

        lblEstado.setBorder(
                new EmptyBorder(5, 9, 5, 9)
        );

        if (servicio.isEstado()) {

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

        JPanel panelDatos = new JPanel(
                new GridLayout(2, 2, 15, 5)
        );

        panelDatos.setBackground(BLANCO);

        agregarDato(
                panelDatos,
                "Código: ",
                servicio.getCodigo()
        );

        agregarDato(
                panelDatos,
                "Precio: ",
                String.format("RD$ %.2f", servicio.getPrecio())
        );

        agregarDato(
                panelDatos,
                "Descripción: ",
                servicio.getDescripcion()
        );

        agregarDato(
                panelDatos,
                "Estado: ",
                servicio.isEstado() ? "Disponible" : "No disponible"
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

        // MODIFICAR

        JButton btnModificar = new JButton("Modificar");

        configurarBotonPrincipal(btnModificar);

        btnModificar.setPreferredSize(new Dimension(125, 35));
        btnModificar.setMaximumSize(new Dimension(125, 35));

        btnModificar.addActionListener(e -> {
            mostrarEdicion(tarjeta, servicio);
        });

        panelBotones.add(btnModificar);

        panelBotones.add(Box.createVerticalStrut(8));

        // ACTIVAR / DESACTIVAR

        JButton btnEstado;

        if (servicio.isEstado()) {

            btnEstado = new JButton("Desactivar");

            configurarBotonPeligro(btnEstado);

            btnEstado.addActionListener(e -> {
                desactivarServicio(servicio);
            });

        } else {

            btnEstado = new JButton("Reactivar");

            configurarBotonExito(btnEstado);

            btnEstado.addActionListener(e -> {
                reactivarServicio(servicio);
            });
        }

        btnEstado.setPreferredSize(new Dimension(125, 35));
        btnEstado.setMaximumSize(new Dimension(125, 35));

        panelBotones.add(btnEstado);

        panelBotones.add(Box.createVerticalStrut(8));

        // ELIMINAR

        JButton btnEliminar = new JButton("Eliminar");

        configurarBotonPeligro(btnEliminar);

        btnEliminar.setPreferredSize(new Dimension(125, 35));
        btnEliminar.setMaximumSize(new Dimension(125, 35));

        btnEliminar.addActionListener(e -> {
            eliminarServicio(servicio);
        });

        panelBotones.add(btnEliminar);

        tarjeta.add(panelBotones, BorderLayout.EAST);

        return tarjeta;
    }

    // =====================================================
    // MODIFICAR SERVICIO EN LA MISMA TARJETA
    // =====================================================

    private void mostrarEdicion(
            JPanel tarjeta,
            Servicio servicio
    ) {

        tarjeta.removeAll();

        tarjeta.setLayout(new BorderLayout(10, 10));

        tarjeta.setPreferredSize(new Dimension(950, 230));
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));
        tarjeta.setMinimumSize(new Dimension(700, 230));

        tarjeta.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(AZUL, 1, true),
                        new EmptyBorder(12, 15, 12, 15)
                )
        );

        // ENCABEZADO DE EDICIÓN

        JLabel lblTitulo = new JLabel(
                "Modificar servicio: " + servicio.getCodigo()
        );

        lblTitulo.setFont(
                new Font("SansSerif", Font.BOLD, 16)
        );

        lblTitulo.setForeground(AZUL_OSCURO);

        tarjeta.add(lblTitulo, BorderLayout.NORTH);

        // CAMPOS DE EDICIÓN

        JPanel panelCampos = new JPanel(
                new GridLayout(3, 2, 12, 10)
        );

        panelCampos.setBackground(BLANCO);

        JTextField txtNombre = crearCampoEdicion(
                panelCampos,
                "Nombre:",
                servicio.getNombre()
        );

        JTextField txtDescripcion = crearCampoEdicion(
                panelCampos,
                "Descripción:",
                servicio.getDescripcion()
        );

        JTextField txtPrecio = crearCampoEdicion(
                panelCampos,
                "Precio:",
                String.valueOf(servicio.getPrecio())
        );

        tarjeta.add(panelCampos, BorderLayout.CENTER);

        // BOTONES

        JPanel panelAcciones = new JPanel();

        panelAcciones.setBackground(BLANCO);

        JButton btnGuardar = new JButton("Guardar cambios");

        configurarBotonPrincipal(btnGuardar);

        JButton btnCancelar = new JButton("Cancelar");

        configurarBotonSecundario(btnCancelar);

        panelAcciones.add(btnGuardar);
        panelAcciones.add(btnCancelar);

        tarjeta.add(panelAcciones, BorderLayout.SOUTH);

        // GUARDAR CAMBIOS

        btnGuardar.addActionListener(e -> {

            String nombre = txtNombre.getText().trim();
            String descripcion = txtDescripcion.getText().trim();
            String precioTexto = txtPrecio.getText().trim();

            if (nombre.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "El nombre del servicio es obligatorio.",
                        "Validación",
                        JOptionPane.WARNING_MESSAGE
                );

                txtNombre.requestFocus();
                return;
            }

            float precio;

            try {

                precio = Float.parseFloat(precioTexto);

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "El precio debe ser un número válido.",
                        "Validación",
                        JOptionPane.WARNING_MESSAGE
                );

                txtPrecio.requestFocus();
                return;
            }

            if (precio < 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "El precio no puede ser negativo.",
                        "Validación",
                        JOptionPane.WARNING_MESSAGE
                );

                txtPrecio.requestFocus();
                return;
            }

            boolean modificado = altice.modificarServicio(
                    servicio.getCodigo(),
                    nombre,
                    descripcion,
                    precio
            );

            if (modificado) {

                JOptionPane.showMessageDialog(
                        this,
                        "El servicio fue modificado correctamente.",
                        "Operación exitosa",
                        JOptionPane.INFORMATION_MESSAGE
                );

                cargarServicios();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "No fue posible modificar el servicio.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        // CANCELAR EDICIÓN

        btnCancelar.addActionListener(e -> {
            cargarServicios();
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
            String valor
    ) {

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
    // DESACTIVAR SERVICIO
    // =====================================================

    private void desactivarServicio(Servicio servicio) {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de que desea desactivar el servicio "
                        + servicio.getNombre()
                        + "?\n\n"
                        + "El servicio permanecerá almacenado "
                        + "y podrá reactivarse posteriormente.",
                "Confirmar desactivación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        boolean desactivado = altice.desactivarServicio(
                servicio.getCodigo()
        );

        if (desactivado) {

            JOptionPane.showMessageDialog(
                    this,
                    "El servicio fue desactivado correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarServicios();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible desactivar el servicio.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =====================================================
    // REACTIVAR SERVICIO
    // =====================================================

    private void reactivarServicio(Servicio servicio) {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea reactivar el servicio "
                        + servicio.getNombre()
                        + "?",
                "Confirmar reactivación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        boolean activado = altice.activarServicio(
                servicio.getCodigo()
        );

        if (activado) {

            JOptionPane.showMessageDialog(
                    this,
                    "El servicio fue reactivado correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarServicios();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible reactivar el servicio.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =====================================================
    // ELIMINAR SERVICIO
    // =====================================================

    private void eliminarServicio(Servicio servicio) {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de que desea eliminar el servicio "
                        + servicio.getNombre()
                        + "?\n\n"
                        + "Esta operación eliminará permanentemente "
                        + "el servicio del sistema.",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        boolean eliminado = altice.eliminarServicio(
                servicio.getCodigo()
        );

        if (eliminado) {

            JOptionPane.showMessageDialog(
                    this,
                    "El servicio fue eliminado correctamente.",
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarServicios();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se puede eliminar este servicio porque "
                            + "está asociado a uno o más planes.\n\n"
                            + "Puede inactivarlo en su lugar.",
                    "Servicio en uso",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // =====================================================
    // AGREGAR DATOS A LA TARJETA
    // =====================================================

    private void agregarDato(
            JPanel panel,
            String etiqueta,
            String valor
    ) {

        JLabel lblDato = new JLabel(
                "<html><b>"
                        + etiqueta
                        + "</b>"
                        + (valor != null && !valor.isBlank()
                                ? valor
                                : "Sin información")
                        + "</html>"
        );

        lblDato.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        lblDato.setForeground(TEXTO);

        panel.add(lblDato);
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
                new Insets(4, 10, 4, 10)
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
