package visual;

import java.awt.Font;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingUtilities;
import hilos.HilosFacturacion;
import logico.Altice;
import logico.Contrato;
import logico.Factura;

// Facturacion: facturar, consultar por estado o periodo, registrar pagos, modificar y anular.
// La facturacion masiva se hace en un hilo (HilosFacturacion) para no congelar la pantalla.
public class PanelFacturas extends PanelCrud {

	private static final long serialVersionUID = 1L;
	private static final String SEPARADOR = " · ";

	private final JComboBox<String> cmbEstado = new JComboBox<>(
			new String[] { "Todas", "Pendientes", "Vencidas", "Pagadas", "Anuladas" });
	private final JCheckBox chkPeriodo = new JCheckBox("Período:");
	private final JSpinner spnDesde = crearSpinner(primerDiaDelMes());
	private final JSpinner spnHasta = crearSpinner(new Date());

	public PanelFacturas() {
		super("Facturación", "Facturas de los clientes: emisión, pagos, vencimientos y anulaciones.",
				new String[] { "Código", "Cliente", "Contratos", "Emisión", "Período facturado", "Vence", "Subtotal",
						"Descuento", "ITBIS", "Total", "Recargo mora", "Estado" },
				true);

		JLabel lbl = new JLabel("Estado:");
		lbl.setFont(Estilo.fuente(Font.PLAIN, 13));
		lbl.setForeground(Estilo.GRIS);
		zonaFiltros.add(lbl);
		zonaFiltros.add(cmbEstado);
		chkPeriodo.setOpaque(false);
		chkPeriodo.setFont(Estilo.fuente(Font.PLAIN, 13));
		chkPeriodo.setForeground(Estilo.GRIS);
		zonaFiltros.add(chkPeriodo);
		zonaFiltros.add(spnDesde);
		zonaFiltros.add(new JLabel("a"));
		zonaFiltros.add(spnHasta);
		spnDesde.setEnabled(false);
		spnHasta.setEnabled(false);

		cmbEstado.addActionListener(e -> recargar());
		chkPeriodo.addActionListener(e -> {
			spnDesde.setEnabled(chkPeriodo.isSelected());
			spnHasta.setEnabled(chkPeriodo.isSelected());
			recargar();
		});
		spnDesde.addChangeListener(e -> recargar());
		spnHasta.addChangeListener(e -> recargar());

		agregarAccion("Facturar contrato", Estilo.TipoBoton.PRIMARIO, false, true, this::facturarContrato);
		agregarAccion("Facturación del día", Estilo.TipoBoton.SECUNDARIO, false, true, this::facturacionDelDia);
		agregarAccion("Registrar pago", Estilo.TipoBoton.SECUNDARIO, true, true, this::registrarPago);
		agregarAccion("Modificar", Estilo.TipoBoton.SECUNDARIO, true, true, this::modificar);
		agregarAccion("Anular", Estilo.TipoBoton.PELIGRO, true, true, this::anular);
		agregarAccion("Verificar morosidad", Estilo.TipoBoton.SECUNDARIO, false, true, this::verificarMorosidad);
		recargar();
	}

	public PanelFacturas(String estadoInicial, boolean aplicarPeriodo) {
		this();
		if (estadoInicial != null) {
			cmbEstado.setSelectedItem(estadoInicial);
		}
		if (aplicarPeriodo && !chkPeriodo.isSelected()) {
			chkPeriodo.setSelected(true);
			spnDesde.setEnabled(true);
			spnHasta.setEnabled(true);
			recargar();
		}
	}

	private static JSpinner crearSpinner(Date inicial) {
		JSpinner spinner = new JSpinner(new SpinnerDateModel(inicial, null, null, Calendar.DAY_OF_MONTH));
		spinner.setEditor(new JSpinner.DateEditor(spinner, "dd/MM/yyyy"));
		spinner.setFont(Estilo.fuente(Font.PLAIN, 13));
		return spinner;
	}

	private static Date primerDiaDelMes() {
		Calendar c = Calendar.getInstance();
		c.set(Calendar.DAY_OF_MONTH, 1);
		return c.getTime();
	}

	private static Date inicioDelDia(Date fecha) {
		Calendar c = Calendar.getInstance();
		c.setTime(fecha);
		c.set(Calendar.HOUR_OF_DAY, 0);
		c.set(Calendar.MINUTE, 0);
		c.set(Calendar.SECOND, 0);
		c.set(Calendar.MILLISECOND, 0);
		return c.getTime();
	}

	private static Date finDelDia(Date fecha) {
		Calendar c = Calendar.getInstance();
		c.setTime(inicioDelDia(fecha));
		c.add(Calendar.DAY_OF_MONTH, 1);
		c.add(Calendar.MILLISECOND, -1);
		return c.getTime();
	}

