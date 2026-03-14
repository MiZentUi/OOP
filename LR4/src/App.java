import util.reader.CsvReader;
import util.service.ClientService;
import util.service.OrderService;

public class App {
    public static void main(String[] args) throws Exception {
        var processor = new OrderService(CsvReader.getInstance(), new ClientService());
        processor.process();
    }
}
