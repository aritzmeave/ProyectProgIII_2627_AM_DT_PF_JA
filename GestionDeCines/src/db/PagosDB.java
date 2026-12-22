
package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PagosBD {

    public static void crearTabla() throws SQLException {

        Connection con = GestorBD.getConexion();

        if (con == null || con.isClosed()) {
            throw new SQLException("No hay conexión con la base de datos.");
        }

        String sql = "CREATE TABLE IF NOT EXISTS PAGO_FALLIDO ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "fecha TEXT NOT NULL, "
                + "id_sesion INTEGER NOT NULL, "
                + "importe REAL NOT NULL, "
                + "codigo_error TEXT NOT NULL, "
                + "FOREIGN KEY (id_sesion) REFERENCES SESION(id) "
                + "ON DELETE CASCADE)";

        try (Statement st = con.createStatement()) {
            st.executeUpdate(sql);
        }
    }

    public static void registrarPagoFallido(
            int idSesion, double importe, String codigoError)
            throws SQLException {   
        Connection con = GestorBD.getConexion();
        if (con == null || con.isClosed()) {
            throw new SQLException("No hay conexión con la base de datos.");
        }

        String sql = "INSERT INTO PAGO_FALLIDO "
                + "(fecha, id_sesion, importe, codigo_error) "
                + "VALUES (?, ?, ?, ?)";

        DateTimeFormatter formato =  DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String fecha = LocalDateTime.now().format(formato);

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fecha);
            ps.setInt(2, idSesion);
            ps.setDouble(3, importe);
            ps.setString(4, codigoError);
            ps.executeUpdate();
        }
    }

    public static int contarPagosFallidosHoy() throws SQLException {
        Connection con = GestorBD.getConexion();

        if (con == null || con.isClosed()) {
            throw new SQLException("No hay conexión con la base de datos.");
        }

        String sql = "SELECT COUNT(*) FROM PAGO_FALLIDO " + "WHERE fecha LIKE ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, LocalDate.now().toString() + "%");
            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }
}
