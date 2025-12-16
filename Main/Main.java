package Main;
import Util.Logger;
import Persistence.ConfigManager;
import MVC.*;

public class Main {
    public static void main(String[] args) {
        Logger logger = new Logger("app.log");
        ConfigManager config;
        try {
            config = new ConfigManager("config.properties");

            logger.log("Программа запущена");
            System.out.println("Добро пожаловать!");

            View view = new View();
            Controller controller = new Controller(logger, config, view);

            // Автотесты
            if (config.isAutoTests()) {
                logger.log("Запуск автотестов...");
            }

            // Меню
            controller.mainMenu();
            logger.endSession();
            logger.close();
            System.out.println("------------------------");
            System.out.println("Сессия завершена.");
        } catch (Exception e) {
            System.err.println("Ошибка запуска программы: " + e.getMessage());
            logger.logError("Ошибка запуска программы: " + e.getMessage());
        }
    }
}
