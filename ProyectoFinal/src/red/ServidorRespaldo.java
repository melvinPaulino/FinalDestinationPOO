package red;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

/**
 * Servidor TCP que recibe altice.dat, verifica SHA-256 y conserva una copia.
 *
 * Solo atiende a clientes que demuestren conocer la clave compartida, y el
 * contenido llega cifrado con AES-256-GCM (ver CanalSeguro).
 */
public class ServidorRespaldo extends Thread {

	private final ServerSocket servidor;
	private final Path carpetaRespaldo;
	private final byte[] maestra;
	private volatile boolean activo = true;

	/** Usa la clave de -Daltice.respaldo.clave o de la variable ALTICE_RESPALDO_CLAVE. */
	public ServidorRespaldo(int puerto, Path carpetaRespaldo) throws IOException {
		this(puerto, carpetaRespaldo, CanalSeguro.claveDeEntorno());
	}

	public ServidorRespaldo(int puerto, Path carpetaRespaldo, char[] clave) throws IOException {
		super("Servidor-Respaldo-Altice");
		if (puerto < 0 || puerto > 65535) {
			throw new IllegalArgumentException("El puerto debe estar entre 0 y 65535.");
		}
		this.maestra = CanalSeguro.derivarMaestra(clave);
		this.carpetaRespaldo = carpetaRespaldo == null ? Paths.get("respaldo") : carpetaRespaldo;
		this.servidor = new ServerSocket(puerto);
		setDaemon(true);
	}

	public int getPuerto() {
		return servidor.getLocalPort();
	}

	@Override
	public void run() {
		while (activo) {
			try {
				Socket cliente = servidor.accept();
				Thread hilo = new Thread(() -> recibir(cliente), "Hilo-RecibirRespaldo");
				hilo.setDaemon(true);
				hilo.start();
			} catch (IOException e) {
				if (!activo) {
					break;
				}
			}
		}
	}

	private void recibir(Socket socket) {
		Path temporal = null;
		try (Socket cliente = socket) {
			cliente.setSoTimeout(30000);
			DataInputStream entrada = new DataInputStream(new BufferedInputStream(cliente.getInputStream()));
			DataOutputStream salida = new DataOutputStream(new BufferedOutputStream(cliente.getOutputStream()));

			// 1) Autenticación mutua. Si algo no coincide se cierra sin dar más datos.
			if (!ClienteRespaldo.PROTOCOLO.equals(entrada.readUTF())) {
				return;
			}
			byte[] nonceCliente = new byte[CanalSeguro.LONGITUD_NONCE];
			entrada.readFully(nonceCliente);
			byte[] nonceServidor = CanalSeguro.aleatorio();
			salida.write(nonceServidor);
			salida.write(CanalSeguro.prueba(maestra, "server-proof", nonceCliente, nonceServidor));
			salida.flush();

			byte[] pruebaCliente = new byte[CanalSeguro.LONGITUD_PRUEBA];
			entrada.readFully(pruebaCliente);
			byte[] esperada = CanalSeguro.prueba(maestra, "client-proof", nonceCliente, nonceServidor);
			if (!MessageDigest.isEqual(esperada, pruebaCliente)) {
				salida.writeUTF("AUTH_FAIL");
				salida.flush();
				System.err.println("Respaldo rechazado: clave incorrecta desde " + cliente.getRemoteSocketAddress());
				return;
			}
			salida.writeUTF("AUTH_OK");
			salida.flush();

			// 2) Conexión autenticada: todo lo que sigue va cifrado.
			CanalSeguro canal = new CanalSeguro(maestra, nonceCliente, nonceServidor, false);
			try {
				DataInputStream cabecera = canal.recibir(entrada, 1024).comoEntrada();
				String nombre = cabecera.readUTF();
				long tamano = cabecera.readLong();
				String hashEsperado = cabecera.readUTF();

				if (!"altice.dat".equalsIgnoreCase(nombre)) {
					canal.enviarTexto(salida, "ERROR|Solo se aceptan archivos altice.dat.");
					return;
				}
				if (tamano < 1 || tamano > ClienteRespaldo.TAMANO_MAXIMO) {
					canal.enviarTexto(salida, "ERROR|El tamaño del archivo no está permitido.");
					return;
				}

				Files.createDirectories(carpetaRespaldo);
				String marcaTiempo = new SimpleDateFormat("yyyyMMdd-HHmmss-SSS", Locale.ROOT).format(new Date());
				String sufijo = UUID.randomUUID().toString().substring(0, 8);
				String nombreDestino = "altice-" + marcaTiempo + "-" + sufijo + ".dat";
				Path destino = carpetaRespaldo.resolve(nombreDestino);
				temporal = carpetaRespaldo.resolve(nombreDestino + ".part");

				MessageDigest digest = MessageDigest.getInstance("SHA-256");
				try (java.io.OutputStream archivo = Files.newOutputStream(temporal)) {
					long restantes = tamano;
					while (restantes > 0) {
						CanalSeguro.Registro bloque = canal.recibir(entrada, CanalSeguro.TAMANO_BLOQUE);
						int largo = bloque.datos.length;
						if (largo == 0 || largo > restantes) {
							throw new IOException("El tamaño recibido no coincide con el declarado.");
						}
						archivo.write(bloque.datos, 0, largo);
						digest.update(bloque.datos, 0, largo);
						restantes -= largo;
						if (bloque.ultimo != (restantes == 0)) {
							throw new IOException("La transmisión llegó incompleta.");
						}
					}
				}
				String hashRecibido = hex(digest.digest());
				if (!hashEsperado.equalsIgnoreCase(hashRecibido)) {
					Files.deleteIfExists(temporal);
					temporal = null;
					canal.enviarTexto(salida, "ERROR|La verificación SHA-256 falló; no se guardó el respaldo.");
					return;
				}
				moverArchivo(temporal, destino);
				temporal = null;
				canal.enviarTexto(salida, "OK|" + nombreDestino);
			} catch (IOException | NoSuchAlgorithmException e) {
				borrarTemporal(temporal);
				temporal = null;
				String mensaje = e.getMessage() == null ? "No se pudo recibir el archivo." : e.getMessage();
				try {
					canal.enviarTexto(salida, "ERROR|" + mensaje);
				} catch (IOException ignored) {
					// La conexión pudo cerrarse antes de enviar el mensaje de error.
				}
			}
		} catch (IOException e) {
			borrarTemporal(temporal);
		}
	}

