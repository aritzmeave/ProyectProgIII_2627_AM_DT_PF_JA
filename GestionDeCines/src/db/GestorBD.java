package db;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// Clase que se encarga de la base de datos SQLite: conectarse, crear las tablas
// y meter los datos de prueba. Los demás la usan con GestorBD.getConexion().
public class GestorBD {

    // Carpeta y ruta del archivo de la base de datos
    private static final String CARPETA = "resources/db";
    private static final String URL = "jdbc:sqlite:" + CARPETA + "/cine.db";

    // Conexión única que comparte toda la aplicación
    private static Connection conexion;

    // Abre la conexión. Si el archivo cine.db no existe, SQLite lo crea vacío
    public static void conectar() throws SQLException {
        new File(CARPETA).mkdirs(); // crea la carpeta resources/db si no existe
        conexion = DriverManager.getConnection(URL);

        // En SQLite las claves foráneas vienen desactivadas: hay que activarlas en cada conexión
        try (Statement st = conexion.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
    }

    public static Connection getConexion() {
        return conexion;
    }

    // Cierra la conexión al salir de la aplicación
    public static void desconectar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException e) {
            System.out.println("Error al cerrar la base de datos: " + e.getMessage());
        }
    }

    // Crea las 4 tablas. "IF NOT EXISTS" hace que solo se creen la primera vez
    public static void crearTablas() throws SQLException {
        String sqlPelicula = "CREATE TABLE IF NOT EXISTS PELICULA ("
                + "id INTEGER PRIMARY KEY, "
                + "titulo TEXT NOT NULL, "
                + "director TEXT NOT NULL, "
                + "duracion INTEGER NOT NULL CHECK (duracion BETWEEN 1 AND 300), "
                + "genero TEXT NOT NULL, "
                + "clasificacion TEXT NOT NULL, "
                + "cartel TEXT, "
                + "activa INTEGER NOT NULL DEFAULT 1)"; // 1 = en cartelera, 0 = retirada"

        String sqlSala = "CREATE TABLE IF NOT EXISTS SALA ("
                + "numero INTEGER PRIMARY KEY, "
                + "filas INTEGER NOT NULL, "
                + "columnas INTEGER NOT NULL)";

        // Cada sesión apunta a una película y a una sala (claves foráneas).
        // ON DELETE CASCADE: si se borra la película, se borran también sus sesiones
        String sqlSesion = "CREATE TABLE IF NOT EXISTS SESION ("
                + "id INTEGER PRIMARY KEY, "
                + "id_pelicula INTEGER NOT NULL, "
                + "num_sala INTEGER NOT NULL, "
                + "fecha TEXT NOT NULL, "
                + "hora TEXT NOT NULL, "
                + "precio REAL NOT NULL CHECK (precio >= 0), "
                + "FOREIGN KEY (id_pelicula) REFERENCES PELICULA(id) ON DELETE CASCADE, "
                + "FOREIGN KEY (num_sala) REFERENCES SALA(numero))";

        // Cada entrada vendida apunta a su sesión.
        // UNIQUE impide vender dos veces la misma butaca en la misma sesión
        String sqlEntrada = "CREATE TABLE IF NOT EXISTS ENTRADA ("
                + "id INTEGER PRIMARY KEY, "
                + "id_sesion INTEGER NOT NULL, "
                + "fila INTEGER NOT NULL, "
                + "columna INTEGER NOT NULL, "
                + "precio REAL NOT NULL, "
                + "fecha_compra TEXT NOT NULL, "
                + "FOREIGN KEY (id_sesion) REFERENCES SESION(id) ON DELETE CASCADE, "
                + "UNIQUE (id_sesion, fila, columna))";

        // try-with-resources: el Statement se cierra solo al terminar
        try (Statement st = conexion.createStatement()) {
            st.executeUpdate(sqlPelicula);
            st.executeUpdate(sqlSala);
            st.executeUpdate(sqlSesion);
            st.executeUpdate(sqlEntrada);
        }
        anadirColumnaActivaSiFalta(); //Metodo al final del codigo
    }

    // Devuelve true si todavía no hay ninguna película guardada
    public static boolean estaVacia() throws SQLException {
        String sql = "SELECT COUNT(*) FROM PELICULA";

        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next(); // nos colocamos en la primera (y única) fila del resultado
            return rs.getInt(1) == 0;
        }
    }

    // Mete los datos de prueba, pero solo si la base de datos está vacía
    public static void cargarDatosIniciales() throws SQLException {
        if (!estaVacia()) {
            return;
        }

        // El género y la clasificación se guardan con el nombre del enum
        insertarPelicula(1, "Dune: Parte Dos", "Denis Villeneuve", 166, "CIENCIA_FICCION", "MAS_12", "dune.jpg");
        insertarPelicula(2, "Del revés 2", "Kelsey Mann", 96, "ANIMACION", "TP", "del_reves_2.jpg");
        insertarPelicula(3, "Oppenheimer", "Christopher Nolan", 180, "DRAMA", "MAS_12", "oppenheimer.jpg");
        insertarPelicula(4, "Gladiator II", "Ridley Scott", 148, "ACCION", "MAS_16", "gladiator_2.jpg");
        insertarPelicula(5, "Smile 2", "Parker Finn", 127, "TERROR", "MAS_18", "smile_2.jpg");
        insertarPelicula(6, "Robot salvaje", "Chris Sanders", 102, "ANIMACION", "TP", "robot_salvaje.jpg");

        insertarSala(1, 8, 10);
        insertarSala(2, 10, 12);
        insertarSala(3, 6, 8);

        // id sesión, id película, número de sala, fecha, hora, precio
        insertarSesion(1, 1, 1, "10/11/2026", "16:00", 7.50);
        insertarSesion(2, 2, 1, "10/11/2026", "19:00", 7.50);
        insertarSesion(3, 3, 1, "10/11/2026", "22:00", 9.00);
        insertarSesion(4, 4, 2, "10/11/2026", "16:00", 7.50);
        insertarSesion(5, 5, 2, "10/11/2026", "19:00", 7.50);
        insertarSesion(6, 6, 2, "10/11/2026", "22:00", 9.00);
        insertarSesion(7, 1, 3, "10/11/2026", "16:00", 7.50);
        insertarSesion(8, 2, 3, "10/11/2026", "19:00", 7.50);
        insertarSesion(9, 3, 3, "10/11/2026", "22:00", 9.00);
        insertarSesion(10, 4, 1, "11/11/2026", "16:00", 7.50);
        insertarSesion(11, 5, 1, "11/11/2026", "19:00", 7.50);
        insertarSesion(12, 6, 1, "11/11/2026", "22:00", 9.00);
        insertarSesion(13, 1, 2, "11/11/2026", "16:00", 7.50);
        insertarSesion(14, 2, 2, "11/11/2026", "19:00", 7.50);
        insertarSesion(15, 3, 2, "11/11/2026", "22:00", 9.00);
        insertarSesion(16, 4, 3, "11/11/2026", "16:00", 7.50);
        insertarSesion(17, 5, 3, "11/11/2026", "19:00", 7.50);
        insertarSesion(18, 6, 3, "11/11/2026", "22:00", 9.00);

        // Porcentaje de butacas ocupadas de cada sesión (la 1 al 20 %, la 2 al 95 %...)
        int[] porcentajes = {20, 95, 50, 0, 70, 100, 35, 92, 60, 10, 45, 80, 25, 98, 5, 40, 75, 30};
        for (int i = 0; i < porcentajes.length; i++) {
            ocuparButacasIniciales(i + 1, porcentajes[i]);
        }
    }

    // Inserta una película. Cada "?" se rellena después con setInt / setString
    private static void insertarPelicula(int id, String titulo, String director, int duracion,
                                         String genero, String clasificacion, String cartel) throws SQLException {
        String sql = "INSERT INTO PELICULA (id, titulo, director, duracion, genero, clasificacion, cartel) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, titulo);
            ps.setString(3, director);
            ps.setInt(4, duracion);
            ps.setString(5, genero);
            ps.setString(6, clasificacion);
            ps.setString(7, cartel);
            ps.executeUpdate();
        }
    }

    // Inserta una sala
    private static void insertarSala(int numero, int filas, int columnas) throws SQLException {
        String sql = "INSERT INTO SALA (numero, filas, columnas) VALUES (?, ?, ?)";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, numero);
            ps.setInt(2, filas);
            ps.setInt(3, columnas);
            ps.executeUpdate();
        }
    }

    // Inserta una sesión indicando el id de su película y el número de su sala
    private static void insertarSesion(int id, int idPelicula, int numSala, String fecha,
                                       String hora, double precio) throws SQLException {
        String sql = "INSERT INTO SESION (id, id_pelicula, num_sala, fecha, hora, precio) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, idPelicula);
            ps.setInt(3, numSala);
            ps.setString(4, fecha);
            ps.setString(5, hora);
            ps.setDouble(6, precio);
            ps.executeUpdate();
        }
    }

    // Guarda como vendidas, al azar, más o menos el porcentaje indicado de butacas de una sesión
    private static void ocuparButacasIniciales(int idSesion, int porcentaje) throws SQLException {
        int filas = 0;
        int columnas = 0;
        double precio = 0;

        // 1) Averiguamos el tamaño de la sala y el precio, uniendo SESION con SALA (JOIN)
        String sqlSala = "SELECT SALA.filas, SALA.columnas, SESION.precio "
                + "FROM SESION JOIN SALA ON SESION.num_sala = SALA.numero "
                + "WHERE SESION.id = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sqlSala)) {
            ps.setInt(1, idSesion);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    filas = rs.getInt("filas");
                    columnas = rs.getInt("columnas");
                    precio = rs.getDouble("precio");
                }
            }
        }

        // 2) Insertamos las entradas. Filas y columnas empiezan en 0, como en la clase Butaca
        String sql = "INSERT INTO ENTRADA (id_sesion, fila, columna, precio, fecha_compra) "
                + "VALUES (?, ?, ?, ?, ?)";

        // Transacción: o se guardan todas las entradas o ninguna
        conexion.setAutoCommit(false);
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            for (int f = 0; f < filas; f++) {
                for (int c = 0; c < columnas; c++) {
                    if (Math.random() * 100 < porcentaje) {
                        ps.setInt(1, idSesion);
                        ps.setInt(2, f);
                        ps.setInt(3, c);
                        ps.setDouble(4, precio);
                        ps.setString(5, "09/11/2026");
                        ps.executeUpdate();
                    }
                }
            }
            conexion.commit(); // todo ha ido bien: se guardan los cambios
        } catch (SQLException e) {
            conexion.rollback(); // algo ha fallado: se deshace todo
            throw e;
        } finally {
            conexion.setAutoCommit(true); // volvemos al modo normal
        }
    }

    // Borra todos los datos y vuelve a cargar los de prueba.
    // Se borra en este orden (de "hijas" a "madres") para respetar las claves foráneas
    public static void restablecerDatos() throws SQLException {
        try (Statement st = conexion.createStatement()) {
            st.executeUpdate("DELETE FROM ENTRADA");
            st.executeUpdate("DELETE FROM SESION");
            st.executeUpdate("DELETE FROM SALA");
            st.executeUpdate("DELETE FROM PELICULA");
        }
        cargarDatosIniciales();
    }
    
 // Las bases de datos creadas antes de este cambio no tienen la columna "activa".
    // Miramos las columnas de PELICULA y, si no está, la añadimos (todas quedan activas)
    private static void anadirColumnaActivaSiFalta() throws SQLException {
        boolean existe = false;

        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA table_info(PELICULA)")) {
            while (rs.next()) {
                if (rs.getString("name").equals("activa")) {
                    existe = true;
                }
            }
        }

        if (!existe) {
            try (Statement st = conexion.createStatement()) {
                st.executeUpdate("ALTER TABLE PELICULA ADD COLUMN activa INTEGER NOT NULL DEFAULT 1");
            }
        }
    }
}