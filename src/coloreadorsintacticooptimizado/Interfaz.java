package coloreadorsintacticooptimizado;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.io.*;
import java.util.Properties;
import java.util.regex.*;

/**
 * Clase principal de la interfaz gráfica del "Coloreador Sintáctico".
 * Permite cargar, analizar, personalizar y exportar código con coloreado sintáctico.
 * Implementa una interfaz Swing con múltiples funcionalidades.
 */
public class Interfaz extends JFrame {

    // Componentes principales de la interfaz
    private JTextPane textPane;
    private JButton btnCargar, btnAnalizar, btnColores, btnExportar;

    // Nombre del archivo donde se guardan las preferencias de colores
    private final String ARCHIVO_COLORES = "colores.properties";

    /**
     * Constructor: inicializa la ventana, los botones y los listeners de acción.
     */
    public Interfaz() {
        setTitle("Coloreador Sintáctico");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900,600);
        setLocationRelativeTo(null); // Centra la ventana en pantalla

        textPane = new JTextPane();
        Colores.inicializar(textPane); // Inicializa los estilos de color en el JTextPane
        cargarColoresGuardados(); // Carga los colores guardados previamente
        JScrollPane scrollPane = new JScrollPane(textPane);

        // Inicialización de botones con íconos (emojis)
        btnCargar = new JButton("📂 Cargar Archivo");
        btnAnalizar = new JButton("🔍 Analizar");
        btnColores = new JButton("🎨 Colores");
        btnExportar = new JButton("🖨 Exportar HTML");

        // Panel superior con los botones
        JPanel panel = new JPanel();
        panel.add(btnCargar); panel.add(btnAnalizar); panel.add(btnColores); panel.add(btnExportar);
        add(panel, BorderLayout.NORTH); 
        add(scrollPane, BorderLayout.CENTER);

