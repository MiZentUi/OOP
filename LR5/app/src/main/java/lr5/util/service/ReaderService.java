package lr5.util.service;

import java.util.List;

import lr5.model.cargo.CargoInfo;
import lr5.model.transport.TransportInfo;
import lr5.util.reader.CsvReader;
import lr5.util.reader.JsonReader;
import lr5.util.reader.Reader;
import lr5.util.reader.ReaderType;
import lr5.util.reader.XmlReader;

public class ReaderService {
    private Reader reader;

    private Reader getReader(ReaderType type) {
        return switch (type) {
            case CSV -> CsvReader.getInstance();
            case JSON -> JsonReader.getInstance();
            case XML -> XmlReader.getInstance();
        };
    }

    public void read(String filename) {
        reader = getReader(ReaderType.fromFilename(filename));
        reader.read(filename);
    }

    public List<TransportInfo> getTransportInfo() {
        return reader.getTransportInfo();
    }

    public List<CargoInfo> getCargosInfo() {
        return reader.getCargosInfo();
    }
}
