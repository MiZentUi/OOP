package lr5.util.converter;

import java.io.IOException;
import java.io.StringWriter;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

import lr5.model.Report;
import lr5.model.output.OutputData;
import lr5.model.output.OutputType;

public class CsvConverter implements Converter {
    private static final String[] HEADERS = { "transport_name", "cargo_name", "cargo_count", "distance", "cost",
            "duartion" };

    private final CSVFormat format;

    public CsvConverter() {
        format = CSVFormat.DEFAULT.builder().setHeader(HEADERS).get();
    }

    @Override
    public OutputData convert(Report report, String filename) {
        var stringWriter = new StringWriter();
        try (final CSVPrinter printer = new CSVPrinter(stringWriter, format)) {
            for (var order : report.orders()) {
                for (var cargo : order.getCargoNamesAndCounts()) {
                    printer.printRecord(order.getTransportName(), cargo.getKey(), cargo.getValue(), order.getDistance(),
                            order.getCost(), order.getDuration());
                }
            }
            return new OutputData(OutputType.CSV, filename, stringWriter.toString().getBytes());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
