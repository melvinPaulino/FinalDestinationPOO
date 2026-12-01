package logico;

import java.io.Serializable;
import java.util.Date;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

public class Factura implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final float TASA_ITBIS = 0.18f;

	// Recargo por mora (modelo B): este porcentaje se aplica por cada mes (o fraccion
	// de mes) de atraso, sobre el monto sin ITBIS, sin interes compuesto.
	public static final float TASA_RECARGO_MORA_MENSUAL = 0.02f;
	public static final int DIAS_POR_MES_MORA = 30;

	private String codigo;
	private Date fecha;
	private Date fechaVencimiento;
	private Date periodoInicio;
	private Date periodoFin;
	private float subtotal;
	private float descuento;
	private float itbis;
	private float total;
	private Cliente cliente;
	private boolean pagada;
	private Date fechaPago;
	private ArrayList<Contrato> contratos;
	private boolean anulada;
	// Recargo por mora acumulado. En facturas guardadas antes de esta version vale 0.
	private float recargoMora;

	public Factura(String codigo, Date fecha, Date fechaVencimiento, Date periodoInicio, Date periodoFin,
			float subtotal, float descuento, float itbis, float total, Cliente cliente, boolean pagada, Date fechaPago,
			ArrayList<Contrato> contratos) {
		super();
		this.codigo = codigo;
		this.fecha = fecha;
		this.fechaVencimiento = fechaVencimiento;
		this.periodoInicio = periodoInicio;
		this.periodoFin = periodoFin;
		this.subtotal = subtotal;
		this.descuento = descuento;
		this.itbis = itbis;
		this.total = total;
		this.cliente = cliente;
		this.pagada = pagada;
		this.fechaPago = fechaPago;
		this.contratos = contratos;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public Date getFecha() {
		return fecha;
	}

	public void setFecha(Date fecha) {
		this.fecha = fecha;
	}

	public Date getFechaVencimiento() {
		return fechaVencimiento;
	}

	public void setFechaVencimiento(Date fechaVencimiento) {
		this.fechaVencimiento = fechaVencimiento;
	}

	public Date getPeriodoInicio() {
		return periodoInicio;
	}

	public void setPeriodoInicio(Date periodoInicio) {
		this.periodoInicio = periodoInicio;
	}

	public Date getPeriodoFin() {
		return periodoFin;
	}

	public void setPeriodoFin(Date periodoFin) {
		this.periodoFin = periodoFin;
	}

	public float getSubtotal() {
		return subtotal;
	}

	public void setSubtotal(float subtotal) {
		this.subtotal = subtotal;
	}

	public float getDescuento() {
		return descuento;
	}

	public void setDescuento(float descuento) {
		this.descuento = descuento;
	}

	public float getItbis() {
		return itbis;
	}

	public void setItbis(float itbis) {
		this.itbis = itbis;
	}

	public float getTotal() {
		return total;
	}

	public void setTotal(float total) {
		this.total = total;
	}

	public Cliente getCliente() {
		return cliente;
	}

	public void setCliente(Cliente cliente) {
		this.cliente = cliente;
	}

	public ArrayList<Contrato> getContratos() {
		return contratos;
	}

	public void setContratos(ArrayList<Contrato> constratos) {
		this.contratos = constratos;
	}

	public static float getTasaItbis() {
		return TASA_ITBIS;
	}

	public void setPagada(boolean pagada) {
		this.pagada = pagada;
	}

	public Date getFechaPago() {
		return fechaPago;
	}

	public void setFechaPago(Date fechaPago) {
		this.fechaPago = fechaPago;
	} 

	public synchronized void registrarPago() {
		if (!pagada && !anulada) {
			this.pagada = true;
			this.fechaPago = new Date();
		}
	}

	public synchronized void calcularTotal() {
		subtotal = 0;

		for (Contrato contrato : contratos) {
			subtotal += contrato.calcularCargoMensual();
		}

		float baseImponible = subtotal - descuento;

		itbis = baseImponible * TASA_ITBIS;
		total = baseImponible + itbis;
	}

	public synchronized boolean isPagada() {
		return pagada;
	}

	public synchronized boolean isAnulada() {
		return anulada;
	}

	// Una factura pagada no se puede anular
	public synchronized void anular() {
		if (!pagada) {
			this.anulada = true;
		}
	}

	// ---------------------------------------------------------------------
	// Recargo por mora (modelo B)
	// ---------------------------------------------------------------------

	public synchronized float getRecargoMora() {
		return recargoMora;
	}

	// Meses (o fraccion de mes) de atraso a la fecha indicada: del 1.er al 30.o dia
	// vencida cuenta 1 mes, del 31.o al 60.o cuenta 2, etc. Si la factura esta
	// pagada, anulada o aun no vence, devuelve 0.
	public synchronized int calcularMesesAtraso(Date fechaProceso) {
		if (pagada || anulada || fechaVencimiento == null || fechaProceso == null) {
			return 0;
		}

		LocalDate vencimiento = fechaVencimiento.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
		LocalDate proceso = fechaProceso.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
		long diasAtraso = ChronoUnit.DAYS.between(vencimiento, proceso);

		if (diasAtraso <= 0) {
			return 0;
		}

		return (int) ((diasAtraso + DIAS_POR_MES_MORA - 1) / DIAS_POR_MES_MORA);
	}

	// Recargo que le corresponde a la factura a la fecha indicada. La base es el
	// monto sin ITBIS (subtotal - descuento): no se cobra mora sobre impuestos.
	public synchronized float calcularRecargoMora(Date fechaProceso) {
		int meses = calcularMesesAtraso(fechaProceso);

		if (meses == 0) {
			return 0;
		}

		float base = Math.max(0, subtotal - descuento);
		return Math.round(base * TASA_RECARGO_MORA_MENSUAL * meses * 100f) / 100f;
	}

	// Guarda el recargo calculado. Se puede llamar todas las veces que se quiera:
	// siempre se recalcula desde cero, asi que nunca se acumula dos veces. Una
	// factura pagada conserva el recargo con el que se pago.
	public synchronized void aplicarRecargoMora(Date fechaProceso) {
		if (pagada || anulada) {
			return;
		}

		this.recargoMora = calcularRecargoMora(fechaProceso);
	}

	// Recargo vigente a la fecha indicada (el guardado si esta pagada).
	public synchronized float getRecargoActual(Date fecha) {
		if (anulada) {
			return 0;
		}

		return pagada ? recargoMora : calcularRecargoMora(fecha);
	}

	// Lo que realmente debe pagar el cliente: total + recargo por mora.
	public synchronized float getTotalConRecargo(Date fecha) {
		return total + getRecargoActual(fecha);
	}
}
