package lr5.util.converter;

import lr5.model.Report;
import lr5.model.output.OutputData;

public interface Converter {
    OutputData convert(Report report, String filename);
}
