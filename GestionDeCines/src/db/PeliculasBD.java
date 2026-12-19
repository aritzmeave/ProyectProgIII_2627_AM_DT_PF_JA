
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

    //Borrado logico: la película no se borra, solo se marca como retirada (activa = 0).
    // Asi sus sesiones y sus entradas vendidas se conservan para el informe de ventas
    public static void retirarPelicula(int id)
            throws SQLException {

        cambiarActiva(id, 0);
    }

    // Vuelve a poner en cartelera una pelicula retirada
    public static void reactivarPelicula(int id)
            throws SQLException {

        cambiarActiva(id, 1);
    }

    private static void cambiarActiva(int id, int activa)
            throws SQLException {

        Connection con = GestorBD.getConexion();

        String sql = "UPDATE PELICULA SET activa = ? WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, activa);
            ps.setInt(2, id);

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
