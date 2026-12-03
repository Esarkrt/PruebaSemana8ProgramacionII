package pruebasemana8prograii;

import java.util.Random;

/**
 *
 * @author Garrett-PC
 */
public class Descarga implements Runnable {

    private final int numero;
    private final DescargaSimultanea ventana;
    private final Random r = new Random();
    private final int delay;
    private volatile boolean canc = false;

    public Descarga(int numero, DescargaSimultanea ventana, int delay) {
        this.numero = numero;
        this.ventana = ventana;
        this.delay = delay;
    }

    void cancelar() {
        canc = true;
    }

    @Override
    public void run() {
        int indice = numero - 1;
        int progreso = 0;

        while (progreso < 100 && !canc) {
            try {
                Thread.sleep(delay + r.nextInt(67));
            } catch (InterruptedException e) {
                canc = true;
                break;
            }

            progreso++;
            ventana.actualizarBarra(indice, progreso);

            if (progreso % 10 == 0 && progreso < 100) {
                ventana.escribir("Archivo " + numero + ": descarga al " + progreso + "%");
            }
        }

        if (canc) {
            ventana.escribir("Archivo " + numero + ": descarga cancelada");
        } else {
            ventana.escribir("Archivo " + numero + ": descarga completada");
        }
        ventana.terminoUna(!canc);
    }
}