	private static String estadoDe(Factura f) {
		if (f.isAnulada()) {
			return "Anulada";
		}
		if (f.isPagada()) {
			return "Pagada";
		}
		return f.getFechaVencimiento() != null && f.getFechaVencimiento().before(new Date()) ? "Vencida" : "Pendiente";
	}

	@Override
	protected ArrayList<Object[]> cargarFilas() {
		ArrayList<Object[]> filas = new ArrayList<>();
		Altice altice = Altice.getInstancia();
		String filtro = (String) cmbEstado.getSelectedItem();

		ArrayList<Factura> facturas = chkPeriodo.isSelected()
				? altice.obtenerFacturasPorPeriodo(inicioDelDia((Date) spnDesde.getValue()),
						finDelDia((Date) spnHasta.getValue()))
				: altice.obtenerFacturas();

		for (Factura f : facturas) {
			String estado = estadoDe(f);
			if (!"Todas".equals(filtro) && !(filtro.equals(estado + "s") || filtro.equals(estado.replace("Pendiente", "Pendientes")))) {
				continue;
			}

			StringBuilder contratos = new StringBuilder();
			for (Contrato c : f.getContratos()) {
				contratos.append(contratos.length() > 0 ? ", " : "").append(c.getIdContrato());
			}

			filas.add(new Object[] { f.getCodigo(), f.getCliente().getNombre() + " " + f.getCliente().getApellido(),
					contratos.toString(), Estilo.fecha(f.getFecha()),
					Estilo.fecha(f.getPeriodoInicio()) + " - " + Estilo.fecha(f.getPeriodoFin()),
					Estilo.fecha(f.getFechaVencimiento()), Estilo.dinero(f.getSubtotal()), Estilo.dinero(f.getDescuento()),
					Estilo.dinero(f.getItbis()), Estilo.dinero(f.getTotal()),
					Estilo.dinero(f.getRecargoActual(new Date())), estado });
		}
		return filas;
	}

	@Override
	protected String textoDetalle(String codigo) {
		Factura f = Altice.getInstancia().buscarFactura(codigo);
		if (f == null) {
			return "";
		}

		StringBuilder texto = new StringBuilder();
		texto.append("Factura ").append(f.getCodigo()).append("  -  ").append(f.getCliente().getNombre()).append(" ")
				.append(f.getCliente().getApellido()).append("  (").append(estadoDe(f)).append(")\n");
		texto.append("Subtotal ").append(Estilo.dinero(f.getSubtotal())).append("  -  descuento ")
				.append(Estilo.dinero(f.getDescuento())).append("  +  ITBIS ").append(Estilo.dinero(f.getItbis()))
				.append("  =  TOTAL ").append(Estilo.dinero(f.getTotal())).append("\n");
		float recargo = f.getRecargoActual(new Date());
		if (recargo > 0) {
			texto.append("Recargo por mora ").append(Estilo.dinero(recargo)).append("  =  TOTAL CON RECARGO ")
					.append(Estilo.dinero(f.getTotalConRecargo(new Date()))).append("\n");
		}
		texto.append("Contratos facturados:");
		for (Contrato c : f.getContratos()) {
			texto.append("\n   • ").append(c.getIdContrato()).append(" - ").append(c.getPlan().getNombre()).append("  ")
					.append(Estilo.dinero(c.getCargoFijoMensual()));
		}
		if (f.isPagada()) {
			texto.append("\nPagada el ").append(Estilo.fecha(f.getFechaPago()));
		}
		return texto.toString();
	}

	private void facturarContrato() {
		ArrayList<String> opciones = new ArrayList<>();
		for (Contrato c : Altice.getInstancia().obtenerContratosPorEstado(Contrato.EstadoContrato.ACTIVO)) {
			opciones.add(c.getIdContrato() + SEPARADOR + c.getCliente().getNombre() + " " + c.getCliente().getApellido()
					+ SEPARADOR + c.getPlan().getNombre());
		}
		if (opciones.isEmpty()) {
			info("No hay contratos activos para facturar.");
			return;
		}

		DialogoFormulario d = new DialogoFormulario(ventana(), "Facturar contrato",
				"Se factura el mes que termina en la fecha de proceso.");
		d.combo("contrato", "Contrato", opciones.toArray(new String[0]), opciones.get(0));
		d.texto("fecha", "Fecha de proceso (dd/MM/aaaa) *", Estilo.fecha(new Date()), true, Validador::fecha);
		d.texto("dias", "Días para vencer *", "15", true, v -> Validador.entero(v, 0, 90));

		Map<String, String> v = d.mostrar("Facturar");
		if (v == null) {
			return;
		}

		String id = v.get("contrato").substring(0, v.get("contrato").indexOf(SEPARADOR));
		Factura factura = Altice.getInstancia().facturarContrato(id, Validador.aFecha(v.get("fecha")),
				Integer.parseInt(v.get("dias")));
		if (factura != null) {
			info("Factura " + factura.getCodigo() + " generada por " + Estilo.dinero(factura.getTotal()) + ".");
		} else {
			error("No se pudo facturar. Verifica que el contrato esté activo y que ese período no haya sido facturado ya.");
		}
	}

