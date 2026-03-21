package lr5.util.factory;

import lr5.model.cargo.Cargo;
import lr5.model.cargo.CargoInfo;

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
