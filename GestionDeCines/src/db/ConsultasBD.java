package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import domain.Pelicula;
import domain.Genero;
import domain.Clasificacion;
import domain.Sala;
import domain.Sesion;
import domain.EstadoButaca;

public class ConsultasBD {

    public static ArrayList<Pelicula> obtenerPeliculas() throws SQLException {

        ArrayList<Pelicula> peliculas = new ArrayList<>();

        Connection con = GestorBD.getConexion();

        String sql = "SELECT * FROM PELICULA";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int id = rs.getInt("id");
                String titulo = rs.getString("titulo");
                String director = rs.getString("director");
                int duracion = rs.getInt("duracion");

                Genero genero = Genero.valueOf(rs.getString("genero"));

                Clasificacion clasificacion =
                        Clasificacion.valueOf(rs.getString("clasificacion"));

                String cartel = rs.getString("cartel");

                Pelicula pelicula = new Pelicula(
                        id, titulo, director, duracion,
                        genero, clasificacion, cartel);

                peliculas.add(pelicula);
            }
        }

        return peliculas;
    }
    
  public static ArrayList<Sala> obtenerSalas() throws SQLException {

      ArrayList<Sala> salas = new ArrayList<>();

      Connection con = GestorBD.getConexion();

      String sql = "SELECT * FROM SALA";

      try (PreparedStatement ps = con.prepareStatement(sql);
           ResultSet rs = ps.executeQuery()) {

          while (rs.next()) {

              int numero = rs.getInt("numero");
              int filas = rs.getInt("filas");
              int columnas = rs.getInt("columnas");

              Sala sala = new Sala(numero, filas, columnas);

              salas.add(sala);
          }
      }

      return salas;
  }
  
	public static ArrayList<Sesion> obtenerSesiones() throws SQLException {
	
	    ArrayList<Sesion> sesiones = new ArrayList<>();
	
	    Connection con = GestorBD.getConexion();
	
	    String sql = "SELECT SESION.id, SESION.fecha, SESION.hora, SESION.precio, "
	            + "PELICULA.id AS id_pelicula, PELICULA.titulo, PELICULA.director, "
	            + "PELICULA.duracion, PELICULA.genero, PELICULA.clasificacion, PELICULA.cartel, "
	            + "SALA.numero, SALA.filas, SALA.columnas "
	            + "FROM SESION "
	            + "JOIN PELICULA ON SESION.id_pelicula = PELICULA.id "
	            + "JOIN SALA ON SESION.num_sala = SALA.numero";
	
	    try (PreparedStatement ps = con.prepareStatement(sql);
	         ResultSet rs = ps.executeQuery()) {
	
	        while (rs.next()) {
	
	            // Datos de la pelicula
	            int idPelicula = rs.getInt("id_pelicula");
	            String titulo = rs.getString("titulo");
	            String director = rs.getString("director");
	            int duracion = rs.getInt("duracion");
	
	            Genero genero = Genero.valueOf(rs.getString("genero"));
	
	            Clasificacion clasificacion =
	                    Clasificacion.valueOf(rs.getString("clasificacion"));
	
	            String cartel = rs.getString("cartel");

	            Pelicula pelicula = new Pelicula(
	                    idPelicula, titulo, director, duracion,
	                    genero, clasificacion, cartel);
	            
	            
	
	            // Datos de la sala
	            int numero = rs.getInt("numero");
	            int filas = rs.getInt("filas");
	            int columnas = rs.getInt("columnas");
	
	            Sala sala = new Sala(numero, filas, columnas);
	
	            // Datos de la sesion
	            int idSesion = rs.getInt("id");
	            String fecha = rs.getString("fecha");
	            String hora = rs.getString("hora");
	            double precio = rs.getDouble("precio");
	
	            Sesion sesion = new Sesion(
	                    idSesion, pelicula, sala, fecha, hora, precio);

	            obtenerButacasOcupadas(sesion);

	            sesiones.add(sesion);
	        }
	    }
	
	    return sesiones;
	}
	

    public static void obtenerButacasOcupadas(Sesion sesion) throws SQLException {

        Connection con = GestorBD.getConexion();

        String sql = "SELECT fila, columna FROM ENTRADA WHERE id_sesion = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, sesion.getId());

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    int fila = rs.getInt("fila");
                    int columna = rs.getInt("columna");

                    if (fila == Sesion.FILA_MOVILIDAD) {

                        // Las plazas PMR están en un array independiente
                        if (columna >= 0 && columna < Sesion.NUM_PLAZAS_MOVILIDAD) {
                            sesion.getPlazaMovilidad(columna).setEstado(EstadoButaca.OCUPADA);
                        }

                    } else if (fila >= 0 && fila < sesion.getSala().getFilas()
                            && columna >= 0 && columna < sesion.getSala().getColumnas()) {

                        // Butacas normales y VIP
                        sesion.getButaca(fila, columna).setEstado(EstadoButaca.OCUPADA);

                    }
                }
            }
        }
    }

	
	
	
    public static ArrayList<Object[]> obtenerInformeVentas() throws SQLException {

        ArrayList<Object[]> informe = new ArrayList<>();

        Connection con = GestorBD.getConexion();

        String sql = "SELECT PELICULA.titulo, "
                + "COUNT(ENTRADA.id) AS entradas_vendidas, "
                + "COALESCE(SUM(ENTRADA.precio), 0) AS recaudacion "
                + "FROM PELICULA "
                + "LEFT JOIN SESION ON PELICULA.id = SESION.id_pelicula "
                + "LEFT JOIN ENTRADA ON SESION.id = ENTRADA.id_sesion "
                + "GROUP BY PELICULA.id, PELICULA.titulo "
                + "ORDER BY PELICULA.titulo";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String titulo = rs.getString("titulo");
                int entradas = rs.getInt("entradas_vendidas");
                double recaudacion = rs.getDouble("recaudacion");

                Object[] fila = {titulo, entradas, recaudacion};

                informe.add(fila);
            }
        }

        return informe;
    }

}