package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import domain.Rol;
import domain.Usuario;

//Todo lo relacionado con la tabla USUARIO: crearla, comprobar el login y registrar clientes
public class UsuariosBD {

 // Crea la tabla USUARIO si todavía no existe
 public static void crearTabla() throws SQLException {
     String sql = "CREATE TABLE IF NOT EXISTS USUARIO ("
             + "usuario TEXT PRIMARY KEY, "
             + "contrasena TEXT NOT NULL, "
             + "rol TEXT NOT NULL)";

     try (Statement st = GestorBD.getConexion().createStatement()) {
         st.executeUpdate(sql);
     }
 }

 // Si no hay ningún usuario, crea uno de cada tipo para poder probar la aplicación
 public static void cargarUsuariosIniciales() throws SQLException {
     String sql = "SELECT COUNT(*) FROM USUARIO";

     try (Statement st = GestorBD.getConexion().createStatement();
          ResultSet rs = st.executeQuery(sql)) {
         rs.next();
         if (rs.getInt(1) > 0) {
             return;
         }
     }

     insertarUsuario("admin", "admin", Rol.PROGRAMADOR);
     insertarUsuario("cliente", "cliente", Rol.CLIENTE);
 }

 // Devuelve el usuario si el nombre y la contraseña son correctos, o null si no lo son
 public static Usuario comprobarLogin(String usuario, String contrasena) throws SQLException {
     String sql = "SELECT rol FROM USUARIO WHERE usuario = ? AND contrasena = ?";

     try (PreparedStatement ps = GestorBD.getConexion().prepareStatement(sql)) {
         ps.setString(1, usuario);
         ps.setString(2, contrasena);

         try (ResultSet rs = ps.executeQuery()) {
             if (rs.next()) {
                 Rol rol = Rol.valueOf(rs.getString("rol"));
                 return new Usuario(usuario, rol);
             }
         }
     }
     return null;
 }

 // Comprueba si ya hay alguien registrado con ese nombre de usuario
 public static boolean existeUsuario(String usuario) throws SQLException {
     String sql = "SELECT COUNT(*) FROM USUARIO WHERE usuario = ?";

     try (PreparedStatement ps = GestorBD.getConexion().prepareStatement(sql)) {
         ps.setString(1, usuario);

         try (ResultSet rs = ps.executeQuery()) {
             rs.next();
             return rs.getInt(1) > 0;
         }
     }
 }

 // Las cuentas nuevas que se crean desde el login siempre son de cliente
 public static void registrarCliente(String usuario, String contrasena) throws SQLException {
     insertarUsuario(usuario, contrasena, Rol.CLIENTE);
 }

 private static void insertarUsuario(String usuario, String contrasena, Rol rol) throws SQLException {
     Connection con = GestorBD.getConexion();
     String sql = "INSERT INTO USUARIO (usuario, contrasena, rol) VALUES (?, ?, ?)";

     try (PreparedStatement ps = con.prepareStatement(sql)) {
         ps.setString(1, usuario);
         ps.setString(2, contrasena);
         ps.setString(3, rol.name());
         ps.executeUpdate();
     }
 }
}