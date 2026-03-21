package lr5.util.filter;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class DoubleFilter<T> implements Filter<T> {
    private Function<T, Double> getter;
    private Predicate<Double> predicate;

    @Override
    public List<T> filter(List<T> items) {
        return items.stream().filter(i -> predicate.test(getter.apply(i))).toList();
    }
}
