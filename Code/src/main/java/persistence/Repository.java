package persistence;

import java.io.File;

public interface Repository<T> {

    void save(T item, File file);

    T load(File file);
}
