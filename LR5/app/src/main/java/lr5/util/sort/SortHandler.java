package lr5.util.sort;

import lr5.model.Report;

public interface SortHandler {
    void setNext(SortHandler handler);

    Report sort(Report report);
}