	// Factura a todos los clientes con corte hoy. Se ejecuta en un hilo y la pantalla se actualiza al terminar.
	private void facturacionDelDia() {
		if (HilosFacturacion.isProcesando()) {
			info("Ya hay una facturación en proceso. Espera a que termine.");
			return;
		}

		DialogoFormulario d = new DialogoFormulario(ventana(), "Facturación del día",
				"Genera las facturas de todos los contratos activos cuyo día de corte es hoy.");
		d.texto("dias", "Días para vencer *", "15", true, v -> Validador.entero(v, 0, 90));
		Map<String, String> v = d.mostrar("Generar");
		if (v == null) {
			return;
		}

		int antes = Altice.getInstancia().obtenerFacturas().size();
		int dias = Integer.parseInt(v.get("dias"));
		boolean iniciado = HilosFacturacion.iniciar(new Date(), dias,
				error -> SwingUtilities.invokeLater(() -> mensajeEstado(
						"Error al facturar: " + error.getMessage())),
				() -> SwingUtilities.invokeLater(() -> {
					recargar();
					int nuevas = Altice.getInstancia().obtenerFacturas().size() - antes;
					info(nuevas > 0 ? "Se generaron " + nuevas + " factura(s) nueva(s)."
							: "No había contratos con corte hoy (o ya estaban facturados).");
				}));
		if (iniciado) {
			mensajeEstado("Generando facturas en segundo plano…");
		} else {
			info("Ya hay una facturación en proceso. Espera a que termine.");
		}
	}

	private void registrarPago() {
		String codigo = claveSeleccionada();
		Factura f = Altice.getInstancia().buscarFactura(codigo);
		if (f == null) {
			return;
		}

		if (confirmar("¿Registrar el pago de la factura " + codigo + " por " + Estilo.dinero(f.getTotalConRecargo(new Date()))
				+ (f.getRecargoActual(new Date()) > 0 ? " (incluye recargo por mora)" : "") + "?")
				&& !Altice.getInstancia().registrarPagoFactura(codigo)) {
			error("Esa factura ya está pagada o anulada.");
		}
	}

	private void modificar() {
		Altice altice = Altice.getInstancia();
		String codigo = claveSeleccionada();
		Factura f = altice.buscarFactura(codigo);
		if (f == null) {
			return;
		}
		if (f.isPagada() || f.isAnulada()) {
			error("Solo se pueden modificar facturas pendientes (no pagadas ni anuladas).");
			return;
		}

		DialogoFormulario d = new DialogoFormulario(ventana(), "Modificar factura", "Factura " + codigo);
		d.texto("vence", "Nueva fecha de vencimiento (dd/MM/aaaa) *", Estilo.fecha(f.getFechaVencimiento()), true,
				Validador::fecha);
		d.texto("descuento", "Descuento (RD$) *", String.valueOf(f.getDescuento()), true,
				v -> Validador.numero(v, 0, f.getSubtotal()));

		Map<String, String> v = d.mostrar("Guardar cambios");
		if (v == null) {
			return;
		}

		if (!altice.modificarFactura(codigo, Validador.aFecha(v.get("vence")), Validador.aFloat(v.get("descuento")))) {
			error("No se pudo modificar. El vencimiento no puede ser anterior a la fecha de emisión.");
		}
	}

	private void anular() {
		String codigo = claveSeleccionada();
		if (confirmar("¿Anular la factura " + codigo + "?\nLas facturas no se borran: quedan anuladas en el historial.")
				&& !Altice.getInstancia().anularFactura(codigo)) {
			error("No se puede anular una factura pagada ni una que ya está anulada.");
		}
	}

	private void verificarMorosidad() {
		Altice altice = Altice.getInstancia();
		if (!confirmar("Se aplicará el recargo por mora a las facturas vencidas y se suspenderán los contratos de los clientes\ncon 3 facturas consecutivas sin pagar.\n¿Continuar?")) {
			return;
		}

		int antes = altice.obtenerContratosPorEstado(Contrato.EstadoContrato.SUSPENDIDO).size();
		altice.aplicarMorosidad(new Date());
		int despues = altice.obtenerContratosPorEstado(Contrato.EstadoContrato.SUSPENDIDO).size();
		info(despues > antes ? (despues - antes) + " contrato(s) suspendido(s) por morosidad."
				: "Ningún cliente cumple las condiciones de morosidad.");
	}

}
