package logica;

public enum TipoAlgoritmo {
    SELECTION_SORT("Selection Sort", "O(n²)"),
    RADIX_SORT("Radix Sort", "O(nk)"),
    TREE_SORT("Tree Sort", "O(n log n)");

    public final String nombre;
    public final String complejidad;

    TipoAlgoritmo(String nombre, String complejidad) {
        this.nombre = nombre;
        this.complejidad = complejidad;
    }
}
