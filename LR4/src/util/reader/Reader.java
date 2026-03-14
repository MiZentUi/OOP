package util.reader;

import java.util.List;

import model.cargo.CargoInfo;
import model.transport.TransportInfo;

public interface Reader {
    void read(String file);

    List<TransportInfo> getTransportInfo();

    List<CargoInfo> getCargosInfo();
}
