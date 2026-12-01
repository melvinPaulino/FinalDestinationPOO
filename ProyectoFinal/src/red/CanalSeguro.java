package red;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Canal seguro para el respaldo por red (protocolo ALTICE_BACKUP_V2).
 *
 * - Autenticación mutua: cliente y servidor comparten una clave y se demuestran
 *   que la conocen con HMAC-SHA256 sobre dos valores aleatorios nuevos en cada
 *   conexión (la clave nunca viaja por la red y una conexión grabada no se puede
 *   repetir).
 * - Cifrado y autenticidad de cada mensaje: AES-256-GCM con una clave distinta
 *   para cada dirección y para cada conexión. Si alguien modifica, reordena o
 *   corta los datos, el descifrado falla.
 */
final class CanalSeguro {

	static final String PROTOCOLO = "ALTICE_BACKUP_V2";
	static final int LONGITUD_NONCE = 16;
	static final int LONGITUD_PRUEBA = 32;
	static final int TAMANO_BLOQUE = 16 * 1024;
	static final int LONGITUD_MINIMA_CLAVE = 8;
	static final String PROPIEDAD_CLAVE = "altice.respaldo.clave";
	static final String VARIABLE_CLAVE = "ALTICE_RESPALDO_CLAVE";

	private static final int ITERACIONES = 200_000;
	private static final int ETIQUETA_BITS = 128;
	private static final int ETIQUETA_BYTES = ETIQUETA_BITS / 8;
	private static final byte[] SAL = "ALTICE_BACKUP_V2/clave".getBytes(StandardCharsets.UTF_8);
	private static final SecureRandom ALEATORIO = new SecureRandom();

	/** Mensaje descifrado: bandera de "último" y contenido. */
	static final class Registro {
		final boolean ultimo;
		final byte[] datos;

		Registro(boolean ultimo, byte[] datos) {
			this.ultimo = ultimo;
			this.datos = datos;
		}

		DataInputStream comoEntrada() {
			return new DataInputStream(new ByteArrayInputStream(datos));
		}
	}

	private final SecretKeySpec claveEnvio;
	private final SecretKeySpec claveRecepcion;
	private long contadorEnvio;
	private long contadorRecepcion;

	/** Crea el canal de una conexión ya autenticada. */
	CanalSeguro(byte[] maestra, byte[] nonceCliente, byte[] nonceServidor, boolean esCliente) {
		byte[] clienteAServidor = hmac(maestra, "c2s", nonceCliente, nonceServidor);
		byte[] servidorACliente = hmac(maestra, "s2c", nonceCliente, nonceServidor);
		this.claveEnvio = new SecretKeySpec(esCliente ? clienteAServidor : servidorACliente, "AES");
		this.claveRecepcion = new SecretKeySpec(esCliente ? servidorACliente : clienteAServidor, "AES");
	}

	// ------------------------------------------------------------------
	// Clave compartida
	// ------------------------------------------------------------------

	/** Deriva la clave maestra de 256 bits a partir de la clave escrita por el usuario. */
	static byte[] derivarMaestra(char[] clave) {
		if (clave == null || clave.length < LONGITUD_MINIMA_CLAVE) {
			throw new IllegalArgumentException(
					"La clave compartida debe tener al menos " + LONGITUD_MINIMA_CLAVE + " caracteres.");
		}
		PBEKeySpec especificacion = new PBEKeySpec(clave, SAL, ITERACIONES, 256);
		try {
			return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(especificacion).getEncoded();
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("No se pudo derivar la clave de respaldo.", e);
		} finally {
			especificacion.clearPassword();
		}
	}

