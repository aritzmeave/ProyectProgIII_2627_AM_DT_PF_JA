
package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import db.PagosBD;

public final class DialogoPago extends JDialog {
    private static final long serialVersionUID = 1L;
    private JComboBox<String> comboMetodo;
    private JTextField txtTitular;
    private JTextField txtNumero;
    private JTextField txtCaducidad;
    private JPasswordField txtCvv;
    private JLabel lblNumero;
    private JLabel lblCaducidad;
    private JLabel lblCvv;
    private JLabel lblIntentos;
    private JLabel lblPagosFallidos;
    private JLabel lblEstado;
    private JButton btnPagar;
    private boolean pagoRealizado = false;
    private boolean compraCanceladaPorFallos = false;
    private boolean procesando = false;
    private int intentosFallidos = 0;
    private int idSesion;
    private double importe;
    private Random random = new Random();
    public DialogoPago(JFrame padre, int numEntradas,
            double total, int idSesion) {
        super(padre, "Pasarela de Pago", true);
        this.idSesion = idSesion;
        this.importe = total;
        setSize(440, 410);
        setLocationRelativeTo(padre);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        String textoResumen = String.format(
                "Total a pagar (%d %s): %.2f €", numEntradas,
                (numEntradas == 1 ? "entrada" : "entradas"),
                total);

        JLabel lblResumen = new JLabel(
                textoResumen, SwingConstants.CENTER);
        lblResumen.setFont(
                new Font("SansSerif", Font.BOLD, 15));
        lblResumen.setOpaque(true);
        lblResumen.setBackground(new Color(230, 240, 255));
        lblResumen.setBorder(
                BorderFactory.createEmptyBorder(12, 10, 12, 10));
        add(lblResumen, BorderLayout.NORTH);

        JPanel panelCampos = new JPanel(new GridLayout(0, 2, 8, 12));
        panelCampos.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        panelCampos.add(new JLabel("Método de pago:"));
        comboMetodo = new JComboBox<>(new String[] {"Tarjeta Bancaria", "Bizum"});
        panelCampos.add(comboMetodo);
        panelCampos.add(new JLabel("Nombre del titular:"));
        txtTitular = new JTextField();
        panelCampos.add(txtTitular);
        lblNumero = new JLabel("Nº Tarjeta (16 dígitos):");
        panelCampos.add(lblNumero);
        txtNumero = new JTextField();
        panelCampos.add(txtNumero);
        lblCaducidad = new JLabel("Caducidad (MM/AA):");
        panelCampos.add(lblCaducidad);
        txtCaducidad = new JTextField("12/28");
        panelCampos.add(txtCaducidad);
        lblCvv = new JLabel("CVV (3 dígitos):");
        panelCampos.add(lblCvv);
        txtCvv = new JPasswordField();
        panelCampos.add(txtCvv);
        add(panelCampos, BorderLayout.CENTER);
        comboMetodo.addActionListener(e -> actualizarCamposPorMetodo());

        KeyAdapter listenerTeclado = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    procesarPago();
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    dispose();
                }
            }
        };

        txtTitular.addKeyListener(listenerTeclado);
        txtNumero.addKeyListener(listenerTeclado);
        txtCaducidad.addKeyListener(listenerTeclado);
        txtCvv.addKeyListener(listenerTeclado);

        JPanel panelBotones = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 15, 10));
        JButton btnCancelar = new JButton("Cancelar");
        btnPagar = new JButton("Pagar ahora");
        btnPagar.setBackground(new Color(46, 139, 87));
        btnPagar.setForeground(Color.WHITE);
        btnPagar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnCancelar.addActionListener(e -> dispose());
        btnPagar.addActionListener(e -> procesarPago());
        panelBotones.add(btnCancelar);
        panelBotones.add(btnPagar);

        JPanel panelEstado = new JPanel(new GridLayout(3, 1, 0, 4));
        lblIntentos = new JLabel("Intento 1 de 3", SwingConstants.CENTER);
        lblPagosFallidos = new JLabel("Pagos fallidos hoy: 0", SwingConstants.CENTER);
        lblEstado = new JLabel("Introduce tus datos para pagar", SwingConstants.CENTER);
        panelEstado.add(lblIntentos);
        panelEstado.add(lblPagosFallidos);
        panelEstado.add(lblEstado);
        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.add(panelEstado, BorderLayout.CENTER);
        panelInferior.add(panelBotones, BorderLayout.SOUTH);
        add(panelInferior, BorderLayout.SOUTH);

        try {
            PagosBD.crearTabla();
            actualizarPagosFallidos();
        } catch (SQLException ex) {
            btnPagar.setEnabled(false);
            JOptionPane.showMessageDialog(this,
                    "No se pudo preparar el registro de pagos:\n" + ex.getMessage(),
                    "Error de base de datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarCamposPorMetodo() {
        boolean esTarjeta = comboMetodo.getSelectedIndex() == 0;
        if (esTarjeta) {
            lblNumero.setText("Nº Tarjeta (16 dígitos):");
            lblCaducidad.setEnabled(true);
            txtCaducidad.setEnabled(true);
            lblCvv.setEnabled(true);
            txtCvv.setEnabled(true);
        } else {
            lblNumero.setText("Teléfono Bizum (9 dígitos):");
            lblCaducidad.setEnabled(false);
            txtCaducidad.setEnabled(false);
            lblCvv.setEnabled(false);
            txtCvv.setEnabled(false);
        }
    }

    private void procesarPago() {
        if (procesando || intentosFallidos >= 3 || !btnPagar.isEnabled()) {
            return;
        }

        String titular = txtTitular.getText().trim();
        String numero = txtNumero.getText().replaceAll("\\s+", "");
        if (titular.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Introduce el nombre del titular.",
                    "Datos incompletos", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (comboMetodo.getSelectedIndex() == 0) {
            String caducidad = txtCaducidad.getText().trim();
            String cvv = new String(txtCvv.getPassword()).trim();

            if (!numero.matches("\\d{16}")) {
                JOptionPane.showMessageDialog(
                        this, "El número de tarjeta debe tener 16 dígitos.",
                        "Datos incorrectos", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (!caducidad.matches("(0[1-9]|1[0-2])/\\d{2}")) {
                JOptionPane.showMessageDialog(
                        this, "La fecha debe tener el formato MM/AA.",
                        "Datos incorrectos", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!cvv.matches("\\d{3}")) {
                JOptionPane.showMessageDialog(
                        this, "El CVV debe tener 3 dígitos.",
                        "Datos incorrectos", JOptionPane.ERROR_MESSAGE);
                return;
            }

        } else {
            if (!numero.matches("\\d{9}")) {
                JOptionPane.showMessageDialog(
                        this, "El número de Bizum debe tener 9 dígitos.",
                        "Datos incorrectos", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        procesando = true;
        btnPagar.setEnabled(false);
        lblEstado.setText("Procesando pago...");

        Thread hiloPago = new Thread(() -> {
            try {
                Thread.sleep(1500);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }

            boolean fallo = random.nextInt(10) == 0;
            SwingUtilities.invokeLater(() -> {

                if (!isDisplayable()) {
                    return;
                }
                procesando = false;
                if (fallo) {
                    registrarFallo();
                } else {
                    pagoRealizado = true;
                    dispose();
                }
            });
        });
        hiloPago.start();
    }

    private void registrarFallo() {
        intentosFallidos++;
        String[] errores = {
                "E-051: Fondos insuficientes",
                "E-102: Entidad bancaria no disponible",
                "E-203: Operación rechazada"
        };

        String mensajeError =
                errores[random.nextInt(errores.length)];
        String codigo = mensajeError.substring(0, 5);
        try {
            PagosBD.registrarPagoFallido(
                    idSesion, importe, codigo);
            actualizarPagosFallidos();
        } catch (SQLException ex) {
            compraCanceladaPorFallos = true;
            JOptionPane.showMessageDialog(
                    this, "El pago ha fallado, pero no se ha podido "
                            + "registrar:\n" + ex.getMessage(),
                    "Error de base de datos", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }

        if (intentosFallidos >= 3) {
            compraCanceladaPorFallos = true;
            lblIntentos.setText("3 intentos agotados");
            lblEstado.setText("Compra cancelada");
            JOptionPane.showMessageDialog(
                    this,
                    mensajeError + "\nHas agotado los 3 intentos." + "\nCompra cancelada.",
                    "Pago rechazado", JOptionPane.ERROR_MESSAGE);
            dispose();
        } else {
            lblIntentos.setText(
                    "Intento " + (intentosFallidos + 1) + " de 3");
            lblEstado.setText( "Pago rechazado. Puedes intentarlo otra vez.");
            btnPagar.setEnabled(true);
            JOptionPane.showMessageDialog(
                    this, mensajeError,
                    "Pago rechazado", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarPagosFallidos()
            throws SQLException {
        int cantidad = PagosBD.contarPagosFallidosHoy();
        lblPagosFallidos.setText( "Pagos fallidos hoy: " + cantidad);
    }
    public boolean isPagoRealizado() {
        return pagoRealizado;
    }

    public boolean isCompraCanceladaPorFallos() {
        return compraCanceladaPorFallos;
    }
}
