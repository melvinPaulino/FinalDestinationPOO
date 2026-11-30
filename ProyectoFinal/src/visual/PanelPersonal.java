package visual;

import java.awt.Font;
import java.util.ArrayList;
import java.util.Date;
import java.util.Map;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import logico.Administrativo;
import logico.Altice;
import logico.Comercial;
import logico.Empleado;
import logico.Persona;
import logico.Trabajador;

/** Gestión de trabajadores y administrativos. El CRUD de comerciales permanece en su panel existente. */
public class PanelPersonal extends PanelCrud {

	private static final long serialVersionUID = 1L;
	private final JComboBox<String> cmbTipo = new JComboBox<>(new String[] { "Todos", "Trabajador", "Administrativo" });
	private final JComboBox<String> cmbEstado = new JComboBox<>(new String[] { "Todos", "Activos", "Inactivos" });
	private final Persona sesion;

	public PanelPersonal(Persona sesion) {
		super("Personal", "Trabajadores y administrativos autorizados en Altice.",
				new String[] { "Código", "Tipo", "Cédula", "Nombre", "Apellido", "Usuario", "Teléfono", "Salario base",
						"Ingreso", "Administrador", "Estado" }, true);
		this.sesion = sesion;
		agregarFiltro("Tipo:", cmbTipo);
		agregarFiltro("Estado:", cmbEstado);
		agregarAccion("Registrar", Estilo.TipoBoton.PRIMARIO, false, true, this::registrar);
		agregarAccion("Modificar", Estilo.TipoBoton.SECUNDARIO, true, true, this::modificar);
		agregarAccion("Usuario y clave", Estilo.TipoBoton.SECUNDARIO, true, true, this::credenciales);
		agregarAccion("Activar / Desactivar", Estilo.TipoBoton.SECUNDARIO, true, true, this::cambiarEstado);
		agregarAccion("Permiso de administrador", Estilo.TipoBoton.SECUNDARIO, true, true, this::cambiarPermiso);
		recargar();
	}

	private void agregarFiltro(String etiqueta, JComboBox<String> combo) {
		JLabel lbl = new JLabel(etiqueta);
		lbl.setFont(Estilo.fuente(Font.PLAIN, 13));
		lbl.setForeground(Estilo.GRIS);
		zonaFiltros.add(lbl);
		zonaFiltros.add(combo);
		combo.addActionListener(e -> recargar());
	}

	private static String tipoDe(Empleado empleado) {
		if (empleado instanceof Trabajador) {
			return "Trabajador";
		}
		if (empleado instanceof Comercial) {
			return "Comercial";
		}
		return "Administrativo";
	}

	@Override
	protected ArrayList<Object[]> cargarFilas() {
		ArrayList<Object[]> filas = new ArrayList<>();
		String tipo = (String) cmbTipo.getSelectedItem();
		String estado = (String) cmbEstado.getSelectedItem();
		for (Empleado empleado : Altice.getInstancia().obtenerEmpleados()) {
			if (empleado instanceof Comercial) {
				continue;
			}
			if (!"Todos".equals(tipo) && !tipo.equals(tipoDe(empleado))) {
				continue;
			}
			if (("Activos".equals(estado) && !empleado.isActivo())
					|| ("Inactivos".equals(estado) && empleado.isActivo())) {
				continue;
			}
			filas.add(new Object[] { empleado.getCodigo(), tipoDe(empleado), empleado.getCedula(), empleado.getNombre(),
					empleado.getApellido(), empleado.getUsuario(), empleado.getTelefono(),
					Estilo.dinero(empleado.getSalarioBase()), Estilo.fecha(empleado.getFechaIngreso()),
					empleado.isEsAdmin() ? "Sí" : "No", empleado.isActivo() ? "Activo" : "Inactivo" });
		}
		return filas;
	}

