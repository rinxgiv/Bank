package observers;

public interface Observer<E> {
    void update(E event);
}
