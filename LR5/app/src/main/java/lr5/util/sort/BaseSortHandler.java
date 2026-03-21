package lr5.util.sort;

public abstract class BaseSortHandler implements SortHandler {
    protected SortHandler next;

    @Override
    public void setNext(SortHandler handler) {
        next = handler;
    }
}