	@Override
	protected String textoDetalle(String codigo) {
		Empleado empleado = Altice.getInstancia().buscarEmpleado(codigo);
		if (empleado == null || empleado instanceof Comercial) {
			return "";
		}
		StringBuilder texto = new StringBuilder();
		texto.append(empleado.getNombre()).append(" ").append(empleado.getApellido()).append("  (")
				.append(tipoDe(empleado)).append(")\n");
		texto.append("Correo: ").append(empleado.getCorreo()).append("   |   Dirección: ")
				.append(empleado.getDireccion()).append("\n");
		if (empleado instanceof Trabajador) {
			Trabajador trabajador = (Trabajador) empleado;
			texto.append("Especialidad: ").append(trabajador.getEspecialidad()).append("   |   Horas extra: ")
					.append(trabajador.getHorasExtra()).append("   |   Pago por hora extra: ")
					.append(Estilo.dinero(trabajador.getPagoHoraExtra()));
		} else if (empleado instanceof Administrativo) {
			Administrativo administrativo = (Administrativo) empleado;
			texto.append("Departamento: ").append(administrativo.getDepartamento()).append("   |   Bono mensual: ")
					.append(Estilo.dinero(administrativo.getBonoMensual()));
		}
		texto.append("\nAcceso al sistema: ")
				.append(empleado.isEsAdmin() ? "administrador" : "personal autorizado");
		return texto.toString();
	}

	private void registrar() {
		Altice altice = Altice.getInstancia();
		DialogoFormulario d = new DialogoFormulario(ventana(), "Registrar personal", "Los campos con * son obligatorios.");
		d.combo("tipo", "Tipo de empleado", new String[] { "Trabajador", "Administrativo" }, "Trabajador");
		d.texto("cedula", "Cédula *", "", true, Validador::cedula);
		d.texto("nombre", "Nombre *", "", true, Validador::texto);
		d.texto("apellido", "Apellido *", "", true, Validador::texto);
		d.texto("telefono", "Teléfono *", "", true, Validador::telefono);
		d.texto("correo", "Correo electrónico *", "", true, Validador::correo);
		d.texto("direccion", "Dirección *", "", true, Validador::texto);
		d.texto("salario", "Salario base (RD$) *", "", true, v -> Validador.numero(v, 0, 10000000));
		d.texto("usuario", "Usuario para iniciar sesión *", "", true, v -> validarUsuario(altice, v, null));
		d.clave("clave", "Contraseña *", true, PanelPersonal::validarClave);
		d.clave("clave2", "Confirmar contraseña *", true, null);
		d.texto("especialidad", "Especialidad *", "", true, Validador::texto);
		d.texto("horasExtra", "Horas extra acumuladas *", "0", true, v -> Validador.numero(v, 0, 100000));
		d.texto("pagoHoraExtra", "Pago por hora extra (RD$) *", "0", true, v -> Validador.numero(v, 0, 1000000));
		d.texto("departamento", "Departamento *", "", true, Validador::texto);
		d.texto("bono", "Bono mensual (RD$) *", "0", true, v -> Validador.numero(v, 0, 10000000));
		d.combo("admin", "¿Permiso de administrador?", new String[] { "No", "Sí" }, "No");
		d.visibleSi("especialidad", "tipo", "Trabajador");
		d.visibleSi("horasExtra", "tipo", "Trabajador");
		d.visibleSi("pagoHoraExtra", "tipo", "Trabajador");
		d.visibleSi("departamento", "tipo", "Administrativo");
		d.visibleSi("bono", "tipo", "Administrativo");
		d.validadorGlobal(v -> v.get("clave").equals(v.get("clave2")) ? null : "Las contraseñas no coinciden.");

		Map<String, String> v = d.mostrar("Registrar");
		if (v == null) {
			return;
		}
		int id = reservarIdPersona();
		String codigo = "EMP-" + id;
		String cedula = Validador.formatearCedula(v.get("cedula"));
		float salario = Validador.aFloat(v.get("salario"));
		Date hoy = new Date();
		Empleado empleado;
		if ("Trabajador".equals(v.get("tipo"))) {
			empleado = new Trabajador(cedula, v.get("nombre"), v.get("apellido"), v.get("telefono"), v.get("correo"),
					v.get("direccion"), codigo, salario, hoy, v.get("especialidad"),
					Validador.aFloat(v.get("pagoHoraExtra")));
			((Trabajador) empleado).setHorasExtra(Validador.aFloat(v.get("horasExtra")));
		} else {
			empleado = new Administrativo(cedula, v.get("nombre"), v.get("apellido"), v.get("telefono"),
					v.get("correo"), v.get("direccion"), codigo, salario, hoy, v.get("departamento"),
					Validador.aFloat(v.get("bono")));
		}
		empleado.setUsuario(v.get("usuario"));
		empleado.setClave(v.get("clave"));
		if (!altice.registrarEmpleado(empleado)) {
			error("No se pudo registrar el empleado. Verifica que la cédula y el usuario no estén ya registrados.");
			return;
		}
		if ("Sí".equals(v.get("admin")) && !altice.asignarAdministrador(codigo)) {
			error("El empleado se registró, pero no se pudo asignar el permiso de administrador.");
			return;
		}
		info("Empleado registrado con el código " + codigo + ".");
	}

