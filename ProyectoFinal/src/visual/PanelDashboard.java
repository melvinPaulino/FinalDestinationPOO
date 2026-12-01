package visual;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import logico.Administrativo;
import logico.Altice;
import logico.Cliente;
import logico.Comercial;
import logico.Contrato;
import logico.Empleado;
import logico.Factura;
import logico.Persona;
import logico.Plan;
import logico.Trabajador;

/** Inicio del sistema: indicadores y gráficos con refresco periódico en segundo plano. */
public class PanelDashboard extends JPanel {

	private static final long serialVersionUID = 1L;
	private static final int[] SEGUNDOS = { 5, 10, 30, 60 };
	private static final Locale LOCALE = Locale.forLanguageTag("es-DO");

	private final TarjetaIndicador tarjClientes = new TarjetaIndicador("Clientes activos", Estilo.AZUL);
	private final TarjetaIndicador tarjEmpleados = new TarjetaIndicador("Personal activo", Estilo.MORADO);
	private final TarjetaIndicador tarjContratos = new TarjetaIndicador("Contratos activos", Estilo.VERDE);
	private final TarjetaIndicador tarjPendientes = new TarjetaIndicador("Facturas pendientes", Estilo.NARANJA);
	private final TarjetaIndicador tarjDeuda = new TarjetaIndicador("Deuda por cobrar", Estilo.ROJO);
	private final TarjetaIndicador tarjMes = new TarjetaIndicador("Facturado este mes", Estilo.AZUL_OSCURO);

	private final GraficoBarras grafPersonas = new GraficoBarras("Personal por tipo", false, null);
	private final GraficoPastel grafContratos = new GraficoPastel("Contratos por estado", false);
	private final GraficoPastel grafFacturas = new GraficoPastel("Facturas por estado", true);
	private final GraficoBarras grafPlanes = new GraficoBarras("Contratos por plan", true, null);
	private final GraficoBarras grafMeses = new GraficoBarras("Facturado por mes (RD$)", false, Estilo.AZUL);

	private final JLabel lblActualizado = new JLabel("Última actualización: -");
	private final JLabel lblFrecuencia = new JLabel("Actualización automática: cada 10 segundos");
	private final JLabel lblEstado = new JLabel("Preparando resumen…");
	private final JComboBox<String> cmbIntervalo = new JComboBox<>(
			new String[] { "Cada 5 segundos", "Cada 10 segundos", "Cada 30 segundos", "Cada minuto" });
	private final AtomicBoolean calculando = new AtomicBoolean(false);

	private ScheduledExecutorService hiloActualizacion;
	private ScheduledFuture<?> tareaPeriodica;
	private int actualizaciones;

	public PanelDashboard() {
		setLayout(new BorderLayout(0, 14));
		setBackground(Estilo.FONDO);
		setBorder(new EmptyBorder(20, 24, 16, 24));
		construirInterfaz();
		iniciar();
	}

	private void construirInterfaz() {
		JPanel titulo = new JPanel();
		titulo.setOpaque(false);
		titulo.setLayout(new javax.swing.BoxLayout(titulo, javax.swing.BoxLayout.Y_AXIS));
		JLabel lblTitulo = new JLabel("Resumen general");
		lblTitulo.setFont(Estilo.fuente(Font.BOLD, 24));
		lblTitulo.setForeground(Estilo.TEXTO);
		JLabel lblSub = new JLabel("Actividad de clientes, personal, contratos y facturación.");
		lblSub.setFont(Estilo.fuente(Font.PLAIN, 13));
		lblSub.setForeground(Estilo.GRIS);
		titulo.add(lblTitulo);
		titulo.add(lblSub);
		add(titulo, BorderLayout.NORTH);

		JPanel cuerpo = new JPanel(new GridBagLayout());
		cuerpo.setOpaque(false);
		GridBagConstraints c = new GridBagConstraints();
		c.fill = GridBagConstraints.BOTH;
		TarjetaIndicador[] tarjetas = { tarjClientes, tarjEmpleados, tarjContratos, tarjPendientes, tarjDeuda, tarjMes };
		for (int i = 0; i < tarjetas.length; i++) {
			c.gridx = i;
			c.gridy = 0;
			c.weightx = 1;
			c.weighty = 0;
			c.insets = new Insets(0, 0, 14, i == tarjetas.length - 1 ? 0 : 14);
			cuerpo.add(tarjetas[i], c);
		}
		agregarGrafico(cuerpo, grafPersonas, 0, 1, 2);
		agregarGrafico(cuerpo, grafContratos, 2, 1, 2);
		agregarGrafico(cuerpo, grafFacturas, 4, 1, 2);
		agregarGrafico(cuerpo, grafPlanes, 0, 2, 3);
		agregarGrafico(cuerpo, grafMeses, 3, 2, 3);
		add(cuerpo, BorderLayout.CENTER);

		for (JLabel etiqueta : new JLabel[] { lblActualizado, lblFrecuencia, lblEstado }) {
			etiqueta.setFont(Estilo.fuente(Font.PLAIN, 12));
			etiqueta.setForeground(Estilo.GRIS);
		}
		cmbIntervalo.setSelectedIndex(1);
		cmbIntervalo.addActionListener(e -> {
			actualizarFrecuencia();
			programarActualizaciones();
		});
		BotonRedondeado btnAhora = Estilo.boton("Actualizar ahora", Estilo.TipoBoton.SECUNDARIO);
		btnAhora.addActionListener(e -> solicitarActualizacion("manual"));

		JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
		izquierda.setOpaque(false);
		izquierda.add(lblActualizado);
		izquierda.add(lblFrecuencia);
		izquierda.add(lblEstado);
		JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		derecha.setOpaque(false);
		derecha.add(cmbIntervalo);
		derecha.add(btnAhora);
		JPanel pie = new JPanel(new BorderLayout());
		pie.setOpaque(false);
		pie.add(izquierda, BorderLayout.WEST);
		pie.add(derecha, BorderLayout.EAST);
		add(pie, BorderLayout.SOUTH);
		actualizarFrecuencia();
	}

