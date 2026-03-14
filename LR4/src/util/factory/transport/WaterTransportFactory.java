package util.factory.transport;

import model.transport.WaterTransport;
import model.transport.Transport;
import model.transport.TransportInfo;

public class WaterTransportFactory implements TransportFactory {
    private final TransportInfo transportInfo;

    public WaterTransportFactory(TransportInfo transportInfo) {
        this.transportInfo = transportInfo;
    }

    @Override
    public Transport createTransport() {
        return new WaterTransport(transportInfo.name(), transportInfo.overheads(), transportInfo.speed());
    }
}
