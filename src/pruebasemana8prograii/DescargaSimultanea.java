package pruebasemana8prograii;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 *
 * @author Garrett-PC
 */
public class DescargaSimultanea extends JFrame {

    private static final int TOTAL = 3;

    private final JProgressBar[] barras = new JProgressBar[TOTAL];
    private final JButton btnIniciar = new JButton("Iniciar descargas");
    private final JButton btnCancelar = new JButton("Cancelar");
    private final JTextArea bitacora = new JTextArea(10, 30);
    private final Random r = new Random();

    private final List<Descarga> descargas = new ArrayList<>();

    private int terminadas = 0;
    private int completadas = 0;

    public DescargaSimultanea() {
        super("Descarga Múltiple");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panelBarras = new JPanel(new GridLayout(TOTAL, 2, 8, 8));
        panelBarras.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        for (int i = 0; i < TOTAL; i++) {
            barras[i] = new JProgressBar(0, 100);
            barras[i].setStringPainted(true);
            panelBarras.add(new JLabel("Archivo " + (i + 1)));
            panelBarras.add(barras[i]);
        }

        bitacora.setEditable(false);
        JScrollPane scroll = new JScrollPane(bitacora);
        scroll.setBorder(BorderFactory.createTitledBorder("Bitácora"));

        JPanel panelBotones = new JPanel();
        btnCancelar.setEnabled(false);
        panelBotones.add(btnIniciar);
        panelBotones.add(btnCancelar);

        add(panelBarras, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        btnIniciar.addActionListener(e -> iniciar());
        btnCancelar.addActionListener(e -> cancelar());

        pack();
        setLocationRelativeTo(null);
    }

    private void iniciar() {
        btnIniciar.setEnabled(false);
        btnCancelar.setEnabled(true);
        bitacora.setText("");
        reiniciarContadores();
        descargas.clear();

        for (int i = 0; i < TOTAL; i++) {
            barras[i].setValue(0);
            int delay = 30 + r.nextInt(90);
            Descarga d = new Descarga(i + 1, this, delay);
            descargas.add(d);
        }

        for (Descarga d : descargas) {
            new Thread(d).start();
        }
    }

    private void cancelar() {
        btnCancelar.setEnabled(false);
        for (Descarga d : descargas) {
            d.cancelar();
        }
    }

    private synchronized void reiniciarContadores() {
        terminadas = 0;
        completadas = 0;
    }

    private synchronized int sumarTerminada(boolean completa) {
        terminadas++;
        if (completa) {
            completadas++;
        }
        return terminadas;
    }

    private synchronized int getCompletadas() {
        return completadas;
    }

    void actualizarBarra(int indice, int valor) {
        SwingUtilities.invokeLater(() -> barras[indice].setValue(valor));
    }

    void escribir(String texto) {
        SwingUtilities.invokeLater(() -> {
            bitacora.append(texto + "\n");
            bitacora.setCaretPosition(bitacora.getDocument().getLength());
        });
    }

    void terminoUna(boolean completa) {
        int total = sumarTerminada(completa);
        if (total == TOTAL) {
            if (getCompletadas() == TOTAL) {
                escribir("Todas las descargas han finalizado.");
            } else {
                escribir("Descargas canceladas.");
            }
            SwingUtilities.invokeLater(() -> {
                btnIniciar.setEnabled(true);
                btnCancelar.setEnabled(false);
            });
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {

        }
        SwingUtilities.invokeLater(() -> new DescargaSimultanea().setVisible(true));
    }
}