	private static void moverArchivo(Path temporal, Path destino) throws IOException {
		try {
			Files.move(temporal, destino, StandardCopyOption.ATOMIC_MOVE);
		} catch (AtomicMoveNotSupportedException e) {
			Files.move(temporal, destino);
		}
	}

	private static void borrarTemporal(Path temporal) {
		if (temporal != null) {
			try {
				Files.deleteIfExists(temporal);
			} catch (IOException ignored) {
				// Si no se pudo borrar el temporal, se conserva para inspección manual.
			}
		}
	}

	private static String hex(byte[] bytes) {
		StringBuilder resultado = new StringBuilder();
		for (byte valor : bytes) {
			resultado.append(String.format("%02x", valor & 0xff));
		}
		return resultado.toString();
	}

	public void detener() {
		activo = false;
		Arrays.fill(maestra, (byte) 0);
		try {
			servidor.close();
		} catch (IOException ignored) {
			// El socket ya estaba cerrado.
		}
	}

	/** Pide la clave por consola (o por la entrada estándar, p. ej. en Eclipse). */
	private static char[] pedirClave() throws IOException {
		try {
			return CanalSeguro.claveDeEntorno();
		} catch (IllegalArgumentException sinClave) {
			if (System.console() != null) {
				return System.console().readPassword("Clave compartida del respaldo: ");
			}
			System.out.print("Clave compartida del respaldo (se verá al escribirla): ");
			String linea = new BufferedReader(new InputStreamReader(System.in)).readLine();
			if (linea == null) {
				throw new IOException("No se recibió la clave compartida.");
			}
			return linea.toCharArray();
		}
	}

	public static void main(String[] args) throws IOException, InterruptedException {
		int puerto = args.length > 0 ? Integer.parseInt(args[0]) : 5050;
		Path destino = args.length > 1 ? Paths.get(args[1]) : Paths.get("respaldo");
		char[] clave = pedirClave();
		ServidorRespaldo servidor;
		try {
			servidor = new ServidorRespaldo(puerto, destino, clave);
		} catch (IllegalArgumentException e) {
			System.err.println(e.getMessage());
			return;
		} finally {
			Arrays.fill(clave, '\0');
		}
		Runtime.getRuntime().addShutdownHook(new Thread(servidor::detener, "Cerrar-Servidor-Respaldo"));
		servidor.start();
		System.out.println("Servidor de respaldo escuchando en puerto " + servidor.getPuerto());
		System.out.println("Las copias se guardarán en " + destino.toAbsolutePath());
		servidor.join();
	}
}