	private static void agregarGrafico(JPanel cuerpo, GraficoBase grafico, int x, int y, int ancho) {
		GridBagConstraints c = new GridBagConstraints();
		c.gridx = x;
		c.gridy = y;
		c.gridwidth = ancho;
		c.weightx = ancho;
		c.weighty = 1;
		c.fill = GridBagConstraints.BOTH;
		c.insets = new Insets(0, 0, 14, x + ancho >= 6 ? 0 : 14);
		grafico.setPreferredSize(new Dimension(300, 230));
		cuerpo.add(grafico, c);
	}

	/** Inicia el hilo periódico; llamar de nuevo fuerza una actualización al volver al inicio. */
	public synchronized void iniciar() {
		if (hiloActualizacion == null || hiloActualizacion.isShutdown()) {
			hiloActualizacion = Executors.newSingleThreadScheduledExecutor(r -> {
				Thread hilo = new Thread(r, "Hilo-ActualizacionDashboard");
				hilo.setDaemon(true);
				return hilo;
			});
			programarActualizaciones();
		}
		solicitarActualizacion("al abrir");
	}

	public synchronized void detener() {
		if (tareaPeriodica != null) {
			tareaPeriodica.cancel(true);
			tareaPeriodica = null;
		}
		if (hiloActualizacion != null) {
			hiloActualizacion.shutdownNow();
			hiloActualizacion = null;
		}
	}

	private synchronized void programarActualizaciones() {
		if (hiloActualizacion == null || hiloActualizacion.isShutdown()) {
			return;
		}
		if (tareaPeriodica != null) {
			tareaPeriodica.cancel(false);
		}
		long intervalo = SEGUNDOS[cmbIntervalo.getSelectedIndex()];
		tareaPeriodica = hiloActualizacion.scheduleWithFixedDelay(
				() -> solicitarActualizacion("automática"), intervalo, intervalo, TimeUnit.SECONDS);
	}

	private void actualizarFrecuencia() {
		lblFrecuencia.setText("Actualización automática: " + SEGUNDOS[cmbIntervalo.getSelectedIndex()] + " s");
	}

	private void solicitarActualizacion(String origen) {
		ScheduledExecutorService executor = hiloActualizacion;
		if (executor == null || executor.isShutdown() || !calculando.compareAndSet(false, true)) {
			return;
		}
		executor.execute(() -> {
			try {
				Resumen resumen = calcularResumen();
				SwingUtilities.invokeLater(() -> {
					try {
						aplicarResumen(resumen, origen);
					} finally {
						calculando.set(false);
					}
				});
			} catch (RuntimeException e) {
				SwingUtilities.invokeLater(() -> {
					lblEstado.setText("No se pudo actualizar: " + e.getMessage());
					calculando.set(false);
				});
			}
		});
	}

