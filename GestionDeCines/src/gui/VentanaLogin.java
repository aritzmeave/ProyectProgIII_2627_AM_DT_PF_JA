package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import db.UsuariosBD;
import domain.Usuario;

//Ventana de inicio de sesión. Se muestra antes de abrir la cartelera.
public class VentanaLogin extends JDialog {

 private static final long serialVersionUID = 1L;

 private static final int MAX_INTENTOS = 3;
 private static final int SEGUNDOS_BLOQUEO = 30;

 private JTextField txtUsuario;
 private JPasswordField txtContrasena;
 private JCheckBox chkMostrar;
 private JButton btnEntrar;
 private JButton btnCrearCuenta;
 private JLabel lblMensaje;

 private char caracterOculto;          // el carácter que tapa la contraseña (•)
 private int intentosFallidos = 0;
 private Usuario usuarioLogueado = null; // se rellena cuando el login es correcto

 public VentanaLogin() {
     setTitle("Iniciar sesión");
     setModal(true); // el programa espera aquí hasta que se cierre la ventana
     setSize(420, 340);
     setLocationRelativeTo(null);
     setResizable(false);
     setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
     setLayout(new BorderLayout());

     // ----- Cabecera -----
     JPanel cabecera = new JPanel(new GridLayout(2, 1));
     cabecera.setBackground(new Color(31, 45, 65));
     cabecera.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

     JLabel titulo = new JLabel("GESTIÓN DE CINES");
     titulo.setFont(new Font("Arial", Font.BOLD, 20));
     titulo.setForeground(Color.WHITE);

     JLabel subtitulo = new JLabel("Inicia sesión para continuar");
     subtitulo.setForeground(new Color(205, 215, 230));

     cabecera.add(titulo);
     cabecera.add(subtitulo);
     add(cabecera, BorderLayout.NORTH);

     // ----- Formulario -----
     JPanel formulario = new JPanel(new GridLayout(0, 2, 10, 10));
     formulario.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));

     txtUsuario = new JTextField();
     txtContrasena = new JPasswordField();
     caracterOculto = txtContrasena.getEchoChar();

     chkMostrar = new JCheckBox("Mostrar contraseña");

     formulario.add(new JLabel("Usuario:"));
     formulario.add(txtUsuario);
     formulario.add(new JLabel("Contraseña:"));
     formulario.add(txtContrasena);
     formulario.add(new JLabel(""));
     formulario.add(chkMostrar);

     // ----- Mensajes y botones -----
     JPanel panelAbajo = new JPanel(new BorderLayout());

     lblMensaje = new JLabel("Prueba con admin / admin o cliente / cliente", SwingConstants.CENTER);
     lblMensaje.setForeground(Color.GRAY);

     JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
     btnCrearCuenta = new JButton("Crear cuenta");
     btnEntrar = new JButton("Entrar");
     panelBotones.add(btnCrearCuenta);
     panelBotones.add(btnEntrar);

     panelAbajo.add(lblMensaje, BorderLayout.NORTH);
     panelAbajo.add(panelBotones, BorderLayout.CENTER);

     JPanel centro = new JPanel(new BorderLayout());
     centro.add(formulario, BorderLayout.CENTER);
     centro.add(panelAbajo, BorderLayout.SOUTH);
     add(centro, BorderLayout.CENTER);

     // ----- Eventos -----
     btnEntrar.addActionListener(e -> entrar());
     btnCrearCuenta.addActionListener(e -> crearCuenta());

     // Mostrar u ocultar la contraseña. El carácter 0 significa "no taparla"
     chkMostrar.addActionListener(e -> {
         if (chkMostrar.isSelected()) {
             txtContrasena.setEchoChar((char) 0);
         } else {
             txtContrasena.setEchoChar(caracterOculto);
         }
     });

     // Pulsar Enter en cualquiera de los dos campos es como pulsar "Entrar"
     KeyAdapter teclaEnter = new KeyAdapter() {
         @Override
         public void keyPressed(KeyEvent e) {
             if (e.getKeyCode() == KeyEvent.VK_ENTER && btnEntrar.isEnabled()) {
                 entrar();
             }
         }
     };
     txtUsuario.addKeyListener(teclaEnter);
     txtContrasena.addKeyListener(teclaEnter);
 }

 // Abre la ventana y devuelve el usuario que ha entrado, o null si la han cerrado sin entrar
 public static Usuario pedirUsuario() {
     VentanaLogin ventana = new VentanaLogin();
     ventana.setVisible(true);
     return ventana.usuarioLogueado;
 }

 private void entrar() {
     String usuario = txtUsuario.getText().trim();
     String contrasena = new String(txtContrasena.getPassword());

     if (usuario.isEmpty() || contrasena.isEmpty()) {
         mostrarError("Escribe el usuario y la contraseña");
         return;
     }

     try {
         Usuario encontrado = UsuariosBD.comprobarLogin(usuario, contrasena);

         if (encontrado != null) {
             usuarioLogueado = encontrado;
             dispose(); // login correcto: cerramos y sigue el programa
             return;
         }

         intentosFallidos++;
         txtContrasena.setText("");

         if (intentosFallidos >= MAX_INTENTOS) {
             bloquear();
         } else {
             mostrarError("Usuario o contraseña incorrectos (intento "
                     + intentosFallidos + " de " + MAX_INTENTOS + ")");
         }

     } catch (SQLException ex) {
         mostrarError("Error con la base de datos: " + ex.getMessage());
     }
 }

 // Tras 3 fallos, bloquea el login unos segundos con una cuenta atrás hecha con un hilo
 private void bloquear() {
     activarCampos(false);

     Thread hiloBloqueo = new Thread(() -> {
         for (int s = SEGUNDOS_BLOQUEO; s > 0; s--) {
             final int restantes = s;
             SwingUtilities.invokeLater(() -> mostrarError(
                     "Demasiados intentos. Espera " + restantes + " s"));
             try {
                 Thread.sleep(1000);
             } catch (InterruptedException e) {
                 return;
             }
         }

         // Cuando acaba la espera, se puede volver a intentar
         SwingUtilities.invokeLater(() -> {
             intentosFallidos = 0;
             activarCampos(true);
             lblMensaje.setForeground(Color.GRAY);
             lblMensaje.setText("Ya puedes volver a intentarlo");
         });
     });

     hiloBloqueo.setDaemon(true); // si se cierra la aplicación, este hilo no la mantiene abierta
     hiloBloqueo.start();
 }

 private void activarCampos(boolean activo) {
     txtUsuario.setEnabled(activo);
     txtContrasena.setEnabled(activo);
     btnEntrar.setEnabled(activo);
     btnCrearCuenta.setEnabled(activo);
 }

 private void crearCuenta() {
     DialogoRegistro dialogo = new DialogoRegistro(this);
     dialogo.setVisible(true);

     // Si se ha creado la cuenta, dejamos escrito el usuario para que solo falte la contraseña
     String nuevoUsuario = dialogo.getUsuarioCreado();
     if (nuevoUsuario != null) {
         txtUsuario.setText(nuevoUsuario);
         txtContrasena.setText("");
         txtContrasena.requestFocus();
         lblMensaje.setForeground(new Color(35, 135, 85));
         lblMensaje.setText("Cuenta creada. Ya puedes iniciar sesión");
     }
 }

 private void mostrarError(String texto) {
     lblMensaje.setForeground(new Color(190, 40, 40));
     lblMensaje.setText(texto);
 }
}