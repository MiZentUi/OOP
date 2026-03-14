package util.reader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import model.cargo.CargoInfo;
import model.transport.TransportInfo;
import model.transport.TransportType;

public class CsvReader implements Reader {
    private static CsvReader instance;

    private final List<TransportInfo> transport;
    private final List<CargoInfo> cargos;

    private CsvReader() {
        transport = new ArrayList<>();
        cargos = new ArrayList<>();
    }

    public static CsvReader getInstance() {
        if (instance == null) {
            instance = new CsvReader();
        }
        return instance;
    }

    @Override
    public List<TransportInfo> getTransportInfo() {
        return transport;
    }

    @Override
    public List<CargoInfo> getCargosInfo() {
        return cargos;
    }

    @Override
    public void read(String file) {
        try {
            var lines = Files.readAllLines(Path.of(file));
            lines.remove(0);
            for (var line : lines) {
                var columns = Arrays.stream(line.split("(,|;)", -1)).map(String::trim).toList();
                if (columns.size() < 7) {
                    continue;
                }
                switch (columns.get(0)) {
                    case "cargo" -> cargos.add(new CargoInfo(columns.get(1), Double.parseDouble(columns.get(3)),
                                Double.parseDouble(columns.get(4))));
                    case "transport" -> transport.add(new TransportInfo(TransportType.fromName(columns.get(2)), columns.get(1),
                                Double.parseDouble(columns.get(5)), Double.parseDouble(columns.get(6))));
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void clear() {
        transport.clear();
        cargos.clear();
    }
}
