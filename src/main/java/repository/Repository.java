package repository;
import java.util.List;
import java.util.Optional;

public interface Repository<T> {
    T create(T entity);
    Optional<T> read(String id);
    List<T> readAll();
    T update(T entity);
    boolean delete(String id);
    void save();
    void load();
}
