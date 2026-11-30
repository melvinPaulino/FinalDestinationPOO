package red;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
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
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

/** Servidor TCP que recibe altice.dat, verifica SHA-256 y conserva una copia. */
public class ServidorRespaldo extends Thread {

	private final ServerSocket servidor;
	private final Path carpetaRespaldo;
	private volatile boolean activo = true;

	public ServidorRespaldo(int puerto, Path carpetaRespaldo) throws IOException {
		super("Servidor-Respaldo-Altice");
		if (puerto < 0 || puerto > 65535) {
			throw new IllegalArgumentException("El puerto debe estar entre 0 y 65535.");
		}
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
			DataInputStream entrada = new DataInputStream(cliente.getInputStream());
			DataOutputStream salida = new DataOutputStream(cliente.getOutputStream());
			try {
				String protocolo = entrada.readUTF();
				String nombre = entrada.readUTF();
				long tamano = entrada.readLong();
				String hashEsperado = entrada.readUTF();

				if (!ClienteRespaldo.PROTOCOLO.equals(protocolo)) {
					responderError(salida, "Protocolo incompatible.");
					return;
				}
				if (!"altice.dat".equalsIgnoreCase(nombre)) {
					responderError(salida, "Solo se aceptan archivos altice.dat.");
					return;
				}
				if (tamano < 1 || tamano > ClienteRespaldo.TAMANO_MAXIMO) {
					responderError(salida, "El tamaño del archivo no está permitido.");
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
					byte[] bloque = new byte[8192];
					long restantes = tamano;
					while (restantes > 0) {
						int leidos = entrada.read(bloque, 0, (int) Math.min(bloque.length, restantes));
						if (leidos < 0) {
							throw new IOException("La conexión terminó antes de completar el archivo.");
						}
						archivo.write(bloque, 0, leidos);
						digest.update(bloque, 0, leidos);
						restantes -= leidos;
					}
				}
				String hashRecibido = hex(digest.digest());
				if (!hashEsperado.equalsIgnoreCase(hashRecibido)) {
					Files.deleteIfExists(temporal);
					temporal = null;
					responderError(salida, "La verificación SHA-256 falló; no se guardó el respaldo.");
					return;
				}
				moverArchivo(temporal, destino);
				temporal = null;
				salida.writeUTF("OK|" + nombreDestino);
				salida.flush();
			} catch (IOException | NoSuchAlgorithmException e) {
				borrarTemporal(temporal);
				String mensaje = e.getMessage() == null ? "No se pudo recibir el archivo." : e.getMessage();
				try {
					responderError(salida, mensaje);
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

	private static void responderError(DataOutputStream salida, String mensaje) throws IOException {
		salida.writeUTF("ERROR|" + mensaje);
		salida.flush();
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
		try {
			servidor.close();
		} catch (IOException ignored) {
			// El socket ya estaba cerrado.
		}
	}

	public static void main(String[] args) throws IOException, InterruptedException {
		int puerto = args.length > 0 ? Integer.parseInt(args[0]) : 5050;
		Path destino = args.length > 1 ? Paths.get(args[1]) : Paths.get("respaldo");
		ServidorRespaldo servidor = new ServidorRespaldo(puerto, destino);
		Runtime.getRuntime().addShutdownHook(new Thread(servidor::detener, "Cerrar-Servidor-Respaldo"));
		servidor.start();
		System.out.println("Servidor de respaldo escuchando en puerto " + servidor.getPuerto());
		System.out.println("Las copias se guardarán en " + destino.toAbsolutePath());
		servidor.join();
	}
}
