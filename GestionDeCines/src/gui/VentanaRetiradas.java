package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import db.ConsultasBD;
import db.PeliculasBD;

//Ventana (solo para programadores) con las películas retiradas de la cartelera.
//Permite ver lo que vendieron y volver a ponerlas en cartelera.
public class VentanaRetiradas extends JDialog {

 private static final long serialVersionUID = 1L;

 private JTable tabla;
 private DefaultTableModel modelo;
 private ArrayList<Object[]> retiradas;

 private boolean hayCambios = false; // true si se ha reactivado alguna película

 public VentanaRetiradas(JFrame padre) {
     super(padre, "Películas retiradas", true);
     setSize(750, 400);
     setLocationRelativeTo(padre);
     setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
     setLayout(new BorderLayout(10, 10));

     JLabel explicacion = new JLabel(
             "Estas películas ya no están en cartelera, pero sus ventas se conservan.");
     explicacion.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
     add(explicacion, BorderLayout.NORTH);

     String[] columnas = {"Título", "Director", "Género", "Entradas vendidas", "Recaudación"};

     // Modelo de tabla en el que no se puede editar ninguna celda
     modelo = new DefaultTableModel(columnas, 0) {
         private static final long serialVersionUID = 1L;

         @Override
         public boolean isCellEditable(int fila, int columna) {
             return false;
         }
     };

     tabla = new JTable(modelo);
     tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
     tabla.setRowHeight(25);

     JScrollPane scroll = new JScrollPane(tabla);
     scroll.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
     add(scroll, BorderLayout.CENTER);

     JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
     JButton btnReactivar = new JButton("Volver a cartelera");
     JButton btnCerrar = new JButton("Cerrar");
     panelBotones.add(btnReactivar);
     panelBotones.add(btnCerrar);
     add(panelBotones, BorderLayout.SOUTH);

     btnReactivar.addActionListener(e -> reactivarSeleccionada());
     btnCerrar.addActionListener(e -> dispose());

     cargarTabla();
 }

 // Lee de la base de datos las películas retiradas y rellena la tabla
 private void cargarTabla() {
     modelo.setRowCount(0);

     try {
         retiradas = ConsultasBD.obtenerPeliculasRetiradas();

         for (Object[] fila : retiradas) {
             modelo.addRow(new Object[] {
                 fila[1],                                  // título
                 fila[2],                                  // director
                 fila[3],                                  // género
                 fila[4],                                  // entradas vendidas
                 String.format("%.2f €", (Double) fila[5]) // recaudación
             });
         }

     } catch (SQLException ex) {
         JOptionPane.showMessageDialog(this,
                 "Error al cargar las películas retiradas:\n" + ex.getMessage(),
                 "Error de base de datos", JOptionPane.ERROR_MESSAGE);
     }
 }

 private void reactivarSeleccionada() {
     int fila = tabla.getSelectedRow();

     if (fila == -1) {
         JOptionPane.showMessageDialog(this, "Selecciona primero una película de la tabla.",
                 "Aviso", JOptionPane.WARNING_MESSAGE);
         return;
     }

     int id = (Integer) retiradas.get(fila)[0];
     String titulo = (String) retiradas.get(fila)[1];

     int respuesta = JOptionPane.showConfirmDialog(this,
             "¿Volver a poner '" + titulo + "' en la cartelera?",
             "Confirmar", JOptionPane.YES_NO_OPTION);

     if (respuesta != JOptionPane.YES_OPTION) {
         return;
     }

     try {
         PeliculasBD.reactivarPelicula(id);
         hayCambios = true;
         JOptionPane.showMessageDialog(this, "'" + titulo + "' vuelve a estar en cartelera.");
         cargarTabla();

     } catch (SQLException ex) {
         JOptionPane.showMessageDialog(this,
                 "No se ha podido reactivar la película:\n" + ex.getMessage(),
                 "Error de base de datos", JOptionPane.ERROR_MESSAGE);
     }
 }

 // La ventana principal lo usa para saber si tiene que recargar la cartelera
 public boolean hayCambios() {
     return hayCambios;
 }
}