        // Asociar eventos a los botones mediante expresiones lambda
        btnCargar.addActionListener(e -> cargarArchivo());
        btnAnalizar.addActionListener(e -> colorearCodigo(textPane.getText(), textPane));
        btnColores.addActionListener(e -> selectorColores());
        btnExportar.addActionListener(e -> exportarHTML());
    }

    // ======================================================
    //        LÓGICA PRINCIPAL DEL ANALIZADOR SINTÁCTICO
    // ======================================================

    /**
     * Aplica el coloreado sintáctico sobre el texto ingresado en el JTextPane.
     * Usa expresiones regulares para identificar tipos de tokens.
     *
     * @param codigo   El texto fuente a analizar
     * @param textPane El JTextPane donde se mostrará el resultado coloreado
     */
    public static void colorearCodigo(String codigo, JTextPane textPane) {
        Colores.inicializar(textPane);
        StyledDocument doc = Colores.doc; // Documento donde se aplicarán los estilos

        try { doc.remove(0, doc.getLength()); } 
        catch (BadLocationException e) { e.printStackTrace(); }

        // Expresión regular que define los patrones para distintos tipos de tokens
        String regex =
            "(?<COMENTARIO>//.*?$|/\\*.*?\\*/)" +  // Comentarios simples o multilínea
            "|(?<CADENA>\"(\\\\.|[^\"])*\"|'(\\\\.|[^'])*'|`(\\\\.|[^`])*`)" + // Cadenas entre comillas o backticks
            "|(?<RESERVADA>\\b(var|let|const|if|else|for|while|return|function|class|true|false|null|undefined)\\b)" + // Palabras reservadas JS
            "|(?<NUMERO>\\b\\d+(\\.\\d+)?\\b)" + // Números enteros o decimales
            "|(?<AGRUPACION>[()\\[\\]{}])" + // Símbolos de agrupación
            "|(?<OPERADOR>[+\\-*/=<>!&|%]+)" + // Operadores lógicos y aritméticos
            "|(?<PUNTUACION>[;:,\\.])" + // Puntuación
            "|(?<IDENT>[a-zA-Z_][a-zA-Z0-9_]*)" + // Identificadores
            "|(?<ESPACIO>\\s+)" + // Espacios y saltos de línea
            "|(?<ERROR>.)"; // Cualquier otro carácter no reconocido

        Pattern pattern = Pattern.compile(regex, Pattern.MULTILINE | Pattern.DOTALL);
        Matcher matcher = pattern.matcher(codigo);

        int linea = 1, columna = 1;
        boolean hayError = false;

        // Recorre los tokens detectados por la expresión regular
        while (matcher.find()) {
            if (hayError) break; // Si se detectó un error, se detiene el análisis

            String token = matcher.group();
            Style estiloSwing = Colores.negro; // Estilo por defecto (texto normal)

            // Identificación del tipo de token y asignación de color correspondiente
            if (matcher.group("RESERVADA") != null) estiloSwing = Colores.azul;
            else if (matcher.group("NUMERO") != null) estiloSwing = Colores.naranja;
            else if (matcher.group("CADENA") != null) estiloSwing = Colores.verde;
            else if (matcher.group("COMENTARIO") != null) estiloSwing = Colores.morado;
            else if (matcher.group("ERROR") != null) {
                // Se encontró un carácter no reconocido
                estiloSwing = Colores.error;
                hayError = true;
                String mensajeError = "❌ Error en línea " + linea + ", columna " + columna + " → '" + token + "'";
                JOptionPane.showMessageDialog(null, mensajeError, "Error de análisis", JOptionPane.ERROR_MESSAGE);
            }

            // Inserta el token en el documento con su color correspondiente
            try { doc.insertString(doc.getLength(), token, estiloSwing); } 
            catch (BadLocationException e) { e.printStackTrace(); }

            // Actualiza la posición de línea y columna para mensajes de error
            int saltos = token.length() - token.replace("\n","").length();
            if (saltos > 0) { 
                linea += saltos; 
                columna = token.length() - token.lastIndexOf("\n"); 
            } else columna += token.length();
        }

        // Si no hubo errores, muestra mensaje de éxito
        if (!hayError)
            JOptionPane.showMessageDialog(null, 
                "✅ Análisis correcto. Líneas: " + (codigo.split("\n").length), 
                "Análisis exitoso", 
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ======================================================
    //                MÉTODOS DE INTERFAZ GRÁFICA
    // ======================================================

    /**
     * Permite al usuario seleccionar y cargar un archivo de texto o código en el editor.
     */
    private void cargarArchivo() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File archivo = chooser.getSelectedFile();

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            textPane.setText(""); 
            String linea;
            // Lee línea por línea el archivo y lo agrega al textPane
            while((linea=br.readLine())!=null) 
                textPane.setText(textPane.getText()+linea+"\n");
        } catch(Exception e){ 
            JOptionPane.showMessageDialog(this,"Error: "+e.getMessage()); 
        }
    }

    /**
     * Permite seleccionar qué tipo de token cambiar de color (reservadas, números, etc.)
     * y abre un JColorChooser para seleccionar un nuevo color.
     */
    private void selectorColores() {
        String[] opciones = {"Palabras reservadas","Números","Cadenas","Comentarios","Errores"};
        String sel = (String) JOptionPane.showInputDialog(
            this,"Selecciona token:","Colores",
            JOptionPane.PLAIN_MESSAGE,null,opciones,opciones[0]
        );
        if (sel==null) return;
        Color c = JColorChooser.showDialog(this,"Elige color",Color.BLACK); 
        if (c==null) return;

        // Actualiza el color del tipo de token seleccionado
        switch(sel){
            case "Palabras reservadas": Colores.actualizarColor(Colores.azul,c); break;
            case "Números": Colores.actualizarColor(Colores.naranja,c); break;
            case "Cadenas": Colores.actualizarColor(Colores.verde,c); break;
            case "Comentarios": Colores.actualizarColor(Colores.morado,c); break;
            case "Errores": Colores.actualizarColor(Colores.error,c); break;
        }

        // Reaplica el coloreado con los nuevos colores
        colorearCodigo(textPane.getText(), textPane);
        guardarColores(); // Guarda la nueva configuración
    }

    /**
     * Guarda los colores personalizados elegidos por el usuario en un archivo .properties.
     */
    private void guardarColores() {
        try(FileOutputStream fos = new FileOutputStream(ARCHIVO_COLORES)){
            Properties p = new Properties();
            // Se guardan los valores RGB de cada color actual
            p.setProperty("azul", String.valueOf(StyleConstants.getForeground(Colores.azul).getRGB()));
            p.setProperty("naranja", String.valueOf(StyleConstants.getForeground(Colores.naranja).getRGB()));
            p.setProperty("verde", String.valueOf(StyleConstants.getForeground(Colores.verde).getRGB()));
            p.setProperty("morado", String.valueOf(StyleConstants.getForeground(Colores.morado).getRGB()));
            p.setProperty("error", String.valueOf(StyleConstants.getForeground(Colores.error).getRGB()));
            p.store(fos,"Colores personalizados");
        } catch(Exception e){ System.out.println(e.getMessage()); }
    }

    /**
     * Carga los colores guardados previamente desde el archivo .properties,
     * si existe, y los aplica a los estilos actuales.
     */
    private void cargarColoresGuardados() {
        File f = new File(ARCHIVO_COLORES);
        if(!f.exists()) return; // Si no existe, se usan los colores por defecto
        try(FileInputStream fis=new FileInputStream(f)){
            Properties p=new Properties(); 
            p.load(fis);

            // Se recuperan los colores almacenados y se aplican
            Colores.actualizarColor(Colores.azul,new Color(Integer.parseInt(p.getProperty("azul","255"))));
            Colores.actualizarColor(Colores.naranja,new Color(Integer.parseInt(p.getProperty("naranja","16753920"))));
            Colores.actualizarColor(Colores.verde,new Color(Integer.parseInt(p.getProperty("verde","32768"))));
            Colores.actualizarColor(Colores.morado,new Color(Integer.parseInt(p.getProperty("morado","8388736"))));
            Colores.actualizarColor(Colores.error,new Color(Integer.parseInt(p.getProperty("error","16777215"))));
        } catch(Exception e){ System.out.println(e.getMessage()); }
    }

    /**
     * Exporta el contenido coloreado del editor como un archivo HTML,
     * manteniendo los colores sintácticos mediante etiquetas <span>.
     */
    private void exportarHTML() {
        JFileChooser chooser=new JFileChooser();
        if(chooser.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION) return;
        File archivo=chooser.getSelectedFile();

        try(BufferedWriter bw=new BufferedWriter(new FileWriter(archivo))){
            // Encabezado HTML y estilos básicos
            bw.write("<html><head><meta charset='UTF-8'><title>Reporte</title><style>");
            bw.write("body{background:#fff;font-family:Consolas,monospace;} pre{white-space:pre-wrap;line-height:1.4;}");
            bw.write("</style></head><body><pre>");

            StyledDocument doc=textPane.getStyledDocument();

            // Recorre cada carácter para escribirlo con su color correspondiente
            for(int i=0;i<doc.getLength();i++){
                Element e=doc.getCharacterElement(i);
                AttributeSet attr=e.getAttributes();
                String t=doc.getText(i,1);

                // Obtiene color de texto y fondo
                Color color=StyleConstants.getForeground(attr); 
                if(color==null) color=Color.BLACK;
                Color bg=StyleConstants.getBackground(attr); 
                if(bg==null) bg=Color.WHITE;

                // Convierte a formato hexadecimal
                String cHex=String.format("#%02x%02x%02x",color.getRed(),color.getGreen(),color.getBlue());
                String bgHex=String.format("#%02x%02x%02x",bg.getRed(),bg.getGreen(),bg.getBlue());

                // Escribe el carácter en HTML con su color aplicado
                bw.write("<span style='color:"+cHex+";background-color:"+bgHex+";'>"+escapeHTML(t)+"</span>");
            }

            bw.write("</pre></body></html>");
            JOptionPane.showMessageDialog(this,"Archivo HTML exportado correctamente.");
        }catch(Exception e){ 
            JOptionPane.showMessageDialog(this,"Error: "+e.getMessage());
        }
    }

    /**
     * Escapa caracteres especiales para que se muestren correctamente en HTML.
     * @param t Texto sin escapar
     * @return Texto con caracteres convertidos (&, <, >)
     */
    private String escapeHTML(String t){ 
        return t.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;"); 
    }

    /**
     * Método principal. Inicia la aplicación en el hilo de despacho de eventos de Swing.
     */
    public static void main(String[] args){ 
        SwingUtilities.invokeLater(()->new Interfaz().setVisible(true)); 
    }
}
