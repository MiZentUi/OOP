package lr5.util.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import lr5.model.Order;
import lr5.model.Report;
import lr5.model.cargo.Cargo;
import lr5.model.cargo.CargoInfo;
import lr5.model.transport.TransportInfo;
import lr5.util.factory.CargoFactory;
import lr5.util.factory.transport.AirTransportFactory;
import lr5.util.factory.transport.LandTransportFactory;
import lr5.util.factory.transport.TransportFactory;
import lr5.util.factory.transport.WaterTransportFactory;
import lr5.util.filter.DoubleFilter;
import lr5.util.filter.FilterComposite;
import lr5.util.filter.StringFilter;
import lr5.util.sort.CostSortHandler;
import lr5.util.sort.DurationSortHandler;
import lr5.util.sort.NameSortHandler;
import lr5.util.sort.SortHandler;

public class OrderService {
    private final ClientService clientService;
    private final ReaderService readerService;
    private final WriterService writerService;

    public OrderService(ClientService clientService, ReaderService readerService, WriterService writerService) {
        this.clientService = clientService;
        this.readerService = readerService;
        this.writerService = writerService;
    }

    public void process() {
        var logisticFilename = clientService.getLogicticFilename();
        readerService.read(logisticFilename);
        var transportInfo = readerService.getTransportInfo();
        var cargosInfo = readerService.getCargosInfo();

        cargosInfo = filterCargos(cargosInfo);
        var cargos = new HashMap<Cargo, Integer>();
        for (CargoInfo info : cargosInfo) {
            cargos.put(CargoFactory.createCargo(info),
                    clientService.getCargoCount(info));
        }

        var distance = clientService.getDouble("Input distance");

        transportInfo = filterTransport(transportInfo);
        var currentTransportInfo = clientService.getTransportInfo(transportInfo);

        var orders = new ArrayList<Order>();

        if (currentTransportInfo != null) {
            var transport = getTransportFactory(currentTransportInfo).createTransport();
            orders.add(new Order(transport, distance, cargos));
        } else {
            for (var info : transportInfo) {
                var transport = getTransportFactory(info).createTransport();
                orders.add(new Order(transport, distance, cargos));
            }
        }

        var report = new Report(orders);

        report = sort(report);

        clientService.printReport(report);

        var exportFilename = clientService.getExportFilename();

        if (exportFilename != null) {
            writerService.write(report, exportFilename);
        }
    }

    private TransportFactory getTransportFactory(TransportInfo transportInfo) {
        return switch (transportInfo.type()) {
            case AIR -> new AirTransportFactory(transportInfo);
            case LAND -> new LandTransportFactory(transportInfo);
            case WATER -> new WaterTransportFactory(transportInfo);
        };
    }

    private Report sort(Report report) {
        SortHandler beginSortHandler = null;
        SortHandler currentSortHandler = null;
        for (var type : clientService.getSortTypes()) {
            var sortHandler = switch (type) {
                case NAME -> new NameSortHandler();
                case COST -> new CostSortHandler();
                case DURATION -> new DurationSortHandler();
            };
            if (beginSortHandler == null) {
                beginSortHandler = sortHandler;
                currentSortHandler = beginSortHandler;
            } else {
                currentSortHandler.setNext(sortHandler);
            }
        }
        if (beginSortHandler == null) {
            return report;
        }
        return beginSortHandler.sort(report);
    }

    private List<CargoInfo> filterCargos(List<CargoInfo> cargoInfos) {
        var filterComposite = new FilterComposite<CargoInfo>();

        var exName = clientService.getString("Write name for removal from cargos");
        if (exName != null) {
            filterComposite.addFilter(new StringFilter<CargoInfo>(CargoInfo::name,
                    name -> !name.toLowerCase().contains(exName.toLowerCase())));
        }
        var maxCost = clientService.getDouble("Write max cost of cargo");
        if (maxCost != null) {
            filterComposite.addFilter(new DoubleFilter<CargoInfo>(CargoInfo::cost, cost -> cost <= maxCost));
        }
        var maxWeight = clientService.getDouble("Write max weight of cargo");
        if (maxWeight != null) {
            filterComposite.addFilter(new DoubleFilter<CargoInfo>(CargoInfo::weight, weight -> weight <= maxWeight));
        }

        return filterComposite.filter(cargoInfos);
    }

    private List<TransportInfo> filterTransport(List<TransportInfo> items) {
        var filterComposite = new FilterComposite<TransportInfo>();

        var exName = clientService.getString("Write name for removal from transport");
        if (exName != null) {
            filterComposite
                    .addFilter(new StringFilter<TransportInfo>(TransportInfo::name,
                            name -> !name.toLowerCase().contains(exName.toLowerCase())));
        }
        var maxOverheads = clientService.getDouble("Write max overheads of transport");
        if (maxOverheads != null) {
            filterComposite.addFilter(
                    new DoubleFilter<TransportInfo>(TransportInfo::overheads, overheads -> overheads <= maxOverheads));
        }
        var maxSpeed = clientService.getDouble("Write max speed of transport");
        if (maxSpeed != null) {
            filterComposite
                    .addFilter(new DoubleFilter<TransportInfo>(TransportInfo::speed, speed -> speed <= maxSpeed));
        }

        return filterComposite.filter(items);
    }
}
