package coloreadorsintacticooptimizado;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;

/**
 * Clase Colores
 * -------------------
 * Esta clase administra todos los estilos de color usados por el componente de texto
 * en la interfaz principal del "Coloreador Sintáctico".
 *
 * Su propósito es centralizar la creación, inicialización y actualización de estilos
 * de color (basados en la clase {@link javax.swing.text.Style}) aplicables a un {@link JTextPane}.
 *
 * Todos los atributos son estáticos, lo que permite que otras clases (como Interfaz)
 * accedan y modifiquen los estilos sin necesidad de instanciar esta clase.
 */
public class Colores {

    // Documento de texto sobre el cual se aplicarán los estilos.
    public static StyledDocument doc;

    // Estilos de texto definidos para distintos tipos de tokens del código.
    public static Style azul, verde, naranja, morado, negro, error;

    /**
     * Inicializa los estilos de color dentro de un {@link JTextPane}.
     * Cada estilo se asocia a un color y se puede reutilizar para colorear
     * palabras reservadas, números, comentarios, cadenas, etc.
     *
     * @param textPane El componente JTextPane donde se aplicarán los estilos.
     */
    public static void inicializar(JTextPane textPane) {
        // Se obtiene el documento asociado al JTextPane
        doc = textPane.getStyledDocument();

        // ===============================
        // Definición de estilos y colores
        // ===============================

        // Estilo para palabras reservadas (ej. var, let, const...)
        azul = textPane.addStyle("azul", null);
        StyleConstants.setForeground(azul, Color.BLUE);

        // Estilo para cadenas (entre comillas, literales, etc.)
        verde = textPane.addStyle("verde", null);
        StyleConstants.setForeground(verde, new Color(0,128,0)); // Verde oscuro

        // Estilo para números (enteros y decimales)
        naranja = textPane.addStyle("naranja", null);
        StyleConstants.setForeground(naranja, Color.ORANGE);

        // Estilo para comentarios (// o /* ... */)
        morado = textPane.addStyle("morado", null);
        StyleConstants.setForeground(morado, new Color(128,0,128)); // Púrpura

        // Estilo por defecto (texto normal)
        negro = textPane.addStyle("negro", null);
        StyleConstants.setForeground(negro, Color.BLACK);

        // Estilo para errores léxicos o sintácticos detectados
        error = textPane.addStyle("error", null);
        StyleConstants.setForeground(error, Color.WHITE); // Texto blanco
        StyleConstants.setBackground(error, Color.RED);   // Fondo rojo para destacar errores
    }

    /**
     * Actualiza dinámicamente el color de texto (foreground) de un estilo existente.
     * Esto permite personalizar los colores de cada token sin necesidad de reinicializar
     * todos los estilos.
     *
     * @param estilo      El estilo a modificar (por ejemplo, Colores.azul)
     * @param nuevoColor  El nuevo color a aplicar al texto de ese estilo
     */
    public static void actualizarColor(Style estilo, Color nuevoColor) {
        StyleConstants.setForeground(estilo, nuevoColor);
    }
}
