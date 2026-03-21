package lr5.util.factory.transport;

import lr5.model.transport.LandTransport;
import lr5.model.transport.Transport;
import lr5.model.transport.TransportInfo;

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
