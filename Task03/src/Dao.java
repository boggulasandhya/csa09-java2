import java.util.List;
import java.util.Optional;

/**
 * Task A3: Generic DAO Interface.
 * @param <T> Domain entity type
 * @param <K> Primary key type
 */
public interface Dao<T, K> {
    T insert(T entity);
    Optional<T> findById(K id);
    List<T> findAll();
    boolean update(T entity);
    boolean delete(K id);
}
