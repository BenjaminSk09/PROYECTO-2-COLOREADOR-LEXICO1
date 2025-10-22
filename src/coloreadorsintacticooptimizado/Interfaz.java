package coloreadorsintacticooptimizado;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.io.*;
import java.util.Properties;
import java.util.regex.*;

public class Interfaz extends JFrame {

    private JTextPane textPane;
    private JButton btnCargar, btnAnalizar, btnColores, btnExportar;
    private final String ARCHIVO_COLORES = "colores.properties";

    public Interfaz() {
        setTitle("Coloreador Sintáctico");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900,600);
        setLocationRelativeTo(null);

        textPane = new JTextPane();
        Colores.inicializar(textPane);
        cargarColoresGuardados();
        JScrollPane scrollPane = new JScrollPane(textPane);

        btnCargar = new JButton("📂 Cargar Archivo");
        btnAnalizar = new JButton("🔍 Analizar");
        btnColores = new JButton("🎨 Colores");
        btnExportar = new JButton("🖨 Exportar HTML");

        JPanel panel = new JPanel();
        panel.add(btnCargar); panel.add(btnAnalizar); panel.add(btnColores); panel.add(btnExportar);
        add(panel, BorderLayout.NORTH); 
        add(scrollPane, BorderLayout.CENTER);

