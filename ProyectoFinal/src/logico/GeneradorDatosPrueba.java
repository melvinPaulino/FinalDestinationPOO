package logico;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class GeneradorDatosPrueba {

    public static void main(String[] args) {
        try {
            generarDatos();
            System.out.println("Archivo datos/altice.dat generado correctamente.");
            System.out.println("Usuarios de prueba:");
            System.out.println("Admin: admin.prueba / Admin123");
            System.out.println("Comercial: comercial.prueba / Com123");
            System.out.println("Cliente: cliente.prueba / Cliente123");
        } catch (IOException e) {
            System.out.println("Error al guardar los datos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void generarDatos() throws IOException {
        Altice.setInstancia(null);
        Altice sistema = Altice.getInstancia();

        ArrayList<Persona> personas = new ArrayList<>();
        ArrayList<Servicio> servicios = new ArrayList<>();
        ArrayList<Plan> planes = new ArrayList<>();
        ArrayList<Factura> facturas = new ArrayList<>();

        // Empleados
        Administrativo admin = new Administrativo(
                "001-0000001-1", "Administrador", "Prueba",
                "809-555-0101", "admin@prueba.com", "Santiago",
                "ADM-001", 50000, new Date(), "Administracion", 5000);
        admin.setUsuario("admin.prueba");
        admin.setClave("Admin123");
        admin.setEsAdmin(true);
        personas.add(admin);

        Comercial comercial = new Comercial(
                "001-0000002-2", "Comercial", "Prueba",
                "809-555-0102", "comercial@prueba.com", "Santiago",
                "COM-001", 30000, new Date(), 100000, 5);
        comercial.setUsuario("comercial.prueba");
        comercial.setClave("Com123");
        personas.add(comercial);

        Administrativo empleado = new Administrativo(
                "001-0000003-3", "Empleado", "Prueba",
                "809-555-0103", "empleado@prueba.com", "Santiago",
                "ADM-002", 35000, new Date(), "Servicio al Cliente", 2500);
        empleado.setUsuario("empleado.prueba");
        empleado.setClave("Empl123");
        personas.add(empleado);

        // Clientes
        Cliente cliente1 = crearCliente(
                "001-0000011-1", "Carlos", "Prueba",
                "809-555-0111", "carlos@prueba.com", "Santiago",
                "CLI-001", "cliente.prueba", "Cliente123");

        Cliente cliente2 = crearCliente(
                "001-0000012-2", "Ana", "Prueba",
                "809-555-0112", "ana@prueba.com", "Santiago",
                "CLI-002", "ana.prueba", "Ana123");

        Cliente cliente3 = crearCliente(
                "001-0000013-3", "Luis", "Prueba",
                "809-555-0113", "luis@prueba.com", "Santiago",
                "CLI-003", "luis.prueba", "Luis123");

        // Cliente inactivo para probar filtros y restricciones.
        cliente3.setActivo(false);

        personas.add(cliente1);
        personas.add(cliente2);
        personas.add(cliente3);

        // Servicios
        Servicio internet = new Servicio(
                "SER-001", "Internet 100 Mbps", "Internet residencial", 1800, true);
        Servicio television = new Servicio(
                "SER-002", "Televisión", "Paquete básico de televisión", 900, true);
        Servicio telefonia = new Servicio(
                "SER-003", "Telefonía fija", "Línea telefónica residencial", 400, true);
        Servicio servicioInactivo = new Servicio(
                "SER-004", "Servicio inactivo", "Para probar filtros", 250, false);

        servicios.add(internet);
        servicios.add(television);
        servicios.add(telefonia);
        servicios.add(servicioInactivo);

        // Planes
        Plan planBasico = new Plan(
                "PLA-001", "Plan Básico", "Internet y televisión", 100);
        planBasico.getLosServicios().add(internet);
        planBasico.getLosServicios().add(television);

        Plan planCompleto = new Plan(
                "PLA-002", "Plan Completo", "Internet, televisión y telefonía", 200);
        planCompleto.getLosServicios().add(internet);
        planCompleto.getLosServicios().add(television);
        planCompleto.getLosServicios().add(telefonia);

        Plan planInactivo = new Plan(
                "PLA-003", "Plan Inactivo", "Para probar filtros", 0);
        planInactivo.setActivo(false);
        planInactivo.getLosServicios().add(servicioInactivo);

        planes.add(planBasico);
        planes.add(planCompleto);
        planes.add(planInactivo);

        // Contratos activos vinculados a clientes, planes y comercial.
        Contrato contrato1 = crearContrato(
                "CON-001", cliente1, planBasico, comercial, 10);
        Contrato contrato2 = crearContrato(
                "CON-002", cliente2, planCompleto, comercial, 15);
        Contrato contrato3 = crearContrato(
                "CON-003", cliente3, planBasico, comercial, 20);

        cliente1.getLosContratos().add(contrato1);
        cliente2.getLosContratos().add(contrato2);
        cliente3.getLosContratos().add(contrato3);

        // Facturas: cliente 1 tiene tres vencidas; cliente 2 tiene una pagada
        // y una pendiente reciente. Las fechas se calculan desde el día de ejecución.
        Date hoy = new Date();

        agregarFactura(facturas, cliente1, contrato1, "FAC-001",
                diasAntes(hoy, 95), false);
        agregarFactura(facturas, cliente1, contrato1, "FAC-002",
                diasAntes(hoy, 65), false);
        agregarFactura(facturas, cliente1, contrato1, "FAC-003",
                diasAntes(hoy, 35), false);

        agregarFactura(facturas, cliente2, contrato2, "FAC-004",
                diasAntes(hoy, 10), true);
        agregarFactura(facturas, cliente2, contrato2, "FAC-005",
                diasAntes(hoy, 5), false);

        // Cargar las listas en la instancia y guardar usando el formato del sistema.
        sistema.setLasPersonas(personas);
        sistema.setLosServicios(servicios);
        sistema.setLosPlanes(planes);
        sistema.setLasFacturas(facturas);

        Altice.setGeneradorIdPersona(4);
        Altice.setGeneradorIdFactura(6);

        sistema.guardarDatos();
    }

    private static Cliente crearCliente(
            String cedula, String nombre, String apellido,
            String telefono, String correo, String direccion,
            String codigo, String usuario, String clave) {

        Cliente cliente = new Cliente(
                cedula, nombre, apellido, telefono, correo, direccion,
                codigo, new Date());

        cliente.setUsuario(usuario);
        cliente.setClave(clave);
        return cliente;
    }

    private static Contrato crearContrato(
            String id, Cliente cliente, Plan plan,
            Comercial comercial, int diaCorte) {

        return new Contrato(
                id, cliente, plan, comercial, new Date(),
                Contrato.EstadoContrato.ACTIVO.name(),
                plan.calcularPrecio(), diaCorte, null);
    }

    private static void agregarFactura(
            ArrayList<Factura> facturas, Cliente cliente,
            Contrato contrato, String codigo,
            Date fechaVencimiento, boolean pagada) {

        Date fechaFactura = diasAntes(fechaVencimiento, 30);
        Date periodoInicio = diasAntes(fechaVencimiento, 60);
        Date periodoFin = diasAntes(fechaVencimiento, 30);

        ArrayList<Contrato> contratos = new ArrayList<>();
        contratos.add(contrato);

        Factura factura = new Factura(
                codigo,
                fechaFactura,
                fechaVencimiento,
                periodoInicio,
                periodoFin,
                contrato.calcularCargoMensual(),
                0,
                contrato.calcularCargoMensual() * Factura.TASA_ITBIS,
                contrato.calcularCargoMensual()
                        + contrato.calcularCargoMensual() * Factura.TASA_ITBIS,
                cliente,
                pagada,
                pagada ? new Date() : null,
                contratos);

        if (!pagada) {
            factura.aplicarRecargoMora(new Date());
        }

        facturas.add(factura);
        cliente.getLasFacturas().add(factura);
    }

    private static Date diasAntes(Date fecha, int dias) {
        Calendar calendario = Calendar.getInstance();
        calendario.setTime(fecha);
        calendario.add(Calendar.DAY_OF_MONTH, -dias);
        return calendario.getTime();
    }
}