
package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import db.EntradasBD;
import domain.Butaca;
import domain.DatosParaCines;
import domain.EstadoButaca;
import domain.Sesion;

public class VentanaHistorial extends JFrame {
    private static final long serialVersionUID = 1L;
    private DatosParaCines datos;
    private JTable tabla;
    private DefaultTableModel modelo;
    private ArrayList<Object[]> registros;
    public VentanaHistorial(DatosParaCines datos) {
        this.datos = datos;
        setTitle("Historial de Compras");
        setSize(800, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        String[] columnas = {
                "Película", "Sala", "Fecha",
                "Hora", "Butaca", "Precio (€)"
        };
        modelo = new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        tabla.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(25);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        add(scroll, BorderLayout.CENTER);

        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        JButton btnVerTicket = new JButton("Ver ticket");
        JButton btnDevolver = new JButton("Devolver entrada");
        JButton btnCerrar = new JButton("Cerrar");
        btnVerTicket.addActionListener(e -> verTicket());
        btnDevolver.addActionListener(e -> devolverSeleccionada());
        btnCerrar.addActionListener(e -> dispose());
        panelSur.add(btnVerTicket);
        panelSur.add(btnDevolver);
        panelSur.add(btnCerrar);
        add(panelSur, BorderLayout.SOUTH);
        cargarDatosTabla();
    }

    private void cargarDatosTabla() {
        modelo.setRowCount(0);
        registros = EntradasBD.obtenerHistorialCompras();
        for (Object[] reg : registros) {
            modelo.addRow(new Object[] {
                    reg[2], reg[3], reg[4], reg[5], reg[6],
                    String.format("%.2f €", (Double) reg[7])
            });
        }
    }
    private void verTicket() {
        int filaSeleccionada = tabla.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona primero una entrada para ver su ticket.",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int filaModelo = tabla.convertRowIndexToModel(filaSeleccionada);
        Object[] registro = registros.get(filaModelo);
        int idSesion = (int) registro[1];
        int filaButaca = (int) registro[8];
        int columnaButaca = (int) registro[9];
        String pelicula = (String) registro[2];
        String sala = (String) registro[3];
        String fecha = (String) registro[4];
        String hora = (String) registro[5];
        String butaca = (String) registro[6];
        double precio = (Double) registro[7];

        String numeroTicket = "T-" + idSesion
                + "-" + filaButaca
                + "-" + columnaButaca;

        ArrayList<String> butacasTicket = new ArrayList<>();
        butacasTicket.add(butaca);

        DialogoTicket ticket = new DialogoTicket(
                this, numeroTicket,
                pelicula, sala, fecha, hora, butacasTicket, precio);
        ticket.setVisible(true);
    }

    private void devolverSeleccionada() {
        int filaSel = tabla.getSelectedRow();
        if (filaSel == -1) {
            JOptionPane.showMessageDialog(
                    this, "Selecciona primero una entrada de la tabla para devolverla.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this, "¿Seguro que quieres devolver esta entrada?",
                "Confirmar devolución", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }
        int filaModelo = tabla.convertRowIndexToModel(filaSel);
        Object[] reg = registros.get(filaModelo);
        int idEntrada = (int) reg[0];
        int idSesion = (int) reg[1];
        int filaButaca = (int) reg[8];
        int colButaca = (int) reg[9];

        if (EntradasBD.devolverEntrada(idEntrada)) {

            if (datos != null && datos.getSesiones() != null) {
                for (Sesion s : datos.getSesiones()) {
                    if (s.getId() == idSesion) {
                        Butaca b;
                        if (filaButaca == Sesion.FILA_MOVILIDAD) {
                            b = s.getPlazaMovilidad(colButaca);
                        } else {
                            b = s.getButaca(filaButaca, colButaca);
                        }
                        if (b != null) { b.setEstado(EstadoButaca.LIBRE);
                        }
                        break;
                    }
                }
            }

            JOptionPane.showMessageDialog(
                    this, "Entrada devuelta correctamente. " + "La butaca vuelve a estar libre.",
                    "Devolución completada", JOptionPane.INFORMATION_MESSAGE);
            
            cargarDatosTabla();
        }
    }
}
