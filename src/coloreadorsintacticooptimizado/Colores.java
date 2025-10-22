package coloreadorsintacticooptimizado;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;

public class Colores {
    public static StyledDocument doc;
    public static Style azul, verde, naranja, morado, negro, error;

    public static void inicializar(JTextPane textPane) {
        doc = textPane.getStyledDocument();

        azul = textPane.addStyle("azul", null);
        StyleConstants.setForeground(azul, Color.BLUE);

        verde = textPane.addStyle("verde", null);
        StyleConstants.setForeground(verde, new Color(0,128,0));

        naranja = textPane.addStyle("naranja", null);
        StyleConstants.setForeground(naranja, Color.ORANGE);

        morado = textPane.addStyle("morado", null);
        StyleConstants.setForeground(morado, new Color(128,0,128));

        negro = textPane.addStyle("negro", null);
        StyleConstants.setForeground(negro, Color.BLACK);

        error = textPane.addStyle("error", null);
        StyleConstants.setForeground(error, Color.WHITE);
        StyleConstants.setBackground(error, Color.RED);
    }

    public static void actualizarColor(Style estilo, Color nuevoColor) {
        StyleConstants.setForeground(estilo, nuevoColor);
    }
}
