
package db;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import domain.Pelicula;
import domain.Sesion;

public class PeliculasBD {

    public static void insertarPelicula(Pelicula pelicula)
            throws SQLException {

        Connection con = GestorBD.getConexion();

        String sql = "INSERT INTO PELICULA "
                + "(id, titulo, director, duracion, genero, clasificacion, cartel) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, pelicula.getId());
            ps.setString(2, pelicula.getTitulo());
            ps.setString(3, pelicula.getDirector());
            ps.setInt(4, pelicula.getDuracion());
            ps.setString(5, pelicula.getGenero().name());
            ps.setString(6, pelicula.getClasificacion().name());
            ps.setString(7, pelicula.getCartel());

            ps.executeUpdate();
        }
    }


    public static void insertarSesion(Sesion sesion)
            throws SQLException {

        Connection con = GestorBD.getConexion();

        String sql = "INSERT INTO SESION "
                + "(id, id_pelicula, num_sala, fecha, hora, precio) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, sesion.getId());
            ps.setInt(2, sesion.getPelicula().getId());
            ps.setInt(3, sesion.getSala().getNumero());
            ps.setString(4, sesion.getFecha());
            ps.setString(5, sesion.getHora());
            ps.setDouble(6, sesion.getPrecio());

            ps.executeUpdate();
        }
    }

    public static void modificarPelicula(Pelicula pelicula)
            throws SQLException {

        Connection con = GestorBD.getConexion();

        String sql = "UPDATE PELICULA SET "
                + "titulo = ?, director = ?, duracion = ?, "
                + "genero = ?, clasificacion = ?, cartel = ? "
                + "WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, pelicula.getTitulo());
            ps.setString(2, pelicula.getDirector());
            ps.setInt(3, pelicula.getDuracion());
            ps.setString(4, pelicula.getGenero().name());
            ps.setString(5, pelicula.getClasificacion().name());
            ps.setString(6, pelicula.getCartel());
            ps.setInt(7, pelicula.getId());

            ps.executeUpdate();
        }
    }

    public static void borrarPelicula(int id)
            throws SQLException {

        Connection con = GestorBD.getConexion();

        String sql = "DELETE FROM PELICULA WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            ps.executeUpdate();
        }
    }

 
    public static int siguienteIdPelicula()
            throws SQLException {

        Connection con = GestorBD.getConexion();

        String sql = "SELECT COALESCE(MAX(id), 0) + 1 FROM PELICULA";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getInt(1);
        }
    }

 
    public static int siguienteIdSesion()
            throws SQLException {

        Connection con = GestorBD.getConexion();

        String sql = "SELECT COALESCE(MAX(id), 0) + 1 FROM SESION";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getInt(1);
        }
    }
}
