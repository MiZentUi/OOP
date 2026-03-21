package lr5.util.factory.transport;

import lr5.model.transport.WaterTransport;
import lr5.model.transport.Transport;
import lr5.model.transport.TransportInfo;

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
