package util.service;

import java.util.HashMap;

import model.Order;
import model.cargo.Cargo;
import model.cargo.CargoInfo;
import util.factory.CargoFactory;
import util.factory.transport.AirTransportFactory;
import util.factory.transport.LandTransportFactory;
import util.factory.transport.WaterTransportFactory;
import util.reader.Reader;

public class OrderService {
    private final String file = "logistic.csv";
    private final Reader reader;
    private final ClientService clientService;

    public OrderService(Reader reader, ClientService clientService) {
        this.reader = reader;
        this.clientService = clientService;
    }

    public void process() {
        reader.read(file);
        var transportInfo = reader.getTransportInfo();
        var cargosInfo = reader.getCargosInfo();

        var currentTransportInfo = clientService.getTransport(transportInfo);

        var factory = switch (currentTransportInfo.type()) {
            case AIR -> new AirTransportFactory(currentTransportInfo);
            case LAND -> new LandTransportFactory(currentTransportInfo);
            case WATER -> new WaterTransportFactory(currentTransportInfo);
        };

        var transport = factory.createTransport();

        var distance = clientService.getDistance();

        var cargos = new HashMap<Cargo, Integer>();
        for (CargoInfo info : cargosInfo) {
            cargos.put(CargoFactory.createCargo(info),
                    clientService.getCargoCount(info));
        }

        var order = new Order(transport, distance, cargos);
        clientService.printResult(order);
    }
}
