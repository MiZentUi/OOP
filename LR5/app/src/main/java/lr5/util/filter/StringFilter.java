package lr5.util.filter;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class StringFilter<T> implements Filter<T> {
    private Function<T, String> getter;
    private Predicate<String> predicate;

    @Override
    public List<T> filter(List<T> items) {
        return items.stream().filter(i -> predicate.test(getter.apply(i))).toList();
    }
}
