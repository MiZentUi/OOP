package lr5.util.factory.transport;

import lr5.model.transport.AirTransport;
import lr5.model.transport.Transport;
import lr5.model.transport.TransportInfo;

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
