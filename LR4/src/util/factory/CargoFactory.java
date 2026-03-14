package util.factory;

import model.cargo.Cargo;
import model.cargo.CargoInfo;

public class CargoFactory {
    private CargoFactory() {
    }

    public static Cargo createCargo(CargoInfo info) {
        return Cargo.builder()
                .name(info.name())
                .weight(info.weight())
                .cost(info.cost())
                .build();
    }
}