        btnCargar.addActionListener(e -> cargarArchivo());
        btnAnalizar.addActionListener(e -> colorearCodigo(textPane.getText(), textPane));
        btnColores.addActionListener(e -> selectorColores());
        btnExportar.addActionListener(e -> exportarHTML());
    }

    // =======================
    // Lógica del Analizador
    // =======================
    public static void colorearCodigo(String codigo, JTextPane textPane) {
        Colores.inicializar(textPane);
        StyledDocument doc = Colores.doc;

        try { doc.remove(0, doc.getLength()); } catch (BadLocationException e) { e.printStackTrace(); }

        String regex =
            "(?<COMENTARIO>//.*?$|/\\*.*?\\*/)" +
            "|(?<CADENA>\"(\\\\.|[^\"])*\"|'(\\\\.|[^'])*'|`(\\\\.|[^`])*`)" +
            "|(?<RESERVADA>\\b(var|let|const|if|else|for|while|return|function|class|true|false|null|undefined)\\b)" +
            "|(?<NUMERO>\\b\\d+(\\.\\d+)?\\b)" +
            "|(?<AGRUPACION>[()\\[\\]{}])" +
            "|(?<OPERADOR>[+\\-*/=<>!&|%]+)" +
            "|(?<PUNTUACION>[;:,\\.])" +
            "|(?<IDENT>[a-zA-Z_][a-zA-Z0-9_]*)" +
            "|(?<ESPACIO>\\s+)" +
            "|(?<ERROR>.)";

        Pattern pattern = Pattern.compile(regex, Pattern.MULTILINE | Pattern.DOTALL);
        Matcher matcher = pattern.matcher(codigo);

        int linea = 1, columna = 1;
        boolean hayError = false;

        while (matcher.find()) {
            if (hayError) break;

            String token = matcher.group();
            Style estiloSwing = Colores.negro;

            if (matcher.group("RESERVADA") != null) estiloSwing = Colores.azul;
            else if (matcher.group("NUMERO") != null) estiloSwing = Colores.naranja;
            else if (matcher.group("CADENA") != null) estiloSwing = Colores.verde;
            else if (matcher.group("COMENTARIO") != null) estiloSwing = Colores.morado;
            else if (matcher.group("ERROR") != null) {
                estiloSwing = Colores.error;
                hayError = true;
                String mensajeError = "❌ Error en línea " + linea + ", columna " + columna + " → '" + token + "'";
                JOptionPane.showMessageDialog(null, mensajeError, "Error de análisis", JOptionPane.ERROR_MESSAGE);
            }

            try { doc.insertString(doc.getLength(), token, estiloSwing); } catch (BadLocationException e) { e.printStackTrace(); }

            int saltos = token.length() - token.replace("\n","").length();
            if (saltos > 0) { linea += saltos; columna = token.length() - token.lastIndexOf("\n"); }
            else columna += token.length();
        }

        if (!hayError)
            JOptionPane.showMessageDialog(null, "✅ Análisis correcto. Líneas: " + (codigo.split("\n").length), "Análisis exitoso", JOptionPane.INFORMATION_MESSAGE);
    }

    // =======================
    // Métodos de Interfaz
    // =======================
    private void cargarArchivo() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File archivo = chooser.getSelectedFile();
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            textPane.setText(""); 
            String linea;
            while((linea=br.readLine())!=null) textPane.setText(textPane.getText()+linea+"\n");
        } catch(Exception e){ JOptionPane.showMessageDialog(this,"Error: "+e.getMessage()); }
    }

    private void selectorColores() {
        String[] opciones = {"Palabras reservadas","Números","Cadenas","Comentarios","Errores"};
        String sel = (String) JOptionPane.showInputDialog(this,"Selecciona token:","Colores",JOptionPane.PLAIN_MESSAGE,null,opciones,opciones[0]);
        if (sel==null) return;
        Color c = JColorChooser.showDialog(this,"Elige color",Color.BLACK); 
        if (c==null) return;

        switch(sel){
            case "Palabras reservadas": Colores.actualizarColor(Colores.azul,c); break;
            case "Números": Colores.actualizarColor(Colores.naranja,c); break;
            case "Cadenas": Colores.actualizarColor(Colores.verde,c); break;
            case "Comentarios": Colores.actualizarColor(Colores.morado,c); break;
            case "Errores": Colores.actualizarColor(Colores.error,c); break;
        }
        colorearCodigo(textPane.getText(), textPane);
        guardarColores();
    }

    private void guardarColores() {
        try(FileOutputStream fos = new FileOutputStream(ARCHIVO_COLORES)){
            Properties p = new Properties();
            p.setProperty("azul", String.valueOf(StyleConstants.getForeground(Colores.azul).getRGB()));
            p.setProperty("naranja", String.valueOf(StyleConstants.getForeground(Colores.naranja).getRGB()));
            p.setProperty("verde", String.valueOf(StyleConstants.getForeground(Colores.verde).getRGB()));
            p.setProperty("morado", String.valueOf(StyleConstants.getForeground(Colores.morado).getRGB()));
            p.setProperty("error", String.valueOf(StyleConstants.getForeground(Colores.error).getRGB()));
            p.store(fos,"Colores personalizados");
        } catch(Exception e){ System.out.println(e.getMessage()); }
    }

    private void cargarColoresGuardados() {
        File f = new File(ARCHIVO_COLORES);
        if(!f.exists()) return;
        try(FileInputStream fis=new FileInputStream(f)){
            Properties p=new Properties(); p.load(fis);
            Colores.actualizarColor(Colores.azul,new Color(Integer.parseInt(p.getProperty("azul","255"))));
            Colores.actualizarColor(Colores.naranja,new Color(Integer.parseInt(p.getProperty("naranja","16753920"))));
            Colores.actualizarColor(Colores.verde,new Color(Integer.parseInt(p.getProperty("verde","32768"))));
            Colores.actualizarColor(Colores.morado,new Color(Integer.parseInt(p.getProperty("morado","8388736"))));
            Colores.actualizarColor(Colores.error,new Color(Integer.parseInt(p.getProperty("error","16777215"))));
        } catch(Exception e){ System.out.println(e.getMessage()); }
    }

    private void exportarHTML() {
        JFileChooser chooser=new JFileChooser();
        if(chooser.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION) return;
        File archivo=chooser.getSelectedFile();
        try(BufferedWriter bw=new BufferedWriter(new FileWriter(archivo))){
            bw.write("<html><head><meta charset='UTF-8'><title>Reporte</title><style>");
            bw.write("body{background:#fff;font-family:Consolas,monospace;} pre{white-space:pre-wrap;line-height:1.4;}");
            bw.write("</style></head><body><pre>");

            StyledDocument doc=textPane.getStyledDocument();
            for(int i=0;i<doc.getLength();i++){
                Element e=doc.getCharacterElement(i);
                AttributeSet attr=e.getAttributes();
                String t=doc.getText(i,1);
                Color color=StyleConstants.getForeground(attr); if(color==null) color=Color.BLACK;
                Color bg=StyleConstants.getBackground(attr); if(bg==null) bg=Color.WHITE;
                String cHex=String.format("#%02x%02x%02x",color.getRed(),color.getGreen(),color.getBlue());
                String bgHex=String.format("#%02x%02x%02x",bg.getRed(),bg.getGreen(),bg.getBlue());
                bw.write("<span style='color:"+cHex+";background-color:"+bgHex+";'>"+escapeHTML(t)+"</span>");
            }

            bw.write("</pre></body></html>");
            JOptionPane.showMessageDialog(this,"Archivo HTML exportado correctamente.");
        }catch(Exception e){ JOptionPane.showMessageDialog(this,"Error: "+e.getMessage());}
    }

    private String escapeHTML(String t){ return t.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;"); }

    public static void main(String[] args){ SwingUtilities.invokeLater(()->new Interfaz().setVisible(true)); }
}
 