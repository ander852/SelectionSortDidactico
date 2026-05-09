package logica;

public class Paso {
    public enum Tipo {
        // Selection Sort
        BUSCAR_MIN,       // se está recorriendo para encontrar el mínimo
        COMPARAR,         // se compara arr[j] con el mínimo actual
        MIN_ENCONTRADO,   // se ha encontrado un nuevo mínimo
        INTERCAMBIO,      // se intercambia el mínimo con la posición actual

        // Radix Sort
        BUCKET_ASIGNAR,      // elemento asignado a cubeta (indiceA=pos, indiceB=dígito)
        BUCKET_RECOLECTAR,   // arreglo reconstruido tras recolectar cubetas

        // Tree Sort
        INSERTAR_NODO,   // elemento insertado en el BST (indiceA=posición original)
        EXTRAER_NODO     // elemento extraído en inorden (indiceA=posición destino)
    }

    public Tipo tipo;
    public int indiceA;       // posición principal del paso
    public int indiceB;       // posición secundaria o dígito (Radix)
    public int[] estadoArreglo;

    public Paso(Tipo tipo, int a, int b, int[] estado) {
        this.tipo = tipo;
        this.indiceA = a;
        this.indiceB = b;
        this.estadoArreglo = estado.clone();
    }
}