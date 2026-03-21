package lr5.model;

import java.util.List;
import java.util.Map;

import lr5.model.cargo.Cargo;
import lr5.model.transport.Transport;

public class Order {
    private final Transport transport;
    private final double distance;
    private final Map<Cargo, Integer> cargos;

    public Order(Transport transport, double distance, Map<Cargo, Integer> cargos) {
        this.transport = transport;
        this.distance = distance;
        this.cargos = cargos;
    }

    public String getTransportName() {
        return transport.getName();
    }

    public List<Map.Entry<String, Integer>> getCargoNamesAndCounts() {
        return cargos.entrySet().stream().map(e -> Map.entry(e.getKey().getName(), e.getValue())).toList();
    }

    public double getDistance() {
        return distance;
    }

    public double getCost() {
        return cargos.entrySet().stream()
                .mapToDouble(e -> e.getKey().getWeight() * e.getKey().getCost() * e.getValue()).sum()
                + distance * transport.getOverheads();
    }

    public double getDuration() {
        return distance / transport.getSpeed();
    }
}
