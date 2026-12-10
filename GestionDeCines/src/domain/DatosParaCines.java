package domain;

import java.util.ArrayList;
import java.sql.SQLException;

import javax.swing.JOptionPane;

import db.ConsultasBD;

public class DatosParaCines {
    private ArrayList<Pelicula> peliculas = new ArrayList<>();
    private ArrayList<Sala> salas = new ArrayList<>();
    private ArrayList<Sesion> sesiones = new ArrayList<>();

	  public DatosParaCines() {
	
	      try {
	
	          peliculas = ConsultasBD.obtenerPeliculas();
	
	          salas = ConsultasBD.obtenerSalas();
	
	          sesiones = ConsultasBD.obtenerSesiones();
	
	      } catch (SQLException e) {
	
	          JOptionPane.showMessageDialog(
	                  null,
	                  "Error al cargar los datos de la base de datos: "
	                          + e.getMessage(),
	                  "Error de base de datos",
	                  JOptionPane.ERROR_MESSAGE
	          );
	      }
	  }

    public ArrayList<Pelicula> getPeliculas() {
        return peliculas;
    }

    public ArrayList<Sala> getSalas() {
        return salas;
    }

    public ArrayList<Sesion> getSesiones() {
        return sesiones;
    }

} 