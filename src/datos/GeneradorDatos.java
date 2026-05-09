package datos;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class GeneradorDatos {
    public static int[] generarAleatorio(int n, int maxValor) {
        Random rand = new Random();
        int[] arr = new int[n];
        for (int i = 0; i < n; i++) {
            arr[i] = rand.nextInt(maxValor) + 1;
        }
        return arr;
    }

    public static int[] cargarDesdeArchivo(String ruta) throws IOException {
        List<Integer> lista = Files.readAllLines(Paths.get(ruta))
                .stream()
                .map(line -> line.trim())
                .filter(line -> !line.isEmpty())
                .map(Integer::parseInt)
                .toList();
        return lista.stream().mapToInt(i -> i).toArray();
    }
}