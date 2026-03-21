package lr5;

import lr5.util.service.OrderService;
import lr5.util.service.ReaderService;
import lr5.util.service.WriterService;
import lr5.util.writer.FileWriter;
import lr5.util.service.ClientService;

public class App {
    public static void main(String[] args) {
        var clientService = new ClientService();
        var processor = new OrderService(clientService, new ReaderService(),
                new WriterService(clientService, new FileWriter()));
        processor.process();
    }
}
