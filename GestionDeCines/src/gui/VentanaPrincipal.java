package gui;

import java.awt.BorderLayout;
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

import db.GestorBD;
import domain.DatosParaCines;


import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;

import domain.Sesion;


public class VentanaPrincipal extends JFrame {
    private static final long serialVersionUID = 1L;

    private DatosParaCines datos;
    private JPanel panelCentral;
    private PanelCartelera cartelera;
    private JLabel lblResumen;
    private JLabel lblReloj;

    public VentanaPrincipal(DatosParaCines datos) {
        this.datos = datos;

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

        JMenuBar barraMenu = new JMenuBar();

        JMenu menuArchivo = new JMenu("Archivo");
        // Opción para volver a dejar los datos como al principio
        JMenuItem itemRestablecer = new JMenuItem("Restablecer datos");
        JMenuItem itemSalir = new JMenuItem("Salir");
        menuArchivo.add(itemRestablecer);
        menuArchivo.addSeparator();
        menuArchivo.add(itemSalir);

        JMenu menuPeliculas = new JMenu("Peliculas");
        JMenuItem itemEditarPelicula =
                new JMenuItem("Editar película");

        menuPeliculas.add(itemEditarPelicula);



		JMenu menuAyuda = new JMenu("Ayuda");
		
		JMenuItem itemAcercaDe = new JMenuItem("Acerca de");
		
		JMenuItem itemInformeVentas = new JMenuItem("Informe de ventas");
		
		menuAyuda.add(itemAcercaDe);
		
		menuAyuda.add(itemInformeVentas);


        barraMenu.add(menuArchivo);
        barraMenu.add(menuPeliculas);
        barraMenu.add(menuAyuda);
        setJMenuBar(barraMenu);

        panelCentral = new JPanel(new BorderLayout());
        cartelera = new PanelCartelera(datos.getSesiones());
        prepararClicDerecho();
        panelCentral.add(cartelera, BorderLayout.CENTER);
        add(panelCentral, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new BorderLayout());
        lblResumen = new JLabel();
        lblReloj = new JLabel();
        panelInferior.add(lblResumen, BorderLayout.WEST);
        panelInferior.add(lblReloj, BorderLayout.EAST);
        add(panelInferior, BorderLayout.SOUTH);

        itemRestablecer.addActionListener(e -> restablecerDatos());
        itemSalir.addActionListener(e -> confirmarSalida());
        itemNuevaPelicula.addActionListener(e -> nuevaPelicula());
        itemEditarPelicula.addActionListener(e -> editarPelicula());
        itemAcercaDe.addActionListener(e -> acercaDe());

        itemInformeVentas.addActionListener(e -> {

            VentanaInformeVentas ventana = new VentanaInformeVentas();

            ventana.setVisible(true);

        });


        actualizarResumen();

        HiloReloj hiloReloj = new HiloReloj(lblReloj);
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
                    this, "Selecciona una sesión para editar su película");
            return;
        }

    private void prepararClicDerecho() {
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

        DialogoPelicula dialogo =
                new DialogoPelicula(this, datos, sesion);
        dialogo.setVisible(true);
        cartelera.actualizarTabla();
        actualizarResumen();
    }


    private void acercaDe() {
        JOptionPane.showMessageDialog(this, "Gestion de Cines\nProyecto de Programación III",
                "Acerca de", JOptionPane.INFORMATION_MESSAGE);
    }

    // Pregunta al usuario y, si acepta, borra todo de la base de datos y carga los datos de prueba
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

            // Volvemos a crear los datos y la cartelera para que la pantalla muestre lo nuevo
            datos = new DatosParaCines();
            cartelera = new PanelCartelera(datos.getSesiones());
            setCartelera(cartelera);
            actualizarResumen();

            JOptionPane.showMessageDialog(this, "Los datos se han restablecido correctamente.",
                    "Restablecer datos", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "No se han podido restablecer los datos:\n" + e.getMessage(),
                    "Error de base de datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void confirmarSalida() {
        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Seguro que quieres salir?",
                "Confirmar salida",
                JOptionPane.YES_NO_OPTION
        );

        if (respuesta == JOptionPane.YES_OPTION) {
            GestorBD.desconectar(); // cerramos la base de datos antes de salir
            System.exit(0);
        }
    }
}
