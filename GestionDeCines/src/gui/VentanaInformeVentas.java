
package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import db.ConsultasBD;
import domain.Pelicula;

public class VentanaInformeVentas extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel panelEstadisticas;
    private JPanel panelPeliculas;
    private JCheckBox chkRetiradas;

    private Color azulOscuro = new Color(31, 45, 65);
    private Color azul = new Color(45, 115, 190);
    private Color fondo = new Color(242, 245, 249);

    public VentanaInformeVentas() {

        setTitle("Gestión de Cines - Informe de ventas");
        setSize(950, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel principal = new JPanel(new BorderLayout(0, 15));
        principal.setBackground(fondo);

        // CABECERA

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(azulOscuro);
        cabecera.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel titulo = new JLabel("INFORME DE VENTAS");
        titulo.setFont(new Font("Arial", Font.BOLD, 24));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel("Estadísticas de entradas y recaudación");
        subtitulo.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitulo.setForeground(new Color(205, 215, 230));

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);

        textos.add(titulo);
        textos.add(Box.createVerticalStrut(5));
        textos.add(subtitulo);

        JButton botonActualizar = new JButton("Actualizar");
        botonActualizar.setFont(new Font("Arial", Font.BOLD, 13));
        botonActualizar.setBackground(azul);
        botonActualizar.setForeground(Color.WHITE);
        botonActualizar.setFocusPainted(false);

        botonActualizar.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                cargarInforme();
            }
        });

        chkRetiradas = new JCheckBox("Mostrar películas retiradas", true);
        chkRetiradas.setOpaque(false);
        chkRetiradas.setForeground(Color.WHITE);
        chkRetiradas.addActionListener(e -> cargarInforme());

        JPanel panelDerecho = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        panelDerecho.setOpaque(false);
        panelDerecho.add(chkRetiradas);
        panelDerecho.add(botonActualizar);

        cabecera.add(textos, BorderLayout.WEST);
        cabecera.add(panelDerecho, BorderLayout.EAST);

        principal.add(cabecera, BorderLayout.NORTH);



        JPanel contenido = new JPanel(new BorderLayout(0, 20));
        contenido.setBackground(fondo);
        contenido.setBorder(BorderFactory.createEmptyBorder(5, 25, 20, 25));

        panelEstadisticas = new JPanel(new GridLayout(1, 3, 15, 0));
        panelEstadisticas.setBackground(fondo);

        contenido.add(panelEstadisticas, BorderLayout.NORTH);

        panelPeliculas = new JPanel();
        panelPeliculas.setLayout(new BoxLayout(panelPeliculas, BoxLayout.Y_AXIS));
        panelPeliculas.setBackground(fondo);

        JScrollPane scroll = new JScrollPane(panelPeliculas);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        contenido.add(scroll, BorderLayout.CENTER);

        principal.add(contenido, BorderLayout.CENTER);

        add(principal);

        cargarInforme();
    }

    // CONSULTAR DATOS DE LA BASE DE DATOS

    private void cargarInforme() {

        try {

        	ArrayList<Object[]> informe = ConsultasBD.obtenerInformeVentas(chkRetiradas.isSelected());
            ArrayList<Pelicula> peliculas = ConsultasBD.obtenerTodasLasPeliculas();

            int totalEntradas = 0;
            double totalRecaudacion = 0;
            double mayorRecaudacion = 0;

            for (Object[] fila : informe) {

                int entradas = ((Number) fila[1]).intValue();
                double recaudacion = ((Number) fila[2]).doubleValue();

                totalEntradas += entradas;
                totalRecaudacion += recaudacion;

                if (recaudacion > mayorRecaudacion) {
                    mayorRecaudacion = recaudacion;
                }
            }

            // ACTUALIZAR ESTADISTICAS

            panelEstadisticas.removeAll();

            panelEstadisticas.add(crearEstadistica(
                    "ENTRADAS VENDIDAS",
                    String.valueOf(totalEntradas)
            ));

            panelEstadisticas.add(crearEstadistica(
                    "RECAUDACIÓN TOTAL",
                    formatearPrecio(totalRecaudacion)
            ));

            panelEstadisticas.add(crearEstadistica(
                    "PELÍCULAS",
                    String.valueOf(informe.size())
            ));

            // ACTUALIZAR LISTADO DE PELICULAS

            panelPeliculas.removeAll();

            JLabel tituloListado = new JLabel("Ventas por película");
            tituloListado.setFont(new Font("Arial", Font.BOLD, 19));
            tituloListado.setForeground(azulOscuro);
            tituloListado.setAlignmentX(LEFT_ALIGNMENT);

            panelPeliculas.add(tituloListado);
            panelPeliculas.add(Box.createVerticalStrut(15));

            for (Object[] fila : informe) {

                String titulo = (String) fila[0];
                int entradas = ((Number) fila[1]).intValue();
                double recaudacion = ((Number) fila[2]).doubleValue();
                boolean activa = (Boolean) fila[3];
                
                Pelicula peliculaEncontrada = null;

                for (Pelicula pelicula : peliculas) {

                    if (pelicula.getTitulo().equals(titulo)) {
                        peliculaEncontrada = pelicula;
                        break;
                    }
                }

                JPanel tarjeta = crearTarjetaPelicula(
                        peliculaEncontrada,
                        titulo,
                        entradas,
                        recaudacion,
                        mayorRecaudacion,
                        activa
                );

                panelPeliculas.add(tarjeta);
                panelPeliculas.add(Box.createVerticalStrut(12));
            }

            panelEstadisticas.revalidate();
            panelEstadisticas.repaint();

            panelPeliculas.revalidate();
            panelPeliculas.repaint();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error al consultar el informe de ventas: " + e.getMessage(),
                    "Error de base de datos",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // TARJETAS DE ESTADISTICAS SUPERIORES

    private JPanel crearEstadistica(String nombre, String valor) {

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel etiqueta = new JLabel(nombre);
        etiqueta.setFont(new Font("Arial", Font.BOLD, 12));
        etiqueta.setForeground(new Color(110, 120, 135));

        JLabel cantidad = new JLabel(valor);
        cantidad.setFont(new Font("Arial", Font.BOLD, 25));
        cantidad.setForeground(azulOscuro);

        panel.add(etiqueta, BorderLayout.NORTH);
        panel.add(cantidad, BorderLayout.CENTER);

        return panel;
    }

    // TARJETA INDIVIDUAL DE CADA PELICULA

    private JPanel crearTarjetaPelicula(
            Pelicula pelicula,
            String titulo,
            int entradas,
            double recaudacion,
            double mayorRecaudacion,
            boolean activa) {

        JPanel tarjeta = new JPanel(new BorderLayout(20, 0));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 20));

        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 145));
        tarjeta.setPreferredSize(new Dimension(800, 145));
        tarjeta.setAlignmentX(LEFT_ALIGNMENT);

        // CARTEL DE LA PELICULA

        JLabel cartel = cargarCartel(pelicula);
        tarjeta.add(cartel, BorderLayout.WEST);

        // INFORMACION DE LA PELICULA

        JPanel informacion = new JPanel();
        informacion.setOpaque(false);
        informacion.setLayout(new BoxLayout(informacion, BoxLayout.Y_AXIS));

        JLabel nombre = new JLabel(titulo);
        nombre.setFont(new Font("Arial", Font.BOLD, 17));
        nombre.setForeground(azulOscuro);
        nombre.setAlignmentX(LEFT_ALIGNMENT);
       
        if (!activa) {
            nombre.setText(titulo + "  (retirada)");
            nombre.setForeground(Color.GRAY);
        }

        JLabel ventas = new JLabel("Entradas vendidas: " + entradas);
        ventas.setFont(new Font("Arial", Font.PLAIN, 13));
        ventas.setForeground(new Color(90, 100, 115));
        ventas.setAlignmentX(LEFT_ALIGNMENT);

        JLabel dinero = new JLabel("Recaudación: " + formatearPrecio(recaudacion));
        dinero.setFont(new Font("Arial", Font.BOLD, 15));
        dinero.setForeground(new Color(35, 135, 85));
        dinero.setAlignmentX(LEFT_ALIGNMENT);

        // BARRA COMPARATIVA DE RECAUDACION

        int porcentaje = 0;

        if (mayorRecaudacion > 0) {
            porcentaje = (int) Math.round(
                    recaudacion * 100.0 / mayorRecaudacion
            );
        }

        JProgressBar barra = new JProgressBar(0, 100);
        barra.setValue(porcentaje);
        barra.setForeground(azul);
        barra.setBackground(new Color(225, 232, 240));
        barra.setPreferredSize(new Dimension(300, 12));
        barra.setMaximumSize(new Dimension(Integer.MAX_VALUE, 12));
        barra.setAlignmentX(LEFT_ALIGNMENT);
        barra.setStringPainted(false);

        informacion.add(nombre);
        informacion.add(Box.createVerticalStrut(10));
        informacion.add(ventas);
        informacion.add(Box.createVerticalStrut(5));
        informacion.add(dinero);
        informacion.add(Box.createVerticalStrut(15));
        informacion.add(barra);

        tarjeta.add(informacion, BorderLayout.CENTER);

        return tarjeta;
    }

    // CARGAR EL CARTEL DE LA PELICULA


    // IAG (herramienta: ChatGPT)
    // ADAPTADO: utilizar las mismas rutas que RendererCartelera
    private JLabel cargarCartel(Pelicula pelicula) {

        JLabel etiqueta = new JLabel("Sin cartel", SwingConstants.CENTER);
        etiqueta.setPreferredSize(new Dimension(80, 110));
        etiqueta.setForeground(Color.GRAY);

        if (pelicula == null || pelicula.getCartel() == null) {
            return etiqueta;
        }

        String archivo = pelicula.getCartel();

        String ruta = "/images/carteles/" + archivo;

        ImageIcon icono = null;

        // Buscar la imagen como recurso del proyecto
        URL url = RendererCartelera.class.getResource(ruta);

        if (url != null) {
            icono = new ImageIcon(url);
        } else {

            // Buscar dentro de la carpeta resources
            File fichero = new File("resources" + ruta);

            if (fichero.exists()) {
                icono = new ImageIcon(fichero.getPath());
            }
        }

        if (icono != null && icono.getIconWidth() > 0) {

            Image imagen = icono.getImage().getScaledInstance(
                    80, 110, Image.SCALE_SMOOTH
            );

            etiqueta.setIcon(new ImageIcon(imagen));
            etiqueta.setText("");
        }

        return etiqueta;
    }


    // FORMATO DE DINERO

    private String formatearPrecio(double cantidad) {

        return String.format(
                Locale.of("es", "ES"),
                "%.2f €",
                cantidad
        );
    }
}
