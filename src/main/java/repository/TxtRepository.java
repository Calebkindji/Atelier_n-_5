package repository;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Repository CSV générique basé sur un mapper.
 * mapperToCsv: T -> chaîne CSV
 * mapperFromCsv: ligne CSV -> T
 * idExtractor: T -> id
 */
public class TxtRepository<T> implements Repository<T> {
    private final Path path;
    private final List<T> store = new ArrayList<>();
    private final Function<T, String> mapperToCsv;
    private final Function<String, T> mapperFromCsv;
    private final Function<T, String> idExtractor;

    public TxtRepository(String filePath,
                         Function<T, String> mapperToCsv,
                         Function<String, T> mapperFromCsv,
                         Function<T, String> idExtractor) {
        this.path = Paths.get(filePath);
        this.mapperToCsv = mapperToCsv;
        this.mapperFromCsv = mapperFromCsv;
        this.idExtractor = idExtractor;
        load();
    }

    @Override public T create(T entity) { store.add(entity); return entity; }

    @Override public Optional<T> read(String id) {
        return store.stream().filter(e -> idExtractor.apply(e).equals(id)).findFirst();
    }

    @Override public List<T> readAll() { return new ArrayList<>(store); }

    @Override public T update(T entity) {
        String id = idExtractor.apply(entity);
        delete(id);
        store.add(entity);
        return entity;
    }

    @Override public boolean delete(String id) {
        return store.removeIf(e -> idExtractor.apply(e).equals(id));
    }

    @Override public void save() {
        try {
            Files.createDirectories(path.getParent());
            List<String> lines = store.stream().map(mapperToCsv).collect(Collectors.toList());
            Files.write(path, lines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) { throw new RuntimeException(e); }
    }

    @Override public void load() {
        try {
            if (!Files.exists(path)) return;
            List<String> lines = Files.readAllLines(path);
            store.clear();
            for (String l : lines) {
                if (!l.isBlank()) store.add(mapperFromCsv.apply(l));
            }
        } catch (IOException e) { throw new RuntimeException(e); }
    }
}
