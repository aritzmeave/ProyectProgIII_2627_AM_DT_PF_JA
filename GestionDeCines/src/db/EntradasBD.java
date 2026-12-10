package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import javax.swing.JOptionPane;

import domain.Butaca;
import domain.Sesion;

public class EntradasBD {

    /**
     * Guarda todas las butacas compradas en la tabla ENTRADA dentro de una transacción.
     * Si falla una, se deshacen todas con rollback().
     */
    public static boolean guardarEntradas(Sesion sesion, ArrayList<Butaca> listaButacas) {
    	String sql = "INSERT INTO ENTRADA (id_sesion, fila, columna, precio, fecha_compra) VALUES (?, ?, ?, ?, ?)";
        Connection con = GestorBD.getConexion();

        if (con == null) {
            JOptionPane.showMessageDialog(null,
                    "No hay conexión activa con la base de datos.",
                    "Error de Base de Datos",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }

        try {
            con.setAutoCommit(false); // Iniciamos la transacción

            try (PreparedStatement pst = con.prepareStatement(sql)) {
                for (Butaca butaca : listaButacas) {
                	pst.setInt(1, sesion.getId());
                	pst.setInt(2, butaca.getFila());
                	pst.setInt(3, butaca.getColumna());
                	pst.setDouble(4, sesion.getPrecio());
                	pst.setString(5, java.time.LocalDate.now().toString());
                	pst.executeUpdate();
                }
            }

            con.commit(); // Confirmamos todas las inserciones a la vez
            return true;

        } catch (SQLException e) {
            try {
                con.rollback(); // Si algo falla, deshacemos todo
            } catch (SQLException exRollback) {
                exRollback.printStackTrace();
            }

            JOptionPane.showMessageDialog(null,
                    "Error al guardar las entradas en la base de datos. Se ha cancelado la operación.\nDetalle: "
                            + e.getMessage(),
                    "Error en la compra",
                    JOptionPane.ERROR_MESSAGE);
            return false;

        } finally {
            try {
                con.setAutoCommit(true); // Restauramos el modo normal
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * (PARTE EXTRA) Obtiene el historial de entradas vendidas con película, sala, sesión y butaca.
     */
    public static ArrayList<Object[]> obtenerHistorialCompras() {
        ArrayList<Object[]> historial = new ArrayList<>();
        String sql = "SELECT e.id, s.id AS id_sesion, p.titulo, sa.numero, s.fecha, s.hora, e.fila, e.columna, e.precio "
                   + "FROM ENTRADA e "
                   + "JOIN SESION s ON e.id_sesion = s.id "
                   + "JOIN PELICULA p ON s.id_pelicula = p.id "
                   + "JOIN SALA sa ON s.num_sala = sa.numero "
                   + "ORDER BY e.id DESC";

        Connection con = GestorBD.getConexion();
        if (con == null) {
            return historial;
        }

        try (PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                int fila = rs.getInt("fila");
                int col = rs.getInt("columna");
                String textoButaca = (fila == Sesion.FILA_MOVILIDAD)
                        ? "PMR " + (col + 1)
                        : "Fila " + (fila + 1) + " - Asiento " + (col + 1);

                Object[] filaTabla = new Object[] {
                    rs.getInt("id"),
                    rs.getInt("id_sesion"),
                    rs.getString("titulo"),
                    "Sala " + rs.getInt("numero"),
                    rs.getString("fecha"),
                    rs.getString("hora"),
                    textoButaca,
                    rs.getDouble("precio"),
                    fila,
                    col
                };
                historial.add(filaTabla);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Error al consultar el historial de compras:\n" + e.getMessage(),
                    "Error de Base de Datos",
                    JOptionPane.ERROR_MESSAGE);
        }

        return historial;
    }

    /**
     * (PARTE EXTRA) Borra una entrada de la base de datos por su ID (devolución).
     */
    public static boolean devolverEntrada(int idEntrada) {
        String sql = "DELETE FROM ENTRADA WHERE id = ?";
        Connection con = GestorBD.getConexion();

        if (con == null) {
            return false;
        }

        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, idEntrada);
            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Error al devolver la entrada en la base de datos:\n" + e.getMessage(),
                    "Error al devolver",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}