package gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import db.UsuariosBD;

//Formulario para que un cliente nuevo se cree una cuenta desde la ventana de login
public class DialogoRegistro extends JDialog {

 private static final long serialVersionUID = 1L;

 private JTextField txtUsuario;
 private JPasswordField txtContrasena;
 private JPasswordField txtRepetir;

 private String usuarioCreado = null; // nombre del usuario creado, o null si se cancela

 public DialogoRegistro(JDialog padre) {
     super(padre, "Crear cuenta de cliente", true);
     setSize(380, 230);
     setLocationRelativeTo(padre);
     setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
     setLayout(new BorderLayout());

     JPanel formulario = new JPanel(new GridLayout(0, 2, 10, 10));
     formulario.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

     txtUsuario = new JTextField();
     txtContrasena = new JPasswordField();
     txtRepetir = new JPasswordField();

     formulario.add(new JLabel("Usuario:"));
     formulario.add(txtUsuario);
     formulario.add(new JLabel("Contraseña:"));
     formulario.add(txtContrasena);
     formulario.add(new JLabel("Repetir contraseña:"));
     formulario.add(txtRepetir);

     add(formulario, BorderLayout.CENTER);

     JPanel panelBotones = new JPanel();
     JButton btnCrear = new JButton("Crear cuenta");
     JButton btnCancelar = new JButton("Cancelar");
     panelBotones.add(btnCrear);
     panelBotones.add(btnCancelar);
     add(panelBotones, BorderLayout.SOUTH);

     btnCrear.addActionListener(e -> crear());
     btnCancelar.addActionListener(e -> dispose());
 }

 private void crear() {
     String usuario = txtUsuario.getText().trim();
     String contrasena = new String(txtContrasena.getPassword());
     String repetir = new String(txtRepetir.getPassword());

     // Comprobamos los datos uno a uno y avisamos del primer error que haya
     if (usuario.length() < 3 || usuario.contains(" ")) {
         mostrarError("El usuario debe tener al menos 3 caracteres y no puede tener espacios.");
         return;
     }
     if (contrasena.length() < 4) {
         mostrarError("La contraseña debe tener al menos 4 caracteres.");
         return;
     }
     if (!contrasena.equals(repetir)) {
         mostrarError("Las contraseñas no coinciden.");
         return;
     }

     try {
         if (UsuariosBD.existeUsuario(usuario)) {
             mostrarError("Ya existe un usuario llamado '" + usuario + "'.");
             return;
         }

         UsuariosBD.registrarCliente(usuario, contrasena);
         usuarioCreado = usuario;

         JOptionPane.showMessageDialog(this, "Cuenta de cliente creada correctamente.",
                 "Cuenta creada", JOptionPane.INFORMATION_MESSAGE);
         dispose();

     } catch (SQLException ex) {
         mostrarError("No se ha podido crear la cuenta:\n" + ex.getMessage());
     }
 }

 private void mostrarError(String texto) {
     JOptionPane.showMessageDialog(this, texto, "Datos incorrectos", JOptionPane.ERROR_MESSAGE);
 }

 public String getUsuarioCreado() {
     return usuarioCreado;
 }
}