	/**
	 * Lee la clave desde la propiedad -Daltice.respaldo.clave o desde la variable
	 * de entorno ALTICE_RESPALDO_CLAVE.
	 */
	static char[] claveDeEntorno() {
		String valor = System.getProperty(PROPIEDAD_CLAVE);
		if (valor == null || valor.isEmpty()) {
			valor = System.getenv(VARIABLE_CLAVE);
		}
		if (valor == null || valor.isEmpty()) {
			throw new IllegalArgumentException("Falta la clave compartida del respaldo (propiedad "
					+ PROPIEDAD_CLAVE + " o variable de entorno " + VARIABLE_CLAVE + ").");
		}
		return valor.toCharArray();
	}

	// ------------------------------------------------------------------
	// Autenticación mutua (reto-respuesta)
	// ------------------------------------------------------------------

	static byte[] aleatorio() {
		byte[] valor = new byte[LONGITUD_NONCE];
		ALEATORIO.nextBytes(valor);
		return valor;
	}

	/** rol: "server-proof" o "client-proof". */
	static byte[] prueba(byte[] maestra, String rol, byte[] nonceCliente, byte[] nonceServidor) {
		return hmac(maestra, rol, nonceCliente, nonceServidor);
	}

	private static byte[] hmac(byte[] clave, String etiqueta, byte[] a, byte[] b) {
		try {
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(new SecretKeySpec(clave, "HmacSHA256"));
			mac.update(etiqueta.getBytes(StandardCharsets.UTF_8));
			mac.update(a);
			mac.update(b);
			return mac.doFinal();
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("HmacSHA256 no está disponible.", e);
		}
	}

	// ------------------------------------------------------------------
	// Mensajes cifrados
	// ------------------------------------------------------------------

	/** Cifra y envía un mensaje: [largo][AES-GCM(bandera + contenido)]. */
	void enviar(DataOutputStream salida, boolean ultimo, byte[] datos, int desde, int largo) throws IOException {
		byte[] plano = new byte[largo + 1];
		plano[0] = (byte) (ultimo ? 1 : 0);
		System.arraycopy(datos, desde, plano, 1, largo);
		try {
			Cipher cifrador = Cipher.getInstance("AES/GCM/NoPadding");
			cifrador.init(Cipher.ENCRYPT_MODE, claveEnvio,
					new GCMParameterSpec(ETIQUETA_BITS, vectorInicial(contadorEnvio++)));
			byte[] cifrado = cifrador.doFinal(plano);
			salida.writeInt(cifrado.length);
			salida.write(cifrado);
			salida.flush();
		} catch (GeneralSecurityException e) {
			throw new IOException("No se pudo cifrar el mensaje.", e);
		} finally {
			Arrays.fill(plano, (byte) 0);
		}
	}

	void enviarTexto(DataOutputStream salida, String texto) throws IOException {
		ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		new DataOutputStream(bytes).writeUTF(texto);
		byte[] contenido = bytes.toByteArray();
		enviar(salida, true, contenido, 0, contenido.length);
	}

	/** Recibe y descifra un mensaje; falla si fue alterado, reordenado o la clave no coincide. */
	Registro recibir(DataInputStream entrada, int maximoContenido) throws IOException {
		int largo = entrada.readInt();
		if (largo < ETIQUETA_BYTES + 1 || largo > maximoContenido + 1 + ETIQUETA_BYTES) {
			throw new IOException("Mensaje con tamaño no válido.");
		}
		byte[] cifrado = new byte[largo];
		entrada.readFully(cifrado);
		try {
			Cipher cifrador = Cipher.getInstance("AES/GCM/NoPadding");
			cifrador.init(Cipher.DECRYPT_MODE, claveRecepcion,
					new GCMParameterSpec(ETIQUETA_BITS, vectorInicial(contadorRecepcion++)));
			byte[] plano = cifrador.doFinal(cifrado);
			return new Registro(plano[0] == 1, Arrays.copyOfRange(plano, 1, plano.length));
		} catch (GeneralSecurityException e) {
			throw new IOException("Los datos recibidos no son auténticos (alterados o con otra clave).", e);
		}
	}

	private static byte[] vectorInicial(long contador) {
		return ByteBuffer.allocate(12).putInt(0).putLong(contador).array();
	}
}
