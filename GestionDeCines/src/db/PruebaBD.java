package db;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class PruebaBD {

    public static void main(String[] args) {
        try {
            GestorBD.conectar();
            GestorBD.crearTablas();
            GestorBD.cargarDatosIniciales();

            String[] tablas = {"PELICULA", "SALA", "SESION", "ENTRADA"};

            for (String tabla : tablas) {
                Statement st = GestorBD.getConexion().createStatement();
                ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tabla);
                rs.next();
                System.out.println(tabla + ": " + rs.getInt(1) + " filas");
                rs.close();
                st.close();
            }

            GestorBD.desconectar();
            System.out.println("Todo correcto");

        } catch (SQLException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
}