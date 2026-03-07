import java.util.List;

import infrastructure.LocalCacheService;
import infrastructure.RandomSQLDatabase;
import infrastructure.notifier.Logger;
import infrastructure.notifier.SmtpMailer;
import infrastructure.notifier.TelegramBot;
import models.Address;
import models.Item;
import models.cards.GoldCard;
import models.orders.PremiumOrder;
import staff.HumanManager;
import staff.RobotPacker;
import staff.Warehouse;

/**
 * Точка входа в приложение.
 */
public class App {
    public static void main(String[] args) {
        // 1. Создание заказа
        var order = new PremiumOrder(
                "ORD-256-X",
                List.of(
                        new Item("1", "Thermal Clips", 1500),
                        new Item("2", "UNATCO Pass Card", 50)),
                "jeevacation@gmail.com",
                new Address("Agartha", "33 Thomas Street", "[REDACTED]"),
                new GoldCard());

        // 2. Инициализация процессора
        var repository = new RandomSQLDatabase();
        var mailer = new SmtpMailer("smtp.google.com");
        var bot = new TelegramBot("90273467834:hash");
        var logger = new Logger();
        var processor = new OrderProcessor(repository, new LocalCacheService(), List.of(mailer, bot, logger));

        // 3. Обработка заказа
        try {
            processor.Process(order);
        } catch (Exception e) {
            System.out.println("Failed to process order: ");
            throw new RuntimeException(e);
        }

        // 4. Работа с обслуживанием
        System.out.println("\nTesting Warehouse Stuff:");
        var workers = List.of(
                new HumanManager(),
                new RobotPacker("George Droid"));

        Warehouse.manageWarehouse(workers);

        System.out.println("Logs: ");
        logger.getLogs().forEach(System.out::println);
    }
}
