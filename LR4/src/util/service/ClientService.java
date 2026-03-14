package util.service;

import java.util.List;
import java.util.Scanner;

import model.Order;
import model.cargo.CargoInfo;
import model.transport.TransportInfo;

public class ClientService {
    private final Scanner scanner;

    public ClientService() {
        scanner = new Scanner(System.in);
    }

    private void printTransport(List<TransportInfo> transportInfo) {
        System.out.println("Transport: ");
        int counter = 0;
        for (TransportInfo info : transportInfo) {
            System.out.println(String.format("  %d. %s (%s) \toverheads: %.2f \tspeed: %.2f", ++counter, info.name(),
                    info.type().getName(), info.overheads(), info.speed()));
        }
    }

    public TransportInfo getTransport(List<TransportInfo> transportInfo) {
        printTransport(transportInfo);
        System.out.printf("Select transport: ");
        return transportInfo.get(scanner.nextInt() - 1);
    }

    public double getDistance() {
        System.out.printf("\nInput distance: ");
        var distance = scanner.nextDouble();
        System.out.println();
        return distance;
    }

    public int getCargoCount(CargoInfo cargoInfo) {
        System.out.println(String.format("  %s \tweight: %.2f \tcost: %.2f",
                cargoInfo.name(), cargoInfo.weight(), cargoInfo.cost()));
        System.out.printf("Input count: ");
        return scanner.nextInt();
    }

    public void printResult(Order order) {
        System.out.println("\nResult: ");
        System.out.println("  Total cost: " + order.getCost());
        System.out.println(String.format("  Duration: %.2f hours", order.getDuration()));
    }
}
