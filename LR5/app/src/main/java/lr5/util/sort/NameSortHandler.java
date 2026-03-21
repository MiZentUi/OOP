package lr5.util.sort;

import java.util.Comparator;

import lr5.model.Order;
import lr5.model.Report;

public class NameSortHandler extends BaseSortHandler {

    @Override
    public Report sort(Report report) {
        if (next != null) {
            report = next.sort(report);
        }
        return new Report(report.orders().stream().sorted(Comparator.comparing(Order::getTransportName)).toList());
    }
}
