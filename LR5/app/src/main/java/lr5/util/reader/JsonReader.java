package lr5.util.reader;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;

import lr5.model.cargo.CargoInfo;
import lr5.model.transport.TransportInfo;

public class JsonReader implements Reader {
    private static JsonReader instance;

    private final ObjectMapper mapper;

    private final List<TransportInfo> transport;
    private final List<CargoInfo> cargos;

    private JsonReader() {
        mapper = new ObjectMapper();

        transport = new ArrayList<>();
        cargos = new ArrayList<>();
    }

    public static JsonReader getInstance() {
        if (instance == null) {
            instance = new JsonReader();
        }
        return instance;
    }

    @Override
    public void read(String filename) {
        try {
            var fileUrl = Thread.currentThread().getContextClassLoader().getResource(filename);
            var tree = mapper.readTree(fileUrl);
            var cargoNode = tree.get("cargo");
            if (cargoNode.isArray()) {
                cargos.addAll(Arrays.asList(mapper.convertValue(cargoNode, CargoInfo[].class)));
            }
            var transportNode = tree.get("transport");
            if (transportNode.isArray()) {
                transport.addAll(Arrays.asList(mapper.convertValue(transportNode, TransportInfo[].class)));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<TransportInfo> getTransportInfo() {
        return transport;
    }

    @Override
    public List<CargoInfo> getCargosInfo() {
        return cargos;
    }

}
