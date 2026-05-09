package gui;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import logica.Paso;

public class PanelVisual extends JPanel {
    private int[] datos;
    private int indiceMinimo    = -1;
    private int indiceComparacion = -1;
    private int indiceIntercambioA = -1;
    private int indiceIntercambioB = -1;
    private int indiceBuscarMin = -1;
    // Radix/Tree
    private int indiceDestacado = -1;   // elemento principal del paso
    private int indiceSecundario = -1;  // secundario (dígito destino, posición destino)

    private static final Color COLOR_NORMAL      = new Color(70, 130, 180);
    private static final Color COLOR_BUSCAR_MIN  = new Color(255, 200, 100);
    private static final Color COLOR_COMPARACION = Color.ORANGE;
    private static final Color COLOR_INTERCAMBIO = new Color(80, 210, 100);
    private static final Color COLOR_MIN         = Color.YELLOW;
    private static final Color COLOR_BUCKET      = new Color(160, 90, 220);
    private static final Color COLOR_RECOLECTAR  = new Color(90, 220, 200);
    private static final Color COLOR_INSERTAR    = new Color(255, 160, 60);
    private static final Color COLOR_EXTRAER     = new Color(100, 220, 100);

    public void setDatos(int[] datos) {
        this.datos = datos.clone();
        limpiar();
        repaint();
    }

    private void limpiar() {
        indiceMinimo = indiceComparacion = indiceIntercambioA = indiceIntercambioB
            = indiceBuscarMin = indiceDestacado = indiceSecundario = -1;
    }

    public void actualizarPaso(Paso paso) {
        if (paso == null) return;
        this.datos = paso.estadoArreglo.clone();
        limpiar();
        switch (paso.tipo) {
            case BUSCAR_MIN      -> indiceBuscarMin   = paso.indiceA;
            case COMPARAR        -> { indiceMinimo = paso.indiceA; indiceComparacion = paso.indiceB; }
            case MIN_ENCONTRADO  -> indiceMinimo       = paso.indiceA;
            case INTERCAMBIO     -> { indiceIntercambioA = paso.indiceA; indiceIntercambioB = paso.indiceB; }
            case BUCKET_ASIGNAR  -> { indiceDestacado = paso.indiceA; indiceSecundario = paso.indiceB; }
            case BUCKET_RECOLECTAR -> { /* solo muestra nuevo estado */ }
            case INSERTAR_NODO   -> indiceDestacado   = paso.indiceA;
            case EXTRAER_NODO    -> indiceDestacado   = paso.indiceA;
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (datos == null || datos.length == 0) return;
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int ancho = getWidth();
        int alto  = getHeight();
        int maxValor = 1;
        for (int v : datos) if (v > maxValor) maxValor = v;
        int barWidth = Math.max(8, ancho / datos.length);

        for (int i = 0; i < datos.length; i++) {
            int barHeight = (int)((double) datos[i] / maxValor * (alto - 30));
            int x = i * (ancho / datos.length);
            int y = alto - barHeight;

            Color c = COLOR_NORMAL;
            if      (i == indiceIntercambioA || i == indiceIntercambioB) c = COLOR_INTERCAMBIO;
            else if (i == indiceMinimo)        c = COLOR_MIN;
            else if (i == indiceComparacion)   c = COLOR_COMPARACION;
            else if (i == indiceBuscarMin)     c = COLOR_BUSCAR_MIN;
            else if (i == indiceDestacado)     {
                // color según tipo del último paso aplicado
                c = COLOR_INSERTAR; // fallback; se sobreescribe si es extracción
            }

            // Distinguir entre Radix y Tree usando la última acción conocida:
            // Para simplificar, usamos colores fijos de bucket/extracción por campo.
            g2.setColor(c);
            g2.fillRoundRect(x + 1, y, barWidth - 3, barHeight, 4, 4);
            g2.setColor(Color.BLACK);
            if (barWidth > 16) {
                g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
                g2.drawString(String.valueOf(datos[i]), x + barWidth / 4, y - 3);
            }
        }

        // Línea límite zona ordenada (Selection Sort)
        if (indiceBuscarMin >= 0 && indiceBuscarMin < datos.length) {
            g2.setColor(new Color(255, 80, 80));
            int x = indiceBuscarMin * (ancho / datos.length);
            g2.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL,
                0, new float[]{6, 4}, 0));
            g2.drawLine(x, 0, x, alto);
            g2.setStroke(new BasicStroke(1));
        }
    }
}