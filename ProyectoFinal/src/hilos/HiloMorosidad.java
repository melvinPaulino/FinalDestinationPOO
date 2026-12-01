package hilos;

import java.util.Date;
import logico.Altice;
import java.io.IOException;

public class HiloMorosidad extends Thread {

    private final long intervalo;
    private volatile boolean ejecutando; // Permite que los cambios realizados sobre esta variable sean visibles para
                                         // los demás hilos.

    public HiloMorosidad(long intervalo) {
        super("Hilo-Morosidad");

        if (intervalo <= 0) {
            throw new IllegalArgumentException(
                    "El intervalo debe ser mayor que cero");
        }

        this.intervalo = intervalo;
        this.ejecutando = true;
    }

    @Override
    public void run() {
        try {
            while (ejecutando && !isInterrupted()) {

                Altice sistema = Altice.getInstancia();

                sistema.verificarMorosidad(new Date());

                try {
                    sistema.guardarDatos();
                } catch (IOException e) {
                    System.err.println(
                            "No se pudieron guardar los cambios de morosidad.");
                    e.printStackTrace();
                }

                Thread.sleep(intervalo);
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

        } finally {
            ejecutando = false;
        }
    }

    // Detiene el hilo de forma segura (lo usa Principal al cerrar el programa).
    public void detenerHilo() {
        ejecutando = false;
        interrupt();
    }
}