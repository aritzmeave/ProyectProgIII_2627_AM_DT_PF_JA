package gui;

import java.awt.BorderLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import db.GestorBD;
import db.PeliculasBD;
import domain.DatosParaCines;
import domain.Pelicula;
import domain.Sesion;
import domain.Usuario;

//Ventana de películas retiradas y acceso al historial de compras)
public class VentanaPrincipal extends JFrame {
    private static final long serialVersionUID = 1L;

    private DatosParaCines datos;
    private Usuario usuario;          //quién ha iniciado sesión
    private JPanel panelCentral;
    private PanelCartelera cartelera;
    private JLabel lblResumen;
    private JLabel lblUsuario;
    private JLabel lblReloj;
    private HiloReloj hiloReloj;      //lo guardamos para poder pararlo al cerrar sesión

    public VentanaPrincipal(DatosParaCines datos, Usuario usuario) {
        this.datos = datos;
        this.usuario = usuario;

        setTitle("Gestion de Cines");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {
                confirmarSalida();
            }
        });

        // ----- MENÚ -----
        JMenuBar barraMenu = new JMenuBar();

        JMenu menuArchivo = new JMenu("Archivo");
        JMenuItem itemRestablecer = new JMenuItem("Restablecer datos");
        JMenuItem itemCerrarSesion = new JMenuItem("Cerrar sesión");
        JMenuItem itemSalir = new JMenuItem("Salir");

        JMenu menuPeliculas = new JMenu("Peliculas");
        JMenuItem itemNuevaPelicula = new JMenuItem("Nueva película");
        JMenuItem itemEditarPelicula = new JMenuItem("Editar película");
        JMenuItem itemEliminarPelicula = new JMenuItem("Retirar película de cartelera");
        JMenuItem itemRetiradas = new JMenuItem("Películas retiradas");

        JMenu menuAyuda = new JMenu("Ayuda");
        JMenuItem itemAcercaDe = new JMenuItem("Acerca de");
        JMenuItem itemInformeVentas = new JMenuItem("Informe de ventas");
        JMenuItem itemHistorial = new JMenuItem("Historial de compras");

        //Lo que ven todos los usuarios
        menuArchivo.add(itemCerrarSesion);
        menuArchivo.add(itemSalir);
        menuAyuda.add(itemAcercaDe);
        barraMenu.add(menuArchivo);

        //Lo que solo ve el programador: editar películas, restablecer datos, informe e historial
        if (usuario.isProgramador()) {
            menuArchivo.add(itemRestablecer, 0);
            menuArchivo.insertSeparator(1);

            menuPeliculas.add(itemNuevaPelicula);
            menuPeliculas.add(itemEditarPelicula);
            menuPeliculas.add(itemEliminarPelicula);
            menuPeliculas.addSeparator();
            menuPeliculas.add(itemRetiradas);
            barraMenu.add(menuPeliculas);

            menuAyuda.add(itemInformeVentas);
            menuAyuda.add(itemHistorial);
        }

        barraMenu.add(menuAyuda);
        setJMenuBar(barraMenu);

        // ----- CARTELERA -----
        panelCentral = new JPanel(new BorderLayout());
        cartelera = new PanelCartelera(datos.getSesiones());
        prepararClicDerecho();
        prepararTeclaSupr();
        panelCentral.add(cartelera, BorderLayout.CENTER);
        add(panelCentral, BorderLayout.CENTER);

        // ----- BARRA INFERIOR: resumen, usuario y reloj -----
        JPanel panelInferior = new JPanel(new BorderLayout());
        lblResumen = new JLabel();
        lblUsuario = new JLabel("Sesión: " + usuario, SwingConstants.CENTER);
        lblReloj = new JLabel();
        panelInferior.add(lblResumen, BorderLayout.WEST);
        panelInferior.add(lblUsuario, BorderLayout.CENTER);
        panelInferior.add(lblReloj, BorderLayout.EAST);
        add(panelInferior, BorderLayout.SOUTH);

        // ----- EVENTOS DEL MENÚ -----
        itemRestablecer.addActionListener(e -> restablecerDatos());
        itemCerrarSesion.addActionListener(e -> cerrarSesion());
        itemSalir.addActionListener(e -> confirmarSalida());
        itemNuevaPelicula.addActionListener(e -> nuevaPelicula());
        itemEditarPelicula.addActionListener(e -> editarPelicula());
        itemEliminarPelicula.addActionListener(e -> eliminarPeliculaSeleccionada());
        itemRetiradas.addActionListener(e -> verPeliculasRetiradas());
        itemAcercaDe.addActionListener(e -> acercaDe());

        itemInformeVentas.addActionListener(e -> {
            VentanaInformeVentas ventana = new VentanaInformeVentas();
            ventana.setVisible(true);
        });

        itemHistorial.addActionListener(e -> {
            VentanaHistorial ventana = new VentanaHistorial(datos);
            ventana.setVisible(true);
        });

        actualizarResumen();
        hiloReloj = new HiloReloj(lblReloj);
        hiloReloj.start();
    }

    public void setCartelera(JComponent componente) {
        panelCentral.removeAll();
        panelCentral.add(componente, BorderLayout.CENTER);
        panelCentral.revalidate();
        panelCentral.repaint();
    }

    public void actualizarResumen() {
        lblResumen.setText("Peliculas: " + datos.getPeliculas().size()
                + "  |  Sesiones: " + datos.getSesiones().size()
                + "  |  Salas: " + datos.getSalas().size());
    }

    public DatosParaCines getDatos() {
        return datos;
    }

    private void nuevaPelicula() {
        DialogoPelicula dialogo = new DialogoPelicula(this, datos);
        dialogo.setVisible(true);
        actualizarResumen();

        if (cartelera != null) {
            cartelera.actualizarTabla();
        }
    }

    private void editarPelicula() {
        Sesion sesion = cartelera.getSesionSeleccionada();

        if (sesion == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona una sesión para editar su película");
            return;
        }
        DialogoPelicula dialogo =
                new DialogoPelicula(this, datos, sesion);
        dialogo.setVisible(true);

        cartelera.actualizarTabla();
        actualizarResumen();
    }

    private void prepararClicDerecho() {
        //Los clientes no pueden editar películas, así que no tienen menú de clic derecho
        if (!usuario.isProgramador()) {
            return;
        }

        JPopupMenu menu = new JPopupMenu();
        JMenuItem editar = new JMenuItem("Editar película");
        editar.addActionListener(e -> editarPelicula());
        menu.add(editar);
        cartelera.getTabla().setComponentPopupMenu(menu);
        cartelera.getTabla().addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    int fila = cartelera.getTabla()
                            .rowAtPoint(e.getPoint());
                    if (fila >= 0) {
                        cartelera.getTabla()
                                .setRowSelectionInterval(fila, fila);
                    }
                }
            }
        });
    }

    private void eliminarPeliculaSeleccionada() {
        Sesion sesion = cartelera.getSesionSeleccionada();

        if (sesion == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona una sesión para retirar su película");
            return;
        }

        Pelicula pelicula = sesion.getPelicula();

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Retirar '" + pelicula.getTitulo() + "' de la cartelera?\n\n"
                        + "Sus sesiones dejarán de mostrarse, pero sus ventas\n"
                        + "se conservarán en el informe de ventas.",
                "Confirmar",
                JOptionPane.YES_NO_OPTION);

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        try {

            PeliculasBD.retirarPelicula(pelicula.getId());

            //Quitamos de la memoria sus sesiones y la película, para que desaparezcan de la cartelera
            for (int i = datos.getSesiones().size() - 1;
                    i >= 0; i--) {

                if (datos.getSesiones().get(i).getPelicula().getId() == pelicula.getId()) {
                    datos.getSesiones().remove(i);
                }
            }

            for (int i = datos.getPeliculas().size() - 1;
                    i >= 0; i--) {
                if (datos.getPeliculas().get(i).getId() == pelicula.getId()) {
                    datos.getPeliculas().remove(i);
                }
            }

            cartelera.actualizarTabla();
            actualizarResumen();
            JOptionPane.showMessageDialog(
                    this,
                    "Película retirada de la cartelera.\n"
                            + "Puedes volver a ponerla en Películas > Películas retiradas.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error al retirar la película:\n"
                            + ex.getMessage(),
                    "Error de base de datos",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void prepararTeclaSupr() {
        //La tecla Supr solo funciona para el programador
        if (!usuario.isProgramador()) {
            return;
        }

        cartelera.getTabla().addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DELETE) {
                    eliminarPeliculaSeleccionada();
                }
            }
        });
    }

    //Abre la ventana de películas retiradas. Si se ha reactivado alguna, recargamos la cartelera
    private void verPeliculasRetiradas() {
        VentanaRetiradas ventana = new VentanaRetiradas(this);
        ventana.setVisible(true);

        if (ventana.hayCambios()) {
            recargarCartelera();
        }
    }

    //Vuelve a leer los datos de la base de datos y crea la cartelera de nuevo
    private void recargarCartelera() {
        datos = new DatosParaCines();
        cartelera = new PanelCartelera(datos.getSesiones());
        prepararClicDerecho();
        prepararTeclaSupr();
        setCartelera(cartelera);
        actualizarResumen();
    }

    private void acercaDe() {
        JOptionPane.showMessageDialog(this, "Gestion de Cines\nProyecto de Programación III",
                "Acerca de", JOptionPane.INFORMATION_MESSAGE);
    }

    private void restablecerDatos() {
        int respuesta = JOptionPane.showConfirmDialog(this,
                "Se borrarán las compras y las películas nuevas,\n"
                        + "y se volverán a cargar los datos de prueba.\n\n¿Quieres continuar?",
                "Restablecer datos", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            GestorBD.restablecerDatos();
            recargarCartelera();

            JOptionPane.showMessageDialog(this, "Los datos se han restablecido correctamente.",
                    "Restablecer datos", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "No se han podido restablecer los datos:\n" + e.getMessage(),
                    "Error de base de datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    //Cierra esta ventana y vuelve a la de inicio de sesión sin salir del programa
    private void cerrarSesion() {
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Quieres cerrar la sesión de " + usuario.getNombre() + "?",
                "Cerrar sesión", JOptionPane.YES_NO_OPTION);

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        hiloReloj.interrupt(); // paramos el reloj de esta ventana
        dispose();

        Usuario nuevoUsuario = VentanaLogin.pedirUsuario();

        if (nuevoUsuario == null) {
            // Han cerrado el login sin entrar: salimos del programa
            GestorBD.desconectar();
            System.exit(0);
        }

        VentanaPrincipal nueva = new VentanaPrincipal(new DatosParaCines(), nuevoUsuario);
        nueva.setVisible(true);
    }

    private void confirmarSalida() {
        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Seguro que quieres salir?",
                "Confirmar salida",
                JOptionPane.YES_NO_OPTION
        );

        if (respuesta == JOptionPane.YES_OPTION) {
            GestorBD.desconectar();
            System.exit(0);
        }
    }
}