
package gui;
import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Locale;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

public class GuardarTicket {
    public static void guardarTXT(
            Component padre, String numero, String contenido) {
        File archivo = elegirArchivo(padre, numero, "txt");
        if (archivo == null) {
            return;
        }
        try {
            Files.writeString(
                    archivo.toPath(),
                    contenido,
                    StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(
                    padre, "Ticket guardado en TXT correctamente.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    padre,
                    "No se pudo guardar el TXT:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void guardarCSV(
            Component padre, String numero, String pelicula,
            String sala, String fecha, String hora,
            List<String> butacas, double precio) {

        File archivo = elegirArchivo(padre, numero, "csv");

        if (archivo == null) {
            return;
        }

        StringBuilder contenido = new StringBuilder();
        contenido.append(
                "Ticket,Pelicula,Sala,Fecha,Hora,Butaca,Precio\n");
        for (String butaca : butacas) {

            contenido.append(csv(numero)).append(",")
                    .append(csv(pelicula)).append(",")
                    .append(csv(sala)).append(",")
                    .append(csv(fecha)).append(",")
                    .append(csv(hora)).append(",")
                    .append(csv(butaca)).append(",")
                    .append(String.format(
                            Locale.US, "%.2f", precio))
                    .append("\n");
        }
        try {
            Files.writeString(
                    archivo.toPath(),
                    contenido.toString(),
                    StandardCharsets.UTF_8);

            JOptionPane.showMessageDialog(
                    padre, "Ticket guardado en CSV correctamente.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    padre,
                    "No se pudo guardar el CSV:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    private static String csv(String texto) {
        return "\"" + texto.replace("\"", "\"\"") + "\"";
    }
    private static File elegirArchivo(
            Component padre, String numero, String extension) {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar ticket");
        selector.setSelectedFile(
                new File("ticket_" + numero + "." + extension));
        selector.setFileFilter(
                new FileNameExtensionFilter(
                        extension.toUpperCase(), extension));
        if (selector.showSaveDialog(padre)
                != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase(Locale.ROOT)
                .endsWith("." + extension)) {
            archivo = new File(
                    archivo.getParentFile(),
                    archivo.getName() + "." + extension);
        }
        if (archivo.exists()) {
            int respuesta = JOptionPane.showConfirmDialog(
                    padre,
                    "El archivo ya existe. ¿Quieres sustituirlo?",
                    "Confirmar",
                    JOptionPane.YES_NO_OPTION);
            if (respuesta != JOptionPane.YES_OPTION) {
                return null;
            }
        }
        return archivo;
    }
}
