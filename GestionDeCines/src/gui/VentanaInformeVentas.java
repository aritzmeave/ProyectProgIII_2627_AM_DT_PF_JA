
package gui;

import java.awt.BorderLayout;
import java.sql.SQLException;
import java.util.ArrayList;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import db.ConsultasBD;

//IAG (herramienta: ChatGPT)
//SIN CAMBIOS
public class VentanaInformeVentas extends JFrame {

    private static final long serialVersionUID = 1L;

    public VentanaInformeVentas() {

        setTitle("Informe de ventas");
        setSize(650, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        String[] columnas = {
                "Película", "Entradas vendidas", "Recaudación (€)"
        };

        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        JTable tabla = new JTable(modelo);

        try {

            ArrayList<Object[]> informe = ConsultasBD.obtenerInformeVentas();

            for (Object[] fila : informe) {
                modelo.addRow(fila);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error al consultar el informe de ventas: " + e.getMessage(),
                    "Error de base de datos",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        JScrollPane scroll = new JScrollPane(tabla);

        add(scroll, BorderLayout.CENTER);
    }
}
