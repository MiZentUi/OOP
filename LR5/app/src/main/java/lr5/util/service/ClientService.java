package lr5.util.service;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import lr5.model.Order;
import lr5.model.Report;
import lr5.model.cargo.CargoInfo;
import lr5.model.transport.TransportInfo;
import lr5.util.sort.SortType;

public class ClientService {
    private final Scanner scanner;

    public ClientService() {
        scanner = new Scanner(System.in);
    }

    public String getLogicticFilename() {
        var defaultFilename = "logistic.csv";
        System.out.printf(String.format("Input logistic filename (default: %s): ", defaultFilename));
        var line = scanner.nextLine().strip();
        if (line.isEmpty()) {
            return defaultFilename;
        }
        return line;
    }

    public TransportInfo getTransportInfo(List<TransportInfo> transportInfo) {
        printTransport(transportInfo);
        System.out.printf("Select transport: ");
        try {
            return transportInfo.get(Integer.parseInt(scanner.nextLine()) - 1);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Integer getCargoCount(CargoInfo cargoInfo) {
        System.out.println(String.format("\n  %s \tweight: %.2f \tcost: %.2f",
                cargoInfo.name(), cargoInfo.weight(), cargoInfo.cost()));
        System.out.printf("Input count: ");
        try {
            return Integer.parseInt(scanner.nextLine()) - 1;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public String getExportFilename() {
        System.out.printf("\nInput export filename (default: false): ");
        var line = scanner.nextLine().strip();
        if (line.isEmpty()) {
            return null;
        }
        return line;
    }

    public boolean getBoolean(String message) {
        System.out.printf("\n%s [y/N]: ", message);
        var line = scanner.nextLine().strip().toLowerCase();
        if (line.isEmpty()) {
            return false;
        }
        if (line.equals("y")) {
            return true;
        }
        return false;
    }

    public List<SortType> getSortTypes() {
        System.out.println("\nSort types: ");
        for (var type : SortType.values()) {
            System.out.println("  " + type.toString().toLowerCase());
        }
        System.out.printf("Select sort types: ");
        var types = Arrays.stream(scanner.nextLine().strip().toUpperCase().split("\\s+"))
                .filter(s -> Arrays.stream(SortType.values()).map(SortType::toString).toList().contains(s))
                .map(SortType::valueOf)
                .toList();
        return types;
    }

    public String getString(String message) {
        System.out.printf("\n%s (default: none): ", message);
        var line = scanner.nextLine().strip();
        if (line.isEmpty()) {
            return null;
        }
        return line;
    }

    public Double getDouble(String message) {
        System.out.printf("\n%s: ", message);
        try {
            return Double.parseDouble(scanner.nextLine());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void printTransport(List<TransportInfo> transportInfo) {
        System.out.println("\nTransport: ");
        int counter = 0;
        for (TransportInfo info : transportInfo) {
            System.out.println(String.format("  %d. %s (%s) \toverheads: %.2f \tspeed: %.2f", ++counter, info.name(),
                    info.type().getName(), info.overheads(), info.speed()));
        }
    }

    public void printOrder(Order order) {
        System.out.println("Transport: " + order.getTransportName());
        System.out.println("  Total cost: " + order.getCost());
        System.out.println(String.format("  Duration: %.2f hours", order.getDuration()));
    }

    public void printReport(Report report) {
        System.out.println("\nReport: ");
        for (var order : report.orders()) {
            printOrder(order);
        }
    }
}
