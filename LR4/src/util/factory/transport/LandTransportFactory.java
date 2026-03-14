package util.factory.transport;

import model.transport.LandTransport;
import model.transport.Transport;
import model.transport.TransportInfo;

public class LandTransportFactory implements TransportFactory {
    private final TransportInfo transportInfo;

    public LandTransportFactory(TransportInfo transportInfo) {
        this.transportInfo = transportInfo;
    }

    @Override
    public Transport createTransport() {
        return new LandTransport(transportInfo.name(), transportInfo.overheads(), transportInfo.speed());
    }
}
