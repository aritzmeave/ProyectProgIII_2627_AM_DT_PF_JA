
package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import domain.Butaca;
import domain.Sesion;
public class DialogoTicket extends JDialog {
    private static final long serialVersionUID = 1L;
    private String numeroTicket;
    private String pelicula;
    private String sala;
    private String fecha;
    private String hora;
    private ArrayList<String> butacas;
    private double precio;
    private String textoTicket;
    private JLabel lblEstado;
    private JButton btnImprimir;
    private JComboBox<String> comboFormato;

    public DialogoTicket(
            JFrame padre, Sesion sesion, List<Butaca> compradas) {

        this(padre,
                crearNumero(sesion, compradas),
                sesion.getPelicula().getTitulo(),
                "Sala " + sesion.getSala().getNumero(),
                sesion.getFecha(),
                sesion.getHora(),
                nombresButacas(compradas),
                sesion.getPrecio());
    }

    public DialogoTicket(
            JFrame padre, String numeroTicket, String pelicula,
            String sala, String fecha, String hora,
            List<String> butacas, double precio) {

        super(padre, "Ticket de compra", true);

        this.numeroTicket = numeroTicket;
        this.pelicula = pelicula;
        this.sala = sala;
        this.fecha = fecha;
        this.hora = hora;
        this.butacas = new ArrayList<>(butacas);
        this.precio = precio;

        textoTicket = crearTextoTicket();

        setSize(510, 570);
        setLocationRelativeTo(padre);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JLabel titulo = new JLabel(
                "CINE - TICKET DE COMPRA",
                SwingConstants.CENTER);

        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        titulo.setBorder(BorderFactory.createEmptyBorder(12, 8, 8, 8));
        add(titulo, BorderLayout.NORTH);
        JTextArea area = new JTextArea(textoTicket);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JPanel panelTicket = new JPanel(new BorderLayout());
        panelTicket.add(
                new JScrollPane(area), BorderLayout.CENTER);

        panelTicket.add(
                new PanelCodigoBarras(numeroTicket),
                BorderLayout.SOUTH);
        add(panelTicket, BorderLayout.CENTER);

        JPanel inferior = new JPanel(
                new BorderLayout(5, 5));
        lblEstado = new JLabel(
                "Compra confirmada",
                SwingConstants.CENTER);
        inferior.add(lblEstado, BorderLayout.NORTH);
        JPanel botones = new JPanel();
        btnImprimir = new JButton("Imprimir");
        comboFormato = new JComboBox<>(
                new String[] {"TXT", "CSV", "PDF", "PNG", "JPG"});
        JButton btnGuardar = new JButton("Descargar");
        JButton btnCerrar = new JButton("Cerrar");
        btnImprimir.addActionListener(e -> imprimir());
        btnGuardar.addActionListener(e -> descargar());
        btnCerrar.addActionListener(e -> dispose());

        botones.add(btnImprimir);
        botones.add(comboFormato);
        botones.add(btnGuardar);
        botones.add(btnCerrar);
        inferior.add(botones, BorderLayout.CENTER);
        add(inferior, BorderLayout.SOUTH);
    }

    private static String crearNumero(
            Sesion sesion, List<Butaca> compradas) {
        Butaca primera = compradas.get(0);
        return "T-" + sesion.getId()
                + "-" + primera.getFila()
                + "-" + primera.getColumna();
    }

    private static List<String> nombresButacas(
            List<Butaca> compradas) {
        List<String> nombres = new ArrayList<>();
        for (Butaca butaca : compradas) {
            if (butaca.getFila() == Sesion.FILA_MOVILIDAD) {
                nombres.add(
                        "PMR " + (butaca.getColumna() + 1));
            } else {
                String nombre = butaca.toString();
                if (butaca.isVip()) {
                    nombre += " (VIP)";
                }
                nombres.add(nombre);
            }
        }

        return nombres;
    }

   private String crearTextoTicket() {
        StringBuilder texto = new StringBuilder();
        texto.append("Nº ticket: ")
                .append(numeroTicket).append("\n\n");
        texto.append("Película: ")
                .append(pelicula).append("\n");
        texto.append("Sala: ")
                .append(sala).append("\n");
        texto.append("Fecha: ")
                .append(fecha).append("\n");
        texto.append("Hora: ")
                .append(hora).append("\n\n");
        texto.append("Butacas:\n");
        for (String butaca : butacas) {
            texto.append(" - ").append(butaca).append("\n");
        }

        texto.append("\nEntradas: ")
                .append(butacas.size());
        texto.append("\nPrecio unitario: ")
                .append(String.format(
                        Locale.US, "%.2f", precio))
                .append(" €");
        texto.append("\nTOTAL: ")
                .append(String.format(
                        Locale.US, "%.2f",
                        precio * butacas.size()))
                .append(" €");
        texto.append("\n\nGracias por su compra.");
        return texto.toString();
    }

    private void imprimir() {
        btnImprimir.setEnabled(false);
        lblEstado.setText("Imprimiendo ticket...");

        Thread hilo = new Thread(() -> {
            try {
                Thread.sleep(1500);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
            SwingUtilities.invokeLater(() -> {
                if (!isDisplayable()) {
                    return;
                }
                lblEstado.setText(
                        "Impresión simulada completada");
                btnImprimir.setEnabled(true);
                JOptionPane.showMessageDialog(
                        this,
                        "El ticket se ha enviado a impresión "
                                + "(simulación).");
            });
        });

        hilo.start();
    }

    private void descargar() {
        String formato =
                (String) comboFormato.getSelectedItem();
        if ("TXT".equals(formato)) {
            GuardarTicket.guardarTXT(
                    this, numeroTicket, textoTicket);
        } else if ("CSV".equals(formato)) {
            GuardarTicket.guardarCSV(
                    this, numeroTicket, pelicula,
                    sala, fecha, hora, butacas, precio);
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Descarga en " + formato
                            + " simulada. No se crea ningún archivo.",
                    "Simulación",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }


    private static class PanelCodigoBarras extends JPanel {
        private static final long serialVersionUID = 1L;
        private String codigo;
        public PanelCodigoBarras(String codigo) {
            this.codigo = codigo;
            setPreferredSize(new Dimension(400, 90));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setColor(Color.BLACK);
            int x = 35;
            for (int i = 0; i < codigo.length(); i++) {
                int valor = codigo.charAt(i);
                for (int bit = 0; bit < 7; bit++) {
                    if ((valor & (1 << bit)) != 0) {
                        g.fillRect(x, 8, 2, 48);
                    }
                    x += 3;
                }
                x += 3;
            }
            g.drawString(codigo, 35, 75);
        }
    }
}
