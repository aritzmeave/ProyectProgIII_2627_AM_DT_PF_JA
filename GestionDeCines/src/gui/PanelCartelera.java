
package gui;

import java.util.HashMap;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.net.URL;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.ListSelectionModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableRowSorter;

import domain.Pelicula;
import domain.Sesion;

// IAG (herramienta: ChatGPT)
public class PanelCartelera extends JPanel {

    private static final long serialVersionUID = 1L;

    private JTable tablaSesiones;
    private ModeloTablaSesiones modelo;
    private HashMap<String, ImageIcon> carteles = new HashMap<>();
    private Color azulOscuro = new Color(31, 45, 65);
    private Color fondo = new Color(242, 245, 249);

    public PanelCartelera(List<Sesion> sesiones) {

        setLayout(new BorderLayout());
        setBackground(fondo);

        modelo = new ModeloTablaSesiones(sesiones);
        tablaSesiones = new JTable(modelo);

        // CONFIGURACION DE LA TABLA

        tablaSesiones.setRowHeight(125);
        tablaSesiones.setRowMargin(8);
        tablaSesiones.setShowGrid(false);
        tablaSesiones.setBackground(fondo);
        tablaSesiones.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        // Conservamos todas las columnas en el modelo,
        // pero mostramos una sola columna con toda la información.

        TableColumnModel columnas = tablaSesiones.getColumnModel();

        for (int i = columnas.getColumnCount() - 1; i > 0; i--) {
            columnas.removeColumn(columnas.getColumn(i));
        }

        tablaSesiones.getColumnModel().getColumn(0)
                .setCellRenderer(new RendererTarjeta());

        // Ocultamos la cabecera de la tabla
        tablaSesiones.setTableHeader(null);

        // DOBLE CLIC PARA COMPRAR ENTRADAS

        tablaSesiones.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                if (e.getClickCount() == 2) {

                    int fila = tablaSesiones.rowAtPoint(e.getPoint());

                    if (fila != -1) {

                        int filaModelo =
                                tablaSesiones.convertRowIndexToModel(fila);

                        Sesion sesion = modelo.getSesion(filaModelo);

                        VentanaButacas ventana = new VentanaButacas(sesion);

                        ventana.addWindowListener(new WindowAdapter() {

                            @Override
                            public void windowClosed(WindowEvent e) {
                                modelo.actualizarTabla();
                            }
                        });

                        ventana.setVisible(true);
                    }
                }
            }
        });

        // PANEL SUPERIOR

        JPanel panelSuperior = new JPanel(new BorderLayout(15, 5));
        panelSuperior.setBackground(azulOscuro);
        panelSuperior.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        JPanel panelTitulos = new JPanel(new GridLayout(2, 1));
        panelTitulos.setOpaque(false);

        JLabel titulo = new JLabel("CARTELERA");
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo =
                new JLabel("Películas y sesiones disponibles");

        subtitulo.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitulo.setForeground(new Color(205, 215, 230));

        panelTitulos.add(titulo);
        panelTitulos.add(subtitulo);

        panelSuperior.add(panelTitulos, BorderLayout.WEST);

        // BUSCADOR

        JPanel panelBuscador =
                new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));

        panelBuscador.setOpaque(false);

        JLabel lblBuscar = new JLabel("Buscar:");
        lblBuscar.setForeground(Color.WHITE);

        JTextField txtBuscar = new JTextField(17);
        txtBuscar.setPreferredSize(new Dimension(180, 30));

        panelBuscador.add(lblBuscar);
        panelBuscador.add(txtBuscar);

        panelSuperior.add(panelBuscador, BorderLayout.EAST);

        add(panelSuperior, BorderLayout.NORTH);

        // FILTRO DE BUSQUEDA

        TableRowSorter<ModeloTablaSesiones> sorter =
                new TableRowSorter<>(modelo);

        tablaSesiones.setRowSorter(sorter);

        txtBuscar.addKeyListener(new KeyAdapter() {

            @Override
            public void keyReleased(KeyEvent e) {

                String texto = txtBuscar.getText();

                if (texto.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter(
                            "(?i)" + java.util.regex.Pattern.quote(texto),
                            0
                    ));
                }
            }
        });

        // SCROLL

        JScrollPane scroll = new JScrollPane(tablaSesiones);
        scroll.setBorder(
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        );

        scroll.getViewport().setBackground(fondo);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(scroll, BorderLayout.CENTER);
    }

    // RENDERER: UNA TARJETA POR CADA SESION

    private class RendererTarjeta extends JPanel
            implements TableCellRenderer {

        private static final long serialVersionUID = 1L;

        public RendererTarjeta() {
            setLayout(new BorderLayout());
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable tabla, Object valor, boolean seleccionado,
                boolean tieneFoco, int fila, int columna) {

            removeAll();

            int filaModelo = tabla.convertRowIndexToModel(fila);
            Sesion sesion = modelo.getSesion(filaModelo);
            Pelicula pelicula = sesion.getPelicula();

            Color colorTarjeta = Color.WHITE;

            if (seleccionado) {
                colorTarjeta = new Color(225, 237, 250);
            }

            setBackground(fondo);
            setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));

            JPanel tarjeta = new JPanel(new BorderLayout(15, 0));
            tarjeta.setBackground(colorTarjeta);
            tarjeta.setBorder(
                    BorderFactory.createEmptyBorder(10, 15, 10, 15)
            );

            // CARTEL

            JLabel cartel = cargarCartel(pelicula);
            tarjeta.add(cartel, BorderLayout.WEST);

            // INFORMACION CENTRAL

            JPanel informacion = new JPanel();
            informacion.setLayout(
                    new BoxLayout(informacion, BoxLayout.Y_AXIS)
            );
            informacion.setBackground(colorTarjeta);

            JLabel nombre = new JLabel(pelicula.getTitulo());
            nombre.setFont(new Font("Arial", Font.BOLD, 16));
            nombre.setForeground(azulOscuro);

            JLabel genero = new JLabel(
                    pelicula.getGenero().toString()
                    + "  |  " + pelicula.getDuracion() + " min"
            );
            genero.setFont(new Font("Arial", Font.PLAIN, 12));
            genero.setForeground(new Color(100, 110, 125));


         JLabel clasificacion = new JLabel();
         clasificacion.setAlignmentX(Component.LEFT_ALIGNMENT);

         String archivoEdad = pelicula.getClasificacion().name().toLowerCase() + ".png";
         String rutaEdad = "/images/clasificacion/" + archivoEdad;

         ImageIcon iconoEdad = null;

         URL urlEdad = RendererCartelera.class.getResource(rutaEdad);

         if (urlEdad != null) {
             iconoEdad = new ImageIcon(urlEdad);
         } else {
             File ficheroEdad = new File("resources" + rutaEdad);

             if (ficheroEdad.exists()) {
                 iconoEdad = new ImageIcon(ficheroEdad.getPath());
             }
         }

         if (iconoEdad != null && iconoEdad.getIconWidth() > 0) {

             Image imagenEdad = iconoEdad.getImage().getScaledInstance(
                     32, 32, Image.SCALE_SMOOTH
             );

             clasificacion.setIcon(new ImageIcon(imagenEdad));

         } else {
             clasificacion.setText(pelicula.getClasificacion().toString());
         }

            JLabel sesionTexto = new JLabel(
                    "Sala " + sesion.getSala().getNumero()
                    + "  |  " + sesion.getFecha()
                    + "  |  " + sesion.getHora() + " h"
            );
            sesionTexto.setFont(new Font("Arial", Font.PLAIN, 12));

            informacion.add(nombre);
            informacion.add(javax.swing.Box.createVerticalStrut(7));
            informacion.add(genero);
            informacion.add(javax.swing.Box.createVerticalStrut(5));
            informacion.add(clasificacion);
            informacion.add(javax.swing.Box.createVerticalStrut(8));
            informacion.add(sesionTexto);

            tarjeta.add(informacion, BorderLayout.CENTER);

            // PRECIO Y OCUPACION A LA DERECHA

            JPanel panelDerecho = new JPanel();
            panelDerecho.setLayout(
                    new BoxLayout(panelDerecho, BoxLayout.Y_AXIS)
            );
            panelDerecho.setBackground(colorTarjeta);
            panelDerecho.setPreferredSize(new Dimension(145, 95));

            JLabel precio = new JLabel(
                    String.format("%.2f €", sesion.getPrecio())
            );
            precio.setFont(new Font("Arial", Font.BOLD, 17));
            precio.setForeground(azulOscuro);
            precio.setAlignmentX(Component.RIGHT_ALIGNMENT);

            int ocupacion = (int) Math.round(
                    sesion.getPorcentajeOcupacion()
            );

            JLabel lblOcupacion = new JLabel(
                    ocupacion + "% ocupado"
            );
            lblOcupacion.setFont(new Font("Arial", Font.PLAIN, 12));
            lblOcupacion.setAlignmentX(Component.RIGHT_ALIGNMENT);

            JProgressBar barra = new JProgressBar(0, 100);
            barra.setValue(ocupacion);
            barra.setPreferredSize(new Dimension(140, 10));
            barra.setMaximumSize(new Dimension(145, 10));
            barra.setAlignmentX(Component.RIGHT_ALIGNMENT);

            if (ocupacion > 90) {
                barra.setForeground(new Color(210, 75, 75));
            } else if (ocupacion >= 70) {
                barra.setForeground(new Color(225, 160, 60));
            } else {
                barra.setForeground(new Color(55, 145, 105));
            }

            JLabel indicacion = new JLabel("Doble clic para comprar");
            indicacion.setFont(new Font("Arial", Font.PLAIN, 10));
            indicacion.setForeground(Color.GRAY);
            indicacion.setAlignmentX(Component.RIGHT_ALIGNMENT);

            panelDerecho.add(precio);
            panelDerecho.add(javax.swing.Box.createVerticalStrut(12));
            panelDerecho.add(lblOcupacion);
            panelDerecho.add(javax.swing.Box.createVerticalStrut(5));
            panelDerecho.add(barra);
            panelDerecho.add(javax.swing.Box.createVerticalStrut(12));
            panelDerecho.add(indicacion);

            tarjeta.add(panelDerecho, BorderLayout.EAST);

            add(tarjeta, BorderLayout.CENTER);

            return this;
        }
    }

    // CARGAR CARTEL CON LA MISMA RUTA QUE RENDERERCARTELERA


