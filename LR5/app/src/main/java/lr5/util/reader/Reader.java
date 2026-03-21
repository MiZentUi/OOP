package lr5.util.reader;

import java.util.List;

import lr5.model.cargo.CargoInfo;
import lr5.model.transport.TransportInfo;

public interface Reader {
    void read(String filename);

    List<TransportInfo> getTransportInfo();

    List<CargoInfo> getCargosInfo();
}
