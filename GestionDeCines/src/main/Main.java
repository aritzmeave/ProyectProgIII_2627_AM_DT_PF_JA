package main;

import java.sql.SQLException;

import javax.swing.JOptionPane;

import db.GestorBD;
import db.UsuariosBD;
import domain.DatosParaCines;
import domain.Usuario;
import gui.VentanaLogin;
import gui.VentanaPrincipal;

public class Main {

    public static void main(String[] args) {
        //Antes de abrir la ventana preparamos la base de datos:
        //nos conectamos, creamos las tablas (si no existen) y metemos los datos de prueba (si está vacía)
        try {
            GestorBD.conectar();
            GestorBD.crearTablas();
            GestorBD.cargarDatosIniciales();

            //Tabla de usuarios para el inicio de sesión
            UsuariosBD.crearTabla();
            UsuariosBD.cargarUsuariosIniciales();
        } catch (SQLException e) {
            //Si falla (por ejemplo, porque falta el .jar de SQLite), avisamos y no seguimos
            JOptionPane.showMessageDialog(null,
                    "No se ha podido preparar la base de datos:\n" + e.getMessage(),
                    "Error de base de datos", JOptionPane.ERROR_MESSAGE);
            return;
        }

        //Primero se inicia sesión. Si se cierra la ventana sin entrar, se acaba el programa
        Usuario usuario = VentanaLogin.pedirUsuario();

        if (usuario == null) {
            GestorBD.desconectar();
            System.exit(0);
        }

        try {
            DatosParaCines datos = new DatosParaCines();
            VentanaPrincipal ventana = new VentanaPrincipal(datos, usuario);
            ventana.setVisible(true);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar los datos: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}