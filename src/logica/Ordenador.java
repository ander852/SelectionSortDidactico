package logica;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Ordenador {

    // ─────────────────────────── SELECTION SORT ───────────────────────────

    public static List<Paso> selectionSortConPasos(int[] arreglo) {
        List<Paso> pasos = new ArrayList<>();
        int[] arr = arreglo.clone();
        int n = arr.length;
        for (int i = 0; i < n - 1; i++) {
            int indiceMinimo = i;
            pasos.add(new Paso(Paso.Tipo.BUSCAR_MIN, i, -1, arr));
            for (int j = i + 1; j < n; j++) {
                pasos.add(new Paso(Paso.Tipo.COMPARAR, indiceMinimo, j, arr));
                if (arr[j] < arr[indiceMinimo]) {
                    indiceMinimo = j;
                    pasos.add(new Paso(Paso.Tipo.MIN_ENCONTRADO, indiceMinimo, -1, arr));
                }
            }
            if (indiceMinimo != i) {
                int temp = arr[i]; arr[i] = arr[indiceMinimo]; arr[indiceMinimo] = temp;
                pasos.add(new Paso(Paso.Tipo.INTERCAMBIO, i, indiceMinimo, arr));
            } else {
                pasos.add(new Paso(Paso.Tipo.INTERCAMBIO, i, i, arr));
            }
        }
        return pasos;
    }

    public static void selectionSortSimple(int[] arr) {
        int n = arr.length;
        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < n; j++) if (arr[j] < arr[minIdx]) minIdx = j;
            int temp = arr[i]; arr[i] = arr[minIdx]; arr[minIdx] = temp;
        }
    }

    // ─────────────────────────── RADIX SORT ───────────────────────────────

    public static List<Paso> radixSortConPasos(int[] arreglo) {
        List<Paso> pasos = new ArrayList<>();
        int[] arr = arreglo.clone();
        int n = arr.length;
        int max = Arrays.stream(arr).max().orElse(1);

        for (int exp = 1; max / exp > 0; exp *= 10) {
            // Fase 1: mostrar asignación a cubetas
            for (int i = 0; i < n; i++) {
                int digito = (arr[i] / exp) % 10;
                pasos.add(new Paso(Paso.Tipo.BUCKET_ASIGNAR, i, digito, arr));
            }
            // Ordenar por dígito actual (counting sort estable)
            int[] output = new int[n];
            int[] count = new int[10];
            for (int i = 0; i < n; i++) count[(arr[i] / exp) % 10]++;
            for (int i = 1; i < 10; i++) count[i] += count[i - 1];
            for (int i = n - 1; i >= 0; i--) {
                int d = (arr[i] / exp) % 10;
                output[count[d] - 1] = arr[i];
                count[d]--;
            }
            for (int i = 0; i < n; i++) arr[i] = output[i];
            // Fase 2: mostrar recolección
            pasos.add(new Paso(Paso.Tipo.BUCKET_RECOLECTAR, -1, (int)(Math.log10(exp) + 0.5), arr));
        }
        return pasos;
    }

    public static void radixSortSimple(int[] arr) {
        int max = Arrays.stream(arr).max().orElse(1);
        for (int exp = 1; max / exp > 0; exp *= 10) contarPorDigito(arr, exp);
    }

    private static void contarPorDigito(int[] arr, int exp) {
        int n = arr.length;
        int[] output = new int[n];
        int[] count = new int[10];
        for (int i = 0; i < n; i++) count[(arr[i] / exp) % 10]++;
        for (int i = 1; i < 10; i++) count[i] += count[i - 1];
        for (int i = n - 1; i >= 0; i--) {
            int d = (arr[i] / exp) % 10;
            output[count[d] - 1] = arr[i];
            count[d]--;
        }
        System.arraycopy(output, 0, arr, 0, n);
    }

    // ─────────────────────────── TREE SORT ────────────────────────────────

    private static class NodoBST {
        int valor;
        NodoBST izq, der;
        NodoBST(int v) { valor = v; }
    }

    private static NodoBST insertar(NodoBST raiz, int valor) {
        if (raiz == null) return new NodoBST(valor);
        if (valor < raiz.valor) raiz.izq = insertar(raiz.izq, valor);
        else raiz.der = insertar(raiz.der, valor);
        return raiz;
    }

    private static void inorden(NodoBST raiz, int[] resultado, int[] idx) {
        if (raiz == null) return;
        inorden(raiz.izq, resultado, idx);
        resultado[idx[0]++] = raiz.valor;
        inorden(raiz.der, resultado, idx);
    }

    public static List<Paso> treeSortConPasos(int[] arreglo) {
        List<Paso> pasos = new ArrayList<>();
        int[] arr = arreglo.clone();
        int n = arr.length;

        // Fase 1: inserción en BST (el arreglo original no cambia visualmente)
        NodoBST raiz = null;
        for (int i = 0; i < n; i++) {
            raiz = insertar(raiz, arr[i]);
            pasos.add(new Paso(Paso.Tipo.INSERTAR_NODO, i, -1, arr));
        }

        // Fase 2: extracción inorden (el arreglo se va llenando de izquierda a derecha)
        int[] sorted = new int[n];
        int[] idx = {0};
        inorden(raiz, sorted, idx);
        int[] estado = arr.clone();
        for (int i = 0; i < n; i++) {
            estado[i] = sorted[i];
            pasos.add(new Paso(Paso.Tipo.EXTRAER_NODO, i, -1, estado.clone()));
        }
        return pasos;
    }

    public static void treeSortSimple(int[] arr) {
        NodoBST raiz = null;
        for (int v : arr) raiz = insertar(raiz, v);
        int[] idx = {0};
        inorden(raiz, arr, idx);
    }
}