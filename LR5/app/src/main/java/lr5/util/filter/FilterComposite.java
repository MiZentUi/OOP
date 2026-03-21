package lr5.util.filter;

import java.util.ArrayList;
import java.util.List;

public class FilterComposite<T> implements Filter<T> {
    private List<Filter<T>> filters;

    public FilterComposite() {
        filters = new ArrayList<>();
    }

    public void addFilter(Filter<T> filter) {
        filters.add(filter);
    }

    @Override
    public List<T> filter(List<T> items) {
        for (var filter : filters) {
            items = filter.filter(items);
        }
        return items;
    }
}
