package repository;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.util.*;
import java.util.function.Function;

public class GsonRepository<T> implements Repository<T> {
    private final Path path;
    private final List<T> store = new ArrayList<>();
    private final Function<T, String> idExtractor;
    private final Gson gson = new Gson();
    private final Type listType;

    public GsonRepository(String filePath, Function<T, String> idExtractor, Type listType) {
        this.path = Paths.get(filePath);
        this.idExtractor = idExtractor;
        this.listType = listType;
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
            String json = gson.toJson(store, listType);
            Files.writeString(path, json, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) { throw new RuntimeException(e); }
    }

    @Override public void load() {
        try {
            if (!Files.exists(path)) return;
            String json = Files.readString(path);
            List<T> list = gson.fromJson(json, listType);
            store.clear();
            if (list != null) store.addAll(list);
        } catch (IOException e) { throw new RuntimeException(e); }
    }
}