private JLabel cargarCartel(Pelicula pelicula) {

    JLabel etiqueta = new JLabel("Sin cartel", SwingConstants.CENTER);
    etiqueta.setPreferredSize(new Dimension(65, 95));

    if (pelicula == null || pelicula.getCartel() == null) {
        return etiqueta;
    }

    String archivo = pelicula.getCartel();
    String ruta = "/images/carteles/" + archivo;

    // Comprobar si ya hemos cargado esta imagen
    if (carteles.containsKey(ruta)) {

        ImageIcon icono = carteles.get(ruta);

        if (icono != null) {
            etiqueta.setIcon(icono);
            etiqueta.setText("");
        }

        return etiqueta;
    }

    ImageIcon icono = null;
    ImageIcon original = null;

    URL url = RendererCartelera.class.getResource(ruta);

    if (url != null) {
        original = new ImageIcon(url);
    } else {

        File fichero = new File("resources" + ruta);

        if (fichero.exists()) {
            original = new ImageIcon(fichero.getPath());
        }
    }

    if (original != null && original.getIconWidth() > 0) {

        Image imagen = original.getImage().getScaledInstance(
                65, 95, Image.SCALE_SMOOTH
        );

        icono = new ImageIcon(imagen);
    }

    // Guardar el resultado para reutilizarlo
    carteles.put(ruta, icono);

    if (icono != null) {
        etiqueta.setIcon(icono);
        etiqueta.setText("");
    }

    return etiqueta;
}

    // METODOS ORIGINALES

    public JTable getTabla() {
        return tablaSesiones;
    }

    public Sesion getSesionSeleccionada() {

        int fila = tablaSesiones.getSelectedRow();

        if (fila == -1) {
            return null;
        }

        int filaModelo = tablaSesiones.convertRowIndexToModel(fila);

        return modelo.getSesion(filaModelo);
    }

    public void actualizarTabla() {
        modelo.fireTableDataChanged();
    }
}
