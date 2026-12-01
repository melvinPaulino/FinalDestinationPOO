package red;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

/**
 * Cliente TCP que envía una copia de datos/altice.dat a ServidorRespaldo.
 *
 * La conexión se autentica con una clave compartida (el servidor también debe
 * demostrar que la conoce) y todo el contenido viaja cifrado con AES-256-GCM.
 * Además se mantiene la verificación de integridad SHA-256 del archivo.
 */
public final class ClienteRespaldo {

	static final String PROTOCOLO = CanalSeguro.PROTOCOLO;
	static final long TAMANO_MAXIMO = 25L * 1024L * 1024L;

	private ClienteRespaldo() {
	}

	/** Usa la clave de -Daltice.respaldo.clave o de la variable ALTICE_RESPALDO_CLAVE. */
	public static String enviar(Path archivo, String host, int puerto) throws IOException {
		char[] clave;
		try {
			clave = CanalSeguro.claveDeEntorno();
		} catch (IllegalArgumentException e) {
			throw new IOException(e.getMessage());
		}
		try {
			return enviar(archivo, host, puerto, clave);
		} finally {
			Arrays.fill(clave, '\0');
		}
	}

	public static String enviar(Path archivo, String host, int puerto, char[] clave) throws IOException {
		if (archivo == null || !Files.isRegularFile(archivo)) {
			throw new IOException("No se encontró el archivo de datos: " + archivo);
		}
		if (host == null || host.trim().isEmpty()) {
			throw new IOException("Indica el nombre o la dirección del servidor.");
		}
		if (puerto < 1 || puerto > 65535) {
			throw new IOException("El puerto debe estar entre 1 y 65535.");
		}

		long tamano = Files.size(archivo);
		if (tamano < 1 || tamano > TAMANO_MAXIMO) {
			throw new IOException("El archivo debe pesar entre 1 byte y 25 MB.");
		}

		byte[] maestra;
		try {
			maestra = CanalSeguro.derivarMaestra(clave);
		} catch (IllegalArgumentException e) {
			throw new IOException(e.getMessage());
		}
		String hash = sha256(archivo);

		try (Socket socket = new Socket()) {
			socket.connect(new InetSocketAddress(host.trim(), puerto), 5000);
			socket.setSoTimeout(30000);
			DataOutputStream salida = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
			DataInputStream entrada = new DataInputStream(new BufferedInputStream(socket.getInputStream()));

			// 1) Autenticación mutua: la clave nunca se envía, solo pruebas HMAC.
			byte[] nonceCliente = CanalSeguro.aleatorio();
			salida.writeUTF(PROTOCOLO);
			salida.write(nonceCliente);
			salida.flush();

			byte[] nonceServidor = new byte[CanalSeguro.LONGITUD_NONCE];
			byte[] pruebaServidor = new byte[CanalSeguro.LONGITUD_PRUEBA];
			try {
				entrada.readFully(nonceServidor);
				entrada.readFully(pruebaServidor);
			} catch (EOFException e) {
				throw new IOException("El servidor cerró la conexión: versión de protocolo incompatible.");
			}
			byte[] esperada = CanalSeguro.prueba(maestra, "server-proof", nonceCliente, nonceServidor);
			if (!MessageDigest.isEqual(esperada, pruebaServidor)) {
				throw new IOException("No se pudo autenticar el servidor: clave incorrecta o servidor no autorizado.");
			}
			salida.write(CanalSeguro.prueba(maestra, "client-proof", nonceCliente, nonceServidor));
			salida.flush();
			String confirmacion;
			try {
				confirmacion = entrada.readUTF();
			} catch (EOFException e) {
				throw new IOException("El servidor cerró la conexión durante la autenticación.");
			}
			if (!"AUTH_OK".equals(confirmacion)) {
				throw new IOException("El servidor rechazó la clave compartida.");
			}

			// 2) A partir de aquí todo va cifrado y autenticado.
			CanalSeguro canal = new CanalSeguro(maestra, nonceCliente, nonceServidor, true);

			ByteArrayOutputStream cabecera = new ByteArrayOutputStream();
			DataOutputStream escritorCabecera = new DataOutputStream(cabecera);
			escritorCabecera.writeUTF("altice.dat");
			escritorCabecera.writeLong(tamano);
			escritorCabecera.writeUTF(hash);
			byte[] datosCabecera = cabecera.toByteArray();
			canal.enviar(salida, false, datosCabecera, 0, datosCabecera.length);

			try (InputStream entradaArchivo = Files.newInputStream(archivo)) {
				byte[] bloque = new byte[CanalSeguro.TAMANO_BLOQUE];
				long restantes = tamano;
				while (restantes > 0) {
					int leidos = entradaArchivo.read(bloque, 0, (int) Math.min(bloque.length, restantes));
					if (leidos < 0) {
						throw new IOException("El archivo cambió mientras se enviaba.");
					}
					restantes -= leidos;
					canal.enviar(salida, restantes == 0, bloque, 0, leidos);
				}
			}
			socket.shutdownOutput();

			CanalSeguro.Registro respuesta = canal.recibir(entrada, 4096);
			String mensaje = respuesta.comoEntrada().readUTF();
			if (!mensaje.startsWith("OK|")) {
				throw new IOException(mensaje.startsWith("ERROR|") ? mensaje.substring(6)
						: "El servidor devolvió una respuesta no válida.");
			}
			return mensaje.substring(3);
		} finally {
			Arrays.fill(maestra, (byte) 0);
		}
	}

	private static String sha256(Path archivo) throws IOException {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			try (InputStream entrada = Files.newInputStream(archivo)) {
				byte[] bloque = new byte[8192];
				int leidos;
				while ((leidos = entrada.read(bloque)) != -1) {
					digest.update(bloque, 0, leidos);
				}
			}
			StringBuilder resultado = new StringBuilder();
			for (byte valor : digest.digest()) {
				resultado.append(String.format("%02x", valor & 0xff));
			}
			return resultado.toString();
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256 no está disponible.", e);
		}
	}
}