	private Resumen calcularResumen() {
		Altice altice = Altice.getInstancia();
		Date ahora = new Date();
		Resumen r = new Resumen();

		LinkedHashMap<String, Double> personal = mapa("Trabajadores", "Comerciales", "Administrativos");
		LinkedHashMap<String, Double> estadosContrato = mapa("Activos", "Suspendidos", "Cancelados");
		LinkedHashMap<String, Double> estadosFactura = mapa("Pendientes", "Vencidas", "Pagadas", "Anuladas");
		LinkedHashMap<String, Double> contratosPorPlan = new LinkedHashMap<>();
		LinkedHashMap<String, Double> facturadoPorMes = crearMeses(ahora);

		for (Persona p : altice.getLasPersonas()) {
			if (p instanceof Cliente) {
				Cliente cliente = (Cliente) p;
				if (cliente.isActivo()) {
					r.clientesActivos++;
				}
				r.deuda += altice.calcularDeudaConRecargo(cliente);
			} else if (p instanceof Empleado) {
				Empleado empleado = (Empleado) p;
				if (empleado.isActivo()) {
					r.empleadosActivos++;
				}
				if (empleado instanceof Trabajador) {
					incrementar(personal, "Trabajadores");
				} else if (empleado instanceof Comercial) {
					incrementar(personal, "Comerciales");
				} else if (empleado instanceof Administrativo) {
					incrementar(personal, "Administrativos");
				}
			}
		}

		for (Contrato contrato : altice.obtenerContratos()) {
			if (contrato.estaActivo()) {
				incrementar(estadosContrato, "Activos");
				r.contratosActivos++;
			} else if (contrato.estaSuspendido()) {
				incrementar(estadosContrato, "Suspendidos");
			} else if (contrato.estaCancelado()) {
				incrementar(estadosContrato, "Cancelados");
			}
			Plan plan = contrato.getPlan();
			if (plan != null) {
				incrementar(contratosPorPlan, plan.getNombre());
			}
		}

		Calendar mesActual = Calendar.getInstance();
		for (Factura factura : altice.obtenerFacturas()) {
			if (factura.isAnulada()) {
				incrementar(estadosFactura, "Anuladas");
			} else if (factura.isPagada()) {
				incrementar(estadosFactura, "Pagadas");
			} else if (factura.getFechaVencimiento() != null && factura.getFechaVencimiento().before(ahora)) {
				incrementar(estadosFactura, "Vencidas");
			} else {
				incrementar(estadosFactura, "Pendientes");
			}
			Date fechaFactura = factura.getFecha();
			if (fechaFactura != null) {
				Calendar fecha = Calendar.getInstance();
				fecha.setTime(fechaFactura);
				String claveMes = claveMes(fecha);
				if (facturadoPorMes.containsKey(claveMes)) {
					facturadoPorMes.put(claveMes, facturadoPorMes.get(claveMes) + factura.getTotal());
				}
				if (fecha.get(Calendar.YEAR) == mesActual.get(Calendar.YEAR)
						&& fecha.get(Calendar.MONTH) == mesActual.get(Calendar.MONTH)) {
					r.facturadoEsteMes += factura.getTotal();
				}
			}
		}

		r.facturasPendientes = altice.obtenerFacturasPendientes().size();
		r.personal = personal;
		r.estadosContrato = estadosContrato;
		r.estadosFactura = estadosFactura;
		r.contratosPorPlan = contratosPorPlan;
		r.facturadoPorMes = facturadoPorMes;
		r.fecha = ahora;
		return r;
	}

	private static LinkedHashMap<String, Double> mapa(String... claves) {
		LinkedHashMap<String, Double> valores = new LinkedHashMap<>();
		for (String clave : claves) {
			valores.put(clave, 0.0);
		}
		return valores;
	}

	private static void incrementar(Map<String, Double> valores, String clave) {
		valores.put(clave, valores.getOrDefault(clave, 0.0) + 1.0);
	}

	private static LinkedHashMap<String, Double> crearMeses(Date fecha) {
		LinkedHashMap<String, Double> meses = new LinkedHashMap<>();
		Calendar mes = Calendar.getInstance();
		mes.setTime(fecha);
		mes.set(Calendar.DAY_OF_MONTH, 1);
		mes.set(Calendar.HOUR_OF_DAY, 0);
		mes.set(Calendar.MINUTE, 0);
		mes.set(Calendar.SECOND, 0);
		mes.set(Calendar.MILLISECOND, 0);
		mes.add(Calendar.MONTH, -5);
		for (int i = 0; i < 6; i++) {
			meses.put(claveMes(mes), 0.0);
			mes.add(Calendar.MONTH, 1);
		}
		return meses;
	}

	private static String claveMes(Calendar fecha) {
		return new SimpleDateFormat("MMM yy", LOCALE).format(fecha.getTime());
	}

	private void aplicarResumen(Resumen r, String origen) {
		tarjClientes.setValor(String.valueOf(r.clientesActivos));
		tarjEmpleados.setValor(String.valueOf(r.empleadosActivos));
		tarjContratos.setValor(String.valueOf(r.contratosActivos));
		tarjPendientes.setValor(String.valueOf(r.facturasPendientes));
		tarjDeuda.setValor(Estilo.dinero(r.deuda));
		tarjMes.setValor(Estilo.dinero(r.facturadoEsteMes));
		grafPersonas.setDatos(r.personal);
		grafContratos.setDatos(r.estadosContrato);
		grafFacturas.setDatos(r.estadosFactura);
		grafPlanes.setDatos(r.contratosPorPlan);
		grafMeses.setFormatoMoneda(true);
		grafMeses.setDatos(r.facturadoPorMes);
		lblActualizado.setText("Última actualización: " + new SimpleDateFormat("HH:mm:ss").format(r.fecha));
		lblEstado.setText("Origen: " + origen);
		actualizaciones++;
	}

	int getActualizaciones() {
		return actualizaciones;
	}

	private static final class Resumen {
		int clientesActivos;
		int empleadosActivos;
		int contratosActivos;
		int facturasPendientes;
		float deuda;
		float facturadoEsteMes;
		Date fecha;
		LinkedHashMap<String, Double> personal;
		LinkedHashMap<String, Double> estadosContrato;
		LinkedHashMap<String, Double> estadosFactura;
		LinkedHashMap<String, Double> contratosPorPlan;
		LinkedHashMap<String, Double> facturadoPorMes;
	}
}
