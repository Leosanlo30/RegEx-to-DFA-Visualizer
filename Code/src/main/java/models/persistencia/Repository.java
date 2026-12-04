package models.persistencia;

import java.io.File;

// Contrato para guardar y cargar un objeto en un archivo.
// Si el archivo no se puede escribir o leer, o no tiene el formato esperado, se lanza FileFormatException.

public interface Repository<T> {

    void save(T obj, File file);

    T load(File file);
}
