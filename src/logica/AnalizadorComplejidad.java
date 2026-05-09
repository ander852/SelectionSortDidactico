package logica;

import java.util.ArrayList;
import java.util.List;

public class AnalizadorComplejidad {

    public static class Resultado {
        public int n;
        public long tiempoMs;
        public Resultado(int n, long t) { this.n = n; this.tiempoMs = t; }
    }

    /**
     * Analiza la complejidad del algoritmo indicado para distintos tamaños.
     */
    public static List<Resultado> analizar(int[] tamanos, int repeticiones, TipoAlgoritmo tipo) {
        List<Resultado> resultados = new ArrayList<>();
        for (int n : tamanos) {
            long total = 0;
            for (int r = 0; r < repeticiones; r++) {
                int[] arr = new int[n];
                for (int i = 0; i < n; i++) arr[i] = (int)(Math.random() * n) + 1;
                long inicio = System.nanoTime();
                switch (tipo) {
                    case SELECTION_SORT -> Ordenador.selectionSortSimple(arr);
                    case RADIX_SORT     -> Ordenador.radixSortSimple(arr);
                    case TREE_SORT      -> Ordenador.treeSortSimple(arr);
                }
                long fin = System.nanoTime();
                total += (fin - inicio);
            }
            resultados.add(new Resultado(n, (total / repeticiones) / 1_000));
        }
        return resultados;
    }

    /** Compatibilidad hacia atrás (usa Selection Sort). */
    public static List<Resultado> analizar(int[] tamanos, int repeticiones) {
        return analizar(tamanos, repeticiones, TipoAlgoritmo.SELECTION_SORT);
    }
}