	private void modificar() {
		Altice altice = Altice.getInstancia();
		String codigo = claveSeleccionada();
		Empleado empleado = altice.buscarEmpleado(codigo);
		if (empleado == null || empleado instanceof Comercial) {
			return;
		}
		DialogoFormulario d = new DialogoFormulario(ventana(), "Modificar personal", "Empleado " + codigo);
		d.texto("cedula", "Cédula *", empleado.getCedula().startsWith("SIN-") ? "" : empleado.getCedula(), true,
				Validador::cedula);
		d.texto("nombre", "Nombre *", empleado.getNombre(), true, Validador::texto);
		d.texto("apellido", "Apellido *", empleado.getApellido(), true, Validador::texto);
		d.texto("telefono", "Teléfono *", empleado.getTelefono(), true, Validador::telefono);
		d.texto("correo", "Correo electrónico *", empleado.getCorreo(), true, Validador::correo);
		d.texto("direccion", "Dirección *", empleado.getDireccion(), true, Validador::texto);
		d.texto("salario", "Salario base (RD$) *", String.valueOf(empleado.getSalarioBase()), true,
				v -> Validador.numero(v, 0, 10000000));
		if (empleado instanceof Trabajador) {
			Trabajador trabajador = (Trabajador) empleado;
			d.texto("especialidad", "Especialidad *", trabajador.getEspecialidad(), true, Validador::texto);
			d.texto("horasExtra", "Horas extra acumuladas *", String.valueOf(trabajador.getHorasExtra()), true,
					v -> Validador.numero(v, 0, 100000));
			d.texto("pagoHoraExtra", "Pago por hora extra (RD$) *", String.valueOf(trabajador.getPagoHoraExtra()), true,
					v -> Validador.numero(v, 0, 1000000));
		} else if (empleado instanceof Administrativo) {
			Administrativo administrativo = (Administrativo) empleado;
			d.texto("departamento", "Departamento *", administrativo.getDepartamento(), true, Validador::texto);
			d.texto("bono", "Bono mensual (RD$) *", String.valueOf(administrativo.getBonoMensual()), true,
					v -> Validador.numero(v, 0, 10000000));
		}
		Map<String, String> v = d.mostrar("Guardar cambios");
		if (v == null) {
			return;
		}
		String cedulaNueva = Validador.formatearCedula(v.get("cedula"));
		if (!cedulaNueva.equals(empleado.getCedula()) && cedulaEnUso(altice, cedulaNueva, empleado)) {
			error("Esa cédula ya pertenece a otra persona.");
			return;
		}
		if (!altice.modificarEmpleado(codigo, v.get("nombre"), v.get("apellido"), v.get("telefono"), v.get("correo"),
				v.get("direccion"), Validador.aFloat(v.get("salario")))) {
			error("No se pudo actualizar el empleado.");
			return;
		}
		empleado.setCedula(cedulaNueva);
		if (empleado instanceof Trabajador) {
			Trabajador trabajador = (Trabajador) empleado;
			trabajador.setEspecialidad(v.get("especialidad"));
			trabajador.setHorasExtra(Validador.aFloat(v.get("horasExtra")));
			trabajador.setPagoHoraExtra(Validador.aFloat(v.get("pagoHoraExtra")));
		} else if (empleado instanceof Administrativo) {
			Administrativo administrativo = (Administrativo) empleado;
			administrativo.setDepartamento(v.get("departamento"));
			administrativo.setBonoMensual(Validador.aFloat(v.get("bono")));
		}
		info("Empleado actualizado.");
	}

