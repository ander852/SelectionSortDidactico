package gui;

import logica.TipoAlgoritmo;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Ventana principal (menú) del proyecto "Métodos de Ordenamiento".
 * Muestra 3 tarjetas: Selection Sort, Radix Sort y Tree Sort.
 */
public class MenuPrincipal extends JFrame {

    // ── Paleta de colores ────────────────────────────────────────────────────
    private static final Color BG_TOP    = new Color(15, 20, 45);
    private static final Color BG_BOT    = new Color(28, 18, 55);
    private static final Color CARD_BG   = new Color(30, 35, 65);
    private static final Color CARD_HOV  = new Color(42, 48, 85);
    private static final Color TXT_PRI   = new Color(235, 238, 255);
    private static final Color TXT_SEC   = new Color(160, 168, 210);

    private static final Color ACC_SEL   = new Color(70,  140, 240);
    private static final Color ACC_RAD   = new Color(60,  200, 140);
    private static final Color ACC_TRE   = new Color(230, 130,  55);

    public MenuPrincipal() {
        setTitle("Métodos de Ordenamiento");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(860, 540);
        setResizable(false);
        setLocationRelativeTo(null);

        // Panel raíz con gradiente
        JPanel root = new JPanel(new BorderLayout(0, 0)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, BG_TOP, 0, getHeight(), BG_BOT));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        root.setBorder(BorderFactory.createEmptyBorder(36, 50, 36, 50));

        // ── Encabezado ───────────────────────────────────────────────────────
        JPanel header = new JPanel(new GridLayout(3, 1, 0, 6));
        header.setOpaque(false);

