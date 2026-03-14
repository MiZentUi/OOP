package model.transport;

import java.util.Arrays;

public enum TransportType {
    AIR("воздух"),
    LAND("земля"),
    WATER("вода");

    private String name;

    TransportType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public static TransportType fromName(String name) {
        return Arrays.stream(TransportType.values()).filter(t -> t.getName().equals(name.toLowerCase())).findFirst()
                .orElseThrow();
    }
}