	private void credenciales() {
		Altice altice = Altice.getInstancia();
		String codigo = claveSeleccionada();
		Empleado empleado = altice.buscarEmpleado(codigo);
		if (empleado == null || empleado instanceof Comercial) {
			return;
		}
		DialogoFormulario d = new DialogoFormulario(ventana(), "Usuario y contraseña",
				empleado.getNombre() + " " + empleado.getApellido() + " (" + codigo + ")");
		d.texto("usuario", "Usuario *", empleado.getUsuario(), true,
				v -> validarUsuario(altice, v, codigo));
		d.clave("clave", "Nueva contraseña (déjala vacía para conservarla)", false, PanelPersonal::validarClaveOpcional);
		d.clave("clave2", "Confirmar nueva contraseña", false, null);
		d.validadorGlobal(v -> v.get("clave").equals(v.get("clave2")) ? null : "Las contraseñas no coinciden.");
		Map<String, String> v = d.mostrar("Guardar");
		if (v == null) {
			return;
		}
		if (validarUsuario(altice, v.get("usuario"), codigo) != null) {
			error(validarUsuario(altice, v.get("usuario"), codigo));
			return;
		}
		String clave = v.get("clave");
		if (!clave.isEmpty() && validarClave(clave) != null) {
			error(validarClave(clave));
			return;
		}
		empleado.setUsuario(v.get("usuario"));
		if (!clave.isEmpty()) {
			empleado.setClave(clave);
		}
		info("Credenciales actualizadas.");
	}

	private void cambiarEstado() {
		Altice altice = Altice.getInstancia();
		String codigo = claveSeleccionada();
		Empleado empleado = altice.buscarEmpleado(codigo);
		if (empleado == null || empleado instanceof Comercial) {
			return;
		}
		if (empleado.isActivo() && esMiCuenta(codigo)) {
			error("No puedes desactivar tu propia cuenta mientras tienes la sesión abierta.");
			return;
		}
		String accion = empleado.isActivo() ? "desactivar" : "activar";
		if (!confirmar("¿Seguro que quieres " + accion + " a " + empleado.getNombre() + " " + empleado.getApellido() + "?")) {
			return;
		}
		boolean ok = empleado.isActivo() ? altice.desactivarEmpleado(codigo) : altice.activarEmpleado(codigo);
		if (!ok) {
			error("No se pudo cambiar el estado. Debe quedar al menos un administrador activo.");
		}
	}

	private void cambiarPermiso() {
		Altice altice = Altice.getInstancia();
		String codigo = claveSeleccionada();
		Empleado empleado = altice.buscarEmpleado(codigo);
		if (empleado == null || empleado instanceof Comercial) {
			return;
		}
		if (empleado.isEsAdmin() && esMiCuenta(codigo)) {
			error("No puedes quitarte tu propio permiso de administrador mientras tienes la sesión abierta.");
			return;
		}
		String accion = empleado.isEsAdmin() ? "quitar el permiso de administrador a" : "dar permiso de administrador a";
		if (!confirmar("¿Seguro que quieres " + accion + " " + empleado.getNombre() + " " + empleado.getApellido() + "?")) {
			return;
		}
		boolean ok = empleado.isEsAdmin() ? altice.retirarAdministrador(codigo) : altice.asignarAdministrador(codigo);
		if (!ok) {
			error("No se pudo cambiar el permiso. El empleado debe estar activo y debe quedar un administrador activo.");
		}
	}

	private boolean esMiCuenta(String codigo) {
		return sesion instanceof Empleado && codigo.equals(((Empleado) sesion).getCodigo());
	}

	private static synchronized int reservarIdPersona() {
		int id = Altice.getGeneradorIdPersona();
		Altice.setGeneradorIdPersona(id + 1);
		return id;
	}

	private static String validarClave(String clave) {
		return clave == null || clave.length() < 5 || clave.length() > 30
				? "La contraseña debe tener entre 5 y 30 caracteres." : null;
	}

	private static String validarClaveOpcional(String clave) {
		return clave == null || clave.isEmpty() ? null : validarClave(clave);
	}

	private static String validarUsuario(Altice altice, String usuario, String codigoActual) {
		if (usuario == null || usuario.trim().length() < 5 || usuario.trim().length() > 30
				|| usuario.trim().matches("[0-9]+")) {
			return "El usuario debe tener entre 5 y 30 caracteres y no puede ser solo números.";
		}
		for (Persona persona : altice.getLasPersonas()) {
			if (persona instanceof Empleado && codigoActual != null
					&& codigoActual.equals(((Empleado) persona).getCodigo())) {
				continue;
			}
			if (persona.getUsuario() != null && persona.getUsuario().equalsIgnoreCase(usuario.trim())) {
				return "Ese usuario ya está registrado.";
			}
		}
		return null;
	}

	private static boolean cedulaEnUso(Altice altice, String cedula, Empleado actual) {
		String digitos = Validador.soloDigitos(cedula);
		for (Persona persona : altice.getLasPersonas()) {
			if (persona != actual && Validador.soloDigitos(persona.getCedula()).equals(digitos)) {
				return true;
			}
		}
		return false;
	}
}
