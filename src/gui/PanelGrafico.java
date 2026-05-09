package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.List;
import logica.AnalizadorComplejidad.Resultado;
import logica.TipoAlgoritmo;

public class PanelGrafico extends JPanel {

    private List<Resultado> resultados;
    private long maxTiempo = 1;
    private TipoAlgoritmo tipoAlgoritmo = TipoAlgoritmo.SELECTION_SORT;

    private static final int MAR_IZQ = 72;
    private static final int MAR_DER = 20;
    private static final int MAR_SUP = 28;
    private static final int MAR_INF = 58;
    private static final int TICKS_Y = 5;

    public void setResultados(List<Resultado> resultados, TipoAlgoritmo tipo) {
        this.resultados = resultados;
        this.tipoAlgoritmo = tipo;
        maxTiempo = Math.max(1, resultados.stream().mapToLong(r -> r.tiempoMs).max().orElse(1));
        repaint();
    }

    /** Compatibilidad hacia atrás */
    public void setResultados(List<Resultado> resultados) {
        setResultados(resultados, TipoAlgoritmo.SELECTION_SORT);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (resultados == null || resultados.isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        int plotW = w - MAR_IZQ - MAR_DER;
        int plotH = h - MAR_SUP - MAR_INF;

        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, w, h);

        Font fontSmall = new Font("SansSerif", Font.PLAIN, 10);
        Font fontLabel = new Font("SansSerif", Font.BOLD,  11);
        FontMetrics fmS = g2.getFontMetrics(fontSmall);
        int maxN = resultados.get(resultados.size() - 1).n;

        // Rejilla Y
        g2.setFont(fontSmall);
        for (int i = 0; i <= TICKS_Y; i++) {
            long val = maxTiempo * i / TICKS_Y;
            int  y   = MAR_SUP + plotH - (int)((double) i / TICKS_Y * plotH);
            g2.setColor(new Color(220, 220, 220));
            g2.setStroke(new BasicStroke(0.8f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{4f, 3f}, 0));
            g2.drawLine(MAR_IZQ, y, MAR_IZQ + plotW, y);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(MAR_IZQ - 4, y, MAR_IZQ, y);
            String lbl = String.valueOf(val);
            g2.drawString(lbl, MAR_IZQ - 7 - fmS.stringWidth(lbl), y + fmS.getAscent() / 2 - 1);
        }

        // Ejes
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1.8f));
        g2.drawLine(MAR_IZQ, MAR_SUP,         MAR_IZQ, MAR_SUP + plotH);
        g2.drawLine(MAR_IZQ, MAR_SUP + plotH, MAR_IZQ + plotW, MAR_SUP + plotH);

        // Etiqueta eje Y
        g2.setFont(fontLabel);
        FontMetrics fmL = g2.getFontMetrics(fontLabel);
        String yLabel = "Tiempo (µs)";
        AffineTransform orig = g2.getTransform();
        int yLabelY = MAR_SUP + plotH / 2 + fmL.stringWidth(yLabel) / 2;
        g2.rotate(-Math.PI / 2, 13, yLabelY);
        g2.drawString(yLabel, 13, yLabelY);
        g2.setTransform(orig);

        // Etiqueta eje X
        String xLabel = "Tamaño (n)";
        int xLabelW = fmL.stringWidth(xLabel);
        g2.drawString(xLabel, MAR_IZQ + plotW / 2 - xLabelW / 2, h - 3);

        // ── Curva teórica (color por algoritmo) ──────────────────────────────
        Color colorTeorico;
        String labelTeorico;
        switch (tipoAlgoritmo) {
            case RADIX_SORT  -> { colorTeorico = new Color(60, 180, 80);  labelTeorico = "O(nk)"; }
            case TREE_SORT   -> { colorTeorico = new Color(200, 120, 30); labelTeorico = "O(n log n)"; }
            default          -> { colorTeorico = new Color(210, 40, 40);  labelTeorico = "O(n²)"; }
        }

        g2.setColor(colorTeorico);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int puntos = 60;
        for (int i = 0; i < puntos - 1; i++) {
            double n1 = (double) maxN * i / puntos;
            double n2 = (double) maxN * (i + 1) / puntos;
            double t1 = teorico(n1, maxN, tipoAlgoritmo);
            double t2 = teorico(n2, maxN, tipoAlgoritmo);
            int x1 = MAR_IZQ + (int)(n1 / maxN * plotW);
            int y1 = MAR_SUP + plotH - (int)(t1 * plotH);
            int x2 = MAR_IZQ + (int)(n2 / maxN * plotW);
            int y2 = MAR_SUP + plotH - (int)(t2 * plotH);
            g2.drawLine(x1, y1, x2, y2);
        }

        // Líneas reales (azul)
        g2.setColor(new Color(25, 100, 200));
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int xPrev = -1, yPrev = -1;
        for (Resultado r : resultados) {
            int x = MAR_IZQ + (int)((double) r.n / maxN * plotW);
            int y = MAR_SUP + plotH - (int)((double) r.tiempoMs / maxTiempo * plotH);
            if (xPrev >= 0) g2.drawLine(xPrev, yPrev, x, y);
            xPrev = x; yPrev = y;
        }

        // Puntos y etiquetas X
        g2.setFont(fontSmall);
        for (Resultado r : resultados) {
            int x = MAR_IZQ + (int)((double) r.n / maxN * plotW);
            int y = MAR_SUP + plotH - (int)((double) r.tiempoMs / maxTiempo * plotH);
            g2.setColor(new Color(25, 100, 200));
            g2.fillOval(x - 5, y - 5, 10, 10);
            g2.setColor(Color.WHITE);
            g2.fillOval(x - 3, y - 3, 6, 6);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(x, MAR_SUP + plotH, x, MAR_SUP + plotH + 4);
            AffineTransform at = g2.getTransform();
            g2.translate(x, MAR_SUP + plotH + 6);
            g2.rotate(-Math.PI / 4);
            g2.drawString("n=" + r.n, 0, fmS.getAscent());
            g2.setTransform(at);
        }

        // Leyenda
        int lx = MAR_IZQ + plotW - 90;
        int ly = MAR_SUP + 8;
        g2.setFont(fontSmall);
        g2.setColor(new Color(25, 100, 200));
        g2.setStroke(new BasicStroke(2f));
        g2.drawLine(lx, ly + 4, lx + 16, ly + 4);
        g2.fillOval(lx + 5, ly, 6, 6);
        g2.setColor(Color.BLACK);
        g2.drawString("Real", lx + 20, ly + 8);
        g2.setColor(colorTeorico);
        g2.setStroke(new BasicStroke(2f));
        g2.drawLine(lx, ly + 19, lx + 16, ly + 19);
        g2.setColor(Color.BLACK);
        g2.drawString(labelTeorico, lx + 20, ly + 23);
    }

    /** Valor normalizado [0,1] de la curva teórica para n dado. */
    private double teorico(double n, double maxN, TipoAlgoritmo tipo) {
        if (maxN == 0) return 0;
        double ratio = n / maxN;
        return switch (tipo) {
            case SELECTION_SORT -> ratio * ratio;
            case TREE_SORT      -> (n <= 1) ? 0 : (n * Math.log(n)) / (maxN * Math.log(maxN));
            case RADIX_SORT     -> ratio; // O(n) lineal (k constante)
        };
    }
}