        JLabel titulo = new JLabel("MÉTODOS DE ORDENAMIENTO", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 30));
        titulo.setForeground(TXT_PRI);

        JLabel subtitulo = new JLabel(
            "Visualización didáctica paso a paso — Selecciona un algoritmo", SwingConstants.CENTER);
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitulo.setForeground(TXT_SEC);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(80, 90, 130));

        header.add(titulo);
        header.add(subtitulo);
        header.add(sep);
        root.add(header, BorderLayout.NORTH);

        // ── Tarjetas ─────────────────────────────────────────────────────────
        JPanel cards = new JPanel(new GridLayout(1, 3, 22, 0));
        cards.setOpaque(false);
        cards.setBorder(BorderFactory.createEmptyBorder(28, 0, 28, 0));

        cards.add(crearTarjeta(
            "Selection Sort", "O(n²)",
            "Busca el mínimo en cada\niteración y lo coloca al inicio.\nSencillo pero cuadrático.",
            ACC_SEL, TipoAlgoritmo.SELECTION_SORT, "🔍"));

        cards.add(crearTarjeta(
            "Radix Sort", "O(n·k)",
            "Ordena dígito a dígito\ndistribuyendo en cubetas.\nLineal para enteros.",
            ACC_RAD, TipoAlgoritmo.RADIX_SORT, "🗂️"));

        cards.add(crearTarjeta(
            "Tree Sort", "O(n log n)",
            "Inserta en árbol BST y\nextrae en recorrido inorden.\nEficiente en promedio.",
            ACC_TRE, TipoAlgoritmo.TREE_SORT, "🌳"));

        root.add(cards, BorderLayout.CENTER);

        // ── Pie ──────────────────────────────────────────────────────────────
        JLabel pie = new JLabel("Haz clic en una tarjeta para abrir la visualización", SwingConstants.CENTER);
        pie.setFont(new Font("SansSerif", Font.ITALIC, 12));
        pie.setForeground(TXT_SEC);
        root.add(pie, BorderLayout.SOUTH);

        add(root);
    }

    // ── Tarjeta clickeable ───────────────────────────────────────────────────
    private JPanel crearTarjeta(String nombre, String complejidad, String descripcion,
                                Color acento, TipoAlgoritmo tipo, String emoji) {

        boolean[] hover = {false};

        JPanel card = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Fondo con sombra suave al hacer hover
                Color bg = hover[0] ? CARD_HOV : CARD_BG;
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                // Barra de acento superior
                g2.setColor(acento);
                g2.fillRoundRect(0, 0, getWidth(), 8, 10, 10);
                g2.fillRect(0, 4, getWidth(), 4);

                // Borde
                g2.setStroke(new BasicStroke(hover[0] ? 2.2f : 1f));
                g2.setColor(hover[0] ? acento : new Color(55, 62, 100));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            }
            @Override public Dimension getPreferredSize() { return new Dimension(220, 280); }
        };
        card.setOpaque(false);

        // Posicionamos componentes internos manualmente (layout null)
        int cw = 220, pad = 18;

        // Emoji grande
        JLabel lblEmoji = new JLabel(emoji, SwingConstants.CENTER);
        lblEmoji.setFont(new Font("SansSerif", Font.PLAIN, 34));
        lblEmoji.setBounds(0, 22, cw, 44);
        card.add(lblEmoji);

        // Nombre del algoritmo
        JLabel lblNombre = new JLabel(nombre, SwingConstants.CENTER);
        lblNombre.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblNombre.setForeground(TXT_PRI);
        lblNombre.setBounds(0, 72, cw, 26);
        card.add(lblNombre);

        // Badge de complejidad
        JLabel lblComp = new JLabel(complejidad, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(acento.darker());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                super.paintComponent(g);
            }
        };
        lblComp.setFont(new Font("Monospaced", Font.BOLD, 14));
        lblComp.setForeground(acento.brighter());
        lblComp.setOpaque(false);
        lblComp.setBounds(pad, 104, cw - pad * 2, 26);
        card.add(lblComp);

        // Descripción
        JTextArea ta = new JTextArea(descripcion);
        ta.setEditable(false);
        ta.setOpaque(false);
        ta.setFocusable(false);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setFont(new Font("SansSerif", Font.PLAIN, 12));
        ta.setForeground(TXT_SEC);
        ta.setBounds(pad, 140, cw - pad * 2, 70);
        card.add(ta);

        // Botón "Abrir"
        JButton btn = new JButton("Abrir") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hover[0] ? acento.brighter() : acento);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBounds(pad, 222, cw - pad * 2, 34);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.add(btn);

        // ── Listeners ─────────────────────────────────────────────────────────
        MouseAdapter ma = new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                hover[0] = true; card.repaint(); btn.repaint();
                card.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            @Override public void mouseExited(MouseEvent e) {
                hover[0] = false; card.repaint(); btn.repaint();
                card.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
            @Override public void mouseClicked(MouseEvent e) { abrirAlgoritmo(tipo); }
        };
        card.addMouseListener(ma);
        btn.addActionListener(e -> abrirAlgoritmo(tipo));

        return card;
    }

    private void abrirAlgoritmo(TipoAlgoritmo tipo) {
        // Paleta de acento según algoritmo
        Color acento = switch (tipo) {
            case SELECTION_SORT -> ACC_SEL;
            case RADIX_SORT     -> ACC_RAD;
            case TREE_SORT      -> ACC_TRE;
        };

        // ── Diálogo de selección ─────────────────────────────────────────────
        JDialog dlg = new JDialog(this, tipo.nombre, true);
        dlg.setSize(540, 340);
        dlg.setLocationRelativeTo(this);
        dlg.setUndecorated(true);
        dlg.setLayout(new BorderLayout());

        JPanel root = new JPanel(new BorderLayout(0, 0)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, BG_TOP, 0, getHeight(), BG_BOT));
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Borde redondeado exterior
                g2.setColor(acento);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 18, 18);
            }
        };
        root.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        // ── Encabezado ───────────────────────────────────────────────────────
        JPanel header = new JPanel(new GridLayout(3, 1, 0, 4));
        header.setOpaque(false);

        JLabel lblNombre = new JLabel(tipo.nombre, SwingConstants.CENTER);
        lblNombre.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblNombre.setForeground(TXT_PRI);

        JLabel lblComp = new JLabel(tipo.complejidad, SwingConstants.CENTER);
        lblComp.setFont(new Font("Monospaced", Font.BOLD, 14));
        lblComp.setForeground(acento.brighter());

        JLabel lblPregunta = new JLabel("¿Qué deseas hacer?", SwingConstants.CENTER);
        lblPregunta.setFont(new Font("SansSerif", Font.ITALIC, 13));
        lblPregunta.setForeground(TXT_SEC);

        header.add(lblNombre);
        header.add(lblComp);
        header.add(lblPregunta);
        root.add(header, BorderLayout.NORTH);

        // ── Botones de opción ────────────────────────────────────────────────
        JPanel botones = new JPanel(new GridLayout(1, 2, 20, 0));
        botones.setOpaque(false);
        botones.setBorder(BorderFactory.createEmptyBorder(26, 0, 16, 0));

        // Botón: Explicación Lógica
        JButton btnExplicar = crearBotonOpcion(
            "📖", "Explicación Lógica",
            "Aprende cómo funciona\nel algoritmo paso a paso",
            new Color(70, 100, 200));

        // Botón: Ejecutar
        JButton btnEjecutar = crearBotonOpcion(
            "▶", "Ejecutar Algoritmo",
            "Visualiza la ordenación\ncon tu propio arreglo",
            acento);

        botones.add(btnExplicar);
        botones.add(btnEjecutar);
        root.add(botones, BorderLayout.CENTER);

        // ── Botón cerrar ─────────────────────────────────────────────────────
        JButton btnCerrar = new JButton("✕ Cancelar");
        btnCerrar.setContentAreaFilled(false);
        btnCerrar.setBorderPainted(false);
        btnCerrar.setFocusPainted(false);
        btnCerrar.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btnCerrar.setForeground(TXT_SEC);
        btnCerrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCerrar.addActionListener(e -> dlg.dispose());
        JPanel surPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        surPanel.setOpaque(false);
        surPanel.add(btnCerrar);
        root.add(surPanel, BorderLayout.SOUTH);

        // ── Acciones ─────────────────────────────────────────────────────────
        btnExplicar.addActionListener(e -> {
            dlg.dispose();
            mostrarExplicacion(tipo, acento);
        });

        btnEjecutar.addActionListener(e -> {
            dlg.dispose();
            setVisible(false);
            new VentanaAlgoritmo(tipo).setVisible(true);
        });

        dlg.add(root);
        dlg.setVisible(true);
    }

    // ── Ventana de explicación lógica completa ───────────────────────────────
    private void mostrarExplicacion(TipoAlgoritmo tipo, Color acento) {
        JDialog exp = new JDialog(this, "Explicación: " + tipo.nombre, true);
        exp.setSize(600, 500);
        exp.setLocationRelativeTo(this);
        exp.setLayout(new BorderLayout());

        JPanel root = new JPanel(new BorderLayout(0, 0)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, BG_TOP, 0, getHeight(), BG_BOT));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        root.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        // Título
        JLabel titulo = new JLabel(tipo.nombre + "  —  " + tipo.complejidad, SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        titulo.setForeground(TXT_PRI);
        titulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        root.add(titulo, BorderLayout.NORTH);

        // Texto
        JTextArea texto = new JTextArea(VentanaAlgoritmo.obtenerDescripcionLarga(tipo));
        texto.setEditable(false);
        texto.setOpaque(false);
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);
        texto.setFont(new Font("SansSerif", Font.PLAIN, 13));
        texto.setForeground(new Color(200, 212, 245));
        texto.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(texto);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createLineBorder(acento.darker(), 1));
        root.add(scroll, BorderLayout.CENTER);

        // Botones inferiores
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        sur.setOpaque(false);
        sur.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));

        JButton btnVolver = crearBotonSimple("← Volver al menú", new Color(100, 110, 160));
        JButton btnEjecutar = crearBotonSimple("▶ Ejecutar algoritmo", acento);

        btnVolver.addActionListener(e -> exp.dispose());
        btnEjecutar.addActionListener(e -> {
            exp.dispose();
            setVisible(false);
            new VentanaAlgoritmo(tipo).setVisible(true);
        });

        sur.add(btnVolver);
        sur.add(btnEjecutar);
        root.add(sur, BorderLayout.SOUTH);

        exp.add(root);
        exp.setVisible(true);
    }

    // ── Helper: botón grande de opción (icono + título + subtítulo) ──────────
    private JButton crearBotonOpcion(String icono, String titulo, String subtitulo, Color color) {
        JButton btn = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getModel().isRollover() ? color.brighter() : color.darker();
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                // Borde
                g2.setColor(color);
                g2.setStroke(new BasicStroke(getModel().isRollover() ? 2.5f : 1.5f));
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 16, 16);
                // Icono
                g2.setFont(new Font("SansSerif", Font.BOLD, 28));
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(icono, (getWidth() - fm.stringWidth(icono)) / 2, 44);
                // Título
                g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                fm = g2.getFontMetrics();
                g2.setColor(new Color(235, 240, 255));
                g2.drawString(titulo, (getWidth() - fm.stringWidth(titulo)) / 2, 68);
                // Subtítulo (multilinea)
                g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
                g2.setColor(new Color(180, 190, 220));
                fm = g2.getFontMetrics();
                String[] lineas = subtitulo.split("\n");
                int y = 90;
                for (String l : lineas) {
                    g2.drawString(l, (getWidth() - fm.stringWidth(l)) / 2, y);
                    y += fm.getHeight();
                }
            }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(200, 120));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ── Helper: botón simple con color ───────────────────────────────────────
    private JButton crearBotonSimple(String texto, Color color) {
        JButton btn = new JButton(texto) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? color.brighter() : color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /** Método estático para que VentanaAlgoritmo pueda re-mostrarlo. */
    public static void mostrar() {
        SwingUtilities.invokeLater(() -> new MenuPrincipal().setVisible(true));
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        mostrar();
    }
}
