package model;

import java.util.Map;

import model.cargo.Cargo;
import model.transport.Transport;

public class Order {
    private final Transport transport;
    private final double distance;
    private final Map<Cargo, Integer> cargos;

    public Order(Transport transport, double distance, Map<Cargo, Integer> cargos) {
        this.transport = transport;
        this.distance = distance;
        this.cargos = cargos;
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
