package util.factory.transport;

import model.transport.AirTransport;
import model.transport.Transport;
import model.transport.TransportInfo;

public class AirTransportFactory implements TransportFactory {
    private final TransportInfo transportInfo;

    public AirTransportFactory(TransportInfo transportInfo) {
        this.transportInfo = transportInfo;
    }

    @Override
    public Transport createTransport() {
        return new AirTransport(transportInfo.name(), transportInfo.overheads(), transportInfo.speed());
    }
}
