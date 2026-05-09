package gui;

import datos.GeneradorDatos;
import logica.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class VentanaAlgoritmo extends JFrame {

    private final TipoAlgoritmo tipo;
    private PanelVisual panelVisual;
    private PanelGrafico panelGrafico;
    private JTextArea areaExplicacion;
    private JButton btnCargarAleatorio, btnCargarArchivo, btnVisualizar, btnAnalizar, btnVolver;
    private JButton btnPasoAnt, btnPasoSig, btnPausar;
    private JSlider sliderVelocidad;
    private JLabel lblVelocidad;
    private int[] datosActuales;
    private List<Paso> pasos;
    private int pasoActual = 0;
    private ScheduledExecutorService scheduler;
    private long delayMs = 500;
    private boolean pausado = false;

    public VentanaAlgoritmo(TipoAlgoritmo tipo) {
        this.tipo = tipo;
        setTitle("Métodos de Ordenamiento — " + tipo.nombre);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(980, 780);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));

        construirUI();
        cargarDatosIniciales();
    }


    public static String obtenerDescripcionLarga(TipoAlgoritmo tipo) {
        return switch (tipo) {
            case SELECTION_SORT -> """
                ¿QUÉ ES SELECTION SORT?
                Selection Sort (Ordenamiento por Selección) es uno de los algoritmos de
                ordenamiento más simples e intuitivos. Su nombre viene de la idea de
                "seleccionar" repetidamente el elemento mínimo.

                ¿CÓMO FUNCIONA?
                1. Divide el arreglo en dos partes: sublista ORDENADA (izquierda) y
                   sublista DESORDENADA (derecha).
                2. En cada iteración, busca el elemento MÍNIMO dentro de la parte
                   desordenada.
                3. Intercambia ese mínimo con el primer elemento de la parte desordenada.
                4. La sublista ordenada crece un elemento por vuelta.
                5. Repite hasta que todo el arreglo esté ordenado.

                COMPLEJIDAD:
                • Comparaciones: O(n²) en todos los casos (mejor, promedio y peor).
                • Intercambios: O(n) — ventaja sobre Bubble Sort.
                • Espacio adicional: O(1) — ordenamiento in-place.

                COLORES DE LA VISUALIZACIÓN:
                • Amarillo  = mínimo actual detectado
                • Naranja   = elemento siendo comparado
                • Verde     = intercambio realizado
                • Rojo      = límite entre parte ordenada y desordenada
                """;
            case RADIX_SORT -> """
                ¿QUÉ ES RADIX SORT?
                Radix Sort (Ordenamiento por Base) es un algoritmo no comparativo que
                ordena los elementos procesando sus dígitos de forma individual.

                ¿CÓMO FUNCIONA?
                1. Toma el dígito MENOS significativo de cada elemento (las unidades).
                2. Distribuye todos los elementos en 10 cubetas (0 al 9) según ese dígito.
                3. Recolecta las cubetas en orden, reconstruyendo el arreglo.
                4. Repite el proceso para el siguiente dígito (decenas, centenas, etc.).
                5. Al procesar todos los dígitos, el arreglo queda completamente ordenado.

                COMPLEJIDAD:
                • Tiempo: O(n·k) donde n = cantidad de elementos, k = número de dígitos
                  del valor máximo.
                • Para números de tamaño fijo, k es constante → efectivamente O(n).
                • Espacio adicional: O(n + b) donde b = base (10 para decimales).

                COLORES DE LA VISUALIZACIÓN:
                • Morado   = elemento siendo asignado a una cubeta
                • Turquesa = arreglo recolectado tras vaciar las cubetas
                """;
            case TREE_SORT -> """
                ¿QUÉ ES TREE SORT?
                Tree Sort (Ordenamiento por Árbol) utiliza un Árbol Binario de Búsqueda
                (BST — Binary Search Tree) como estructura auxiliar para ordenar.

                ¿CÓMO FUNCIONA?
                FASE 1 — INSERCIÓN en el BST:
                1. Toma cada elemento del arreglo uno por uno.
                2. Lo inserta en el BST siguiendo la regla: valores menores van a la
                   izquierda del nodo actual, mayores van a la derecha.
                3. Al finalizar, todos los elementos están en el árbol.

                FASE 2 — EXTRACCIÓN en INORDEN:
                4. Recorre el árbol en inorden: izquierda → raíz → derecha.
                5. Este recorrido produce los elementos en orden ASCENDENTE.
                6. Los elementos extraídos se colocan de vuelta en el arreglo.

                COMPLEJIDAD:
                • Promedio: O(n log n) — árbol balanceado.
                • Peor caso: O(n²) — árbol degenerado (datos ya ordenados).
                • Espacio adicional: O(n) para almacenar el árbol.

                COLORES DE LA VISUALIZACIÓN:
                • Naranja = elemento siendo insertado en el BST
                • Verde   = elemento extraído en inorden (ya ordenado)
                """;
        };
    }

    private void construirUI() {
        // ── Panel superior: explicación ──────────────────────────────────────
        areaExplicacion = new JTextArea(5, 40);
        areaExplicacion.setEditable(false);
        areaExplicacion.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaExplicacion.setBackground(new Color(245, 248, 252));
        areaExplicacion.setForeground(new Color(30, 30, 50));
        areaExplicacion.setMargin(new Insets(8, 12, 8, 12));
        areaExplicacion.setText(obtenerExplicacion());
        JScrollPane scrollExp = new JScrollPane(areaExplicacion);
        scrollExp.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(100, 140, 200), 1),
            "¿Cómo funciona " + tipo.nombre + "?  (" + tipo.complejidad + ")",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("SansSerif", Font.BOLD, 12),
            new Color(40, 80, 160)));
        add(scrollExp, BorderLayout.NORTH);

        // ── Panel central: barras ────────────────────────────────────────────
        panelVisual = new PanelVisual();
        panelVisual.setPreferredSize(new Dimension(800, 280));
        panelVisual.setBackground(new Color(240, 244, 252));
        panelVisual.setBorder(BorderFactory.createTitledBorder("Visualización del arreglo"));
        add(panelVisual, BorderLayout.CENTER);

        // ── Panel inferior ───────────────────────────────────────────────────
        JPanel panelInferior = new JPanel(new GridBagLayout());
        panelInferior.setBackground(new Color(250, 250, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        btnCargarAleatorio = crearBoton("Cargar Aleatorio (20)", new Color(60, 120, 200));
        btnCargarArchivo   = crearBoton("Cargar desde Archivo",  new Color(80, 140, 100));
        btnVisualizar      = crearBoton("▶  Iniciar Visualización", new Color(50, 160, 130));
        btnAnalizar        = crearBoton("📊  Analizar Complejidad",  new Color(160, 90, 200));
        btnVolver          = crearBoton("← Menú Principal",        new Color(130, 130, 160));

        // Fila 0: botones principales
        gbc.gridx = 0; gbc.gridy = 0; panelInferior.add(btnCargarAleatorio, gbc);
        gbc.gridx = 1;                panelInferior.add(btnCargarArchivo,   gbc);
        gbc.gridx = 2;                panelInferior.add(btnVisualizar,      gbc);
        gbc.gridx = 3;                panelInferior.add(btnVolver,          gbc);

        // Fila 1: controles de velocidad
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 4;
        JPanel panelVelocidad = construirPanelVelocidad();
        panelInferior.add(panelVelocidad, gbc);

        // Fila 2: gráfica
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        panelGrafico = new PanelGrafico();
        panelGrafico.setPreferredSize(new Dimension(500, 175));
        panelGrafico.setBorder(BorderFactory.createTitledBorder(
            "Gráfica T(n) — Tiempo real vs curva teórica " + tipo.complejidad));
        panelInferior.add(panelGrafico, gbc);

        // Fila 3: analizar
        gbc.gridy = 3; gbc.gridwidth = 4;
        panelInferior.add(btnAnalizar, gbc);

        add(panelInferior, BorderLayout.SOUTH);

        // ── Listeners ────────────────────────────────────────────────────────
        btnCargarAleatorio.addActionListener(e -> {
            datosActuales = GeneradorDatos.generarAleatorio(20, 99);
            panelVisual.setDatos(datosActuales);
            pasos = null; pasoActual = 0;
        });

        btnCargarArchivo.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    datosActuales = GeneradorDatos.cargarDesdeArchivo(fc.getSelectedFile().getAbsolutePath());
                    panelVisual.setDatos(datosActuales);
                    pasos = null; pasoActual = 0;
                } catch (IOException | NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Error al leer archivo: " + ex.getMessage());
                }
            }
        });

        btnVisualizar.addActionListener(e -> iniciarVisualizacion());

        btnAnalizar.addActionListener(e -> {
            int[] tamanos = {100, 300, 600, 1000, 2000};
            List<AnalizadorComplejidad.Resultado> res =
                AnalizadorComplejidad.analizar(tamanos, 5, tipo);
            panelGrafico.setResultados(res, tipo);
            areaExplicacion.append("✔ Análisis completado. Curva teórica: " + tipo.complejidad + "\n");
        });

        btnVolver.addActionListener(e -> {
            detenerScheduler();
            dispose();
            MenuPrincipal.mostrar();
        });
    }

    private JPanel construirPanelVelocidad() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        p.setBackground(new Color(235, 238, 250));
        p.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(140, 160, 210), 1),
            "Control de velocidad / pasos",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("SansSerif", Font.BOLD, 11),
            new Color(60, 80, 160)));

        btnPasoAnt = crearBoton("⏮ Paso atrás",  new Color(90, 110, 190));
        btnPausar  = crearBoton("⏸ Pausar",       new Color(190, 130, 40));
        btnPasoSig = crearBoton("Paso adelante ⏭", new Color(90, 110, 190));

        lblVelocidad = new JLabel("Velocidad: 500 ms");
        lblVelocidad.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblVelocidad.setForeground(new Color(40, 60, 120));

        // Slider: 100 ms (rápido) — 2000 ms (lento). Invertido: izquierda=rápido
        sliderVelocidad = new JSlider(JSlider.HORIZONTAL, 100, 2000, 500);
        sliderVelocidad.setInverted(false);
        sliderVelocidad.setMajorTickSpacing(475);
        sliderVelocidad.setMinorTickSpacing(100);
        sliderVelocidad.setPaintTicks(true);
        sliderVelocidad.setPaintLabels(false);
        sliderVelocidad.setPreferredSize(new Dimension(220, 40));
        sliderVelocidad.setBackground(new Color(235, 238, 250));

        JLabel lRapido = new JLabel("🐇 Rápido");
        lRapido.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lRapido.setForeground(new Color(60, 130, 60));
        JLabel lLento = new JLabel("🐢 Lento");
        lLento.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lLento.setForeground(new Color(160, 80, 40));

        sliderVelocidad.addChangeListener(e -> {
            delayMs = sliderVelocidad.getValue();
            lblVelocidad.setText("Velocidad: " + delayMs + " ms");
            // Reiniciar scheduler con nueva velocidad si está corriendo
            if (scheduler != null && !scheduler.isShutdown() && !pausado) {
                reiniciarScheduler();
            }
        });

        btnPausar.addActionListener(e -> {
            if (pasos == null) return;
            if (!pausado) {
                detenerScheduler();
                pausado = true;
                btnPausar.setText("▶ Reanudar");
            } else {
                pausado = false;
                btnPausar.setText("⏸ Pausar");
                reiniciarScheduler();
            }
        });

        btnPasoAnt.addActionListener(e -> {
            if (pasos == null || pasoActual <= 0) return;
            detenerScheduler();
            pausado = true;
            btnPausar.setText("▶ Reanudar");
            pasoActual = Math.max(0, pasoActual - 1);
            mostrarPaso(pasoActual);
        });

        btnPasoSig.addActionListener(e -> {
            if (pasos == null) return;
            detenerScheduler();
            pausado = true;
            btnPausar.setText("▶ Reanudar");
            if (pasoActual < pasos.size()) {
                mostrarPaso(pasoActual);
                pasoActual++;
            } else {
                areaExplicacion.append("✔ ¡Ordenación completada!\n");
            }
        });

        p.add(btnPasoAnt);
        p.add(btnPausar);
        p.add(btnPasoSig);
        p.add(Box.createHorizontalStrut(16));
        p.add(lRapido);
        p.add(sliderVelocidad);
        p.add(lLento);
        p.add(Box.createHorizontalStrut(6));
        p.add(lblVelocidad);

        return p;
    }

    private void mostrarPaso(int idx) {
        if (pasos == null || idx < 0 || idx >= pasos.size()) return;
        Paso p = pasos.get(idx);
        panelVisual.actualizarPaso(p);
        areaExplicacion.append(describirPaso(p, idx + 1));
        areaExplicacion.setCaretPosition(areaExplicacion.getDocument().getLength());
    }

    private void iniciarVisualizacion() {
        if (datosActuales == null) {
            JOptionPane.showMessageDialog(this, "Cargue primero los datos.");
            return;
        }
        detenerScheduler();
        pausado = false;
        btnPausar.setText("⏸ Pausar");
        pasos = generarPasos(datosActuales);
        pasoActual = 0;
        areaExplicacion.setText(obtenerExplicacion());
        areaExplicacion.append("\n→ Iniciando visualización paso a paso...\n");
        reiniciarScheduler();
    }

    private void reiniciarScheduler() {
        detenerScheduler();
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> {
            if (pasoActual < pasos.size()) {
                final int idx = pasoActual;
                SwingUtilities.invokeLater(() -> mostrarPaso(idx));
                pasoActual++;
            } else {
                SwingUtilities.invokeLater(() ->
                    areaExplicacion.append("✔ ¡Ordenación completada!\n"));
                detenerScheduler();
            }
        }, 0, delayMs, TimeUnit.MILLISECONDS);
    }

    private void detenerScheduler() {
        if (scheduler != null && !scheduler.isShutdown()) scheduler.shutdownNow();
    }

    private void cargarDatosIniciales() {
        datosActuales = GeneradorDatos.generarAleatorio(20, 99);
        panelVisual.setDatos(datosActuales);
    }

    private List<Paso> generarPasos(int[] datos) {
        return switch (tipo) {
            case SELECTION_SORT -> Ordenador.selectionSortConPasos(datos);
            case RADIX_SORT     -> Ordenador.radixSortConPasos(datos);
            case TREE_SORT      -> Ordenador.treeSortConPasos(datos);
        };
    }

    private String describirPaso(Paso p, int num) {
        return switch (p.tipo) {
            case BUSCAR_MIN        -> String.format("Paso %d: Buscando mínimo desde posición %d\n", num, p.indiceA);
            case COMPARAR          -> String.format("Paso %d: Comparando pos %d (mín) con pos %d\n", num, p.indiceA, p.indiceB);
            case MIN_ENCONTRADO    -> String.format("Paso %d: Nuevo mínimo encontrado en pos %d\n", num, p.indiceA);
            case INTERCAMBIO       -> (p.indiceA == p.indiceB)
                ? String.format("Paso %d: El mínimo ya está en su lugar (pos %d)\n", num, p.indiceA)
                : String.format("Paso %d: Intercambiando posiciones %d ↔ %d\n", num, p.indiceA, p.indiceB);
            case BUCKET_ASIGNAR    -> String.format("Paso %d: Elemento en pos %d → cubeta %d\n", num, p.indiceA, p.indiceB);
            case BUCKET_RECOLECTAR -> String.format("Paso %d: Recolectando cubetas (dígito %d)\n", num, p.indiceB + 1);
            case INSERTAR_NODO     -> String.format("Paso %d: Insertando elemento en pos %d en el BST\n", num, p.indiceA);
            case EXTRAER_NODO      -> String.format("Paso %d: Extrayendo inorden → posición %d\n", num, p.indiceA);
        };
    }

    private String obtenerExplicacion() {
        return switch (tipo) {
            case SELECTION_SORT -> """
                SELECTION SORT — Resumen rápido
                Divide el arreglo en parte ORDENADA (izq) y DESORDENADA (der).
                Cada vuelta busca el MÍNIMO en la parte desordenada y lo intercambia al inicio.
                Complejidad: O(n²) comparaciones | O(n) intercambios
                Colores: Amarillo=mínimo  Naranja=comparando  Verde=intercambio  Rojo=límite
                """;
            case RADIX_SORT -> """
                RADIX SORT — Resumen rápido
                Ordena dígito a dígito, del menos significativo al más significativo.
                Distribuye en 10 cubetas (0-9) y recolecta en orden. Sin comparaciones directas.
                Complejidad: O(n·k)  donde k = dígitos del valor máximo
                Colores: Morado=asignando a cubeta   Turquesa=recolectando
                """;
            case TREE_SORT -> """
                TREE SORT — Resumen rápido
                Fase 1: Inserta cada elemento en un Árbol Binario de Búsqueda (BST).
                Fase 2: Recorre el árbol en INORDEN → extrae elementos ya ordenados.
                Complejidad: O(n log n) promedio | O(n²) peor caso (árbol degenerado)
                Colores: Naranja=insertando en BST   Verde=extrayendo inorden
                """;
        };
    }

    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? color.darker()
                           : getModel().isRollover() ? color.brighter() : color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int tx = (getWidth()  - fm.stringWidth(getText())) / 2;
                int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), tx, ty);
            }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
