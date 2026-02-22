package Singleton;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;

// Уровни логирования
enum LogLevel {
    INFO, WARNING, ERROR
}

// Простейший Singleton Logger
class Logger {
    private static Logger instance;
    private LogLevel currentLevel = LogLevel.INFO;

    private Logger() {} // Приватный конструктор

    public static synchronized Logger getInstance() {
        if (instance == null) {
            instance = new Logger();
        }
        return instance;
    }

    public void setLogLevel(LogLevel level) {
        this.currentLevel = level;
    }

    public void log(String msg, LogLevel level) {
        // Простая фильтрация по уровню
        if (level.ordinal() >= currentLevel.ordinal()) {
            String logMsg = LocalDateTime.now() + " [" + level + "] " + msg;
            System.out.println(logMsg); // Сразу видим в консоли

            // Запись в файл
            try (PrintWriter out = new PrintWriter(new FileWriter("log.txt", true))) {
                out.println(logMsg);
            } catch (Exception e) {
                System.out.println("Ошибка записи: " + e);
            }
        }
    }
}

// Простой читатель логов
class LogReader {
    public void readErrors() {
        try (java.util.Scanner scanner = new java.util.Scanner(new java.io.File("log.txt"))) {
            System.out.println("\n=== Только ошибки ===");
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.contains("[ERROR]")) {
                    System.out.println(line);
                }
            }
        } catch (Exception e) {
            System.out.println("Файл лога пока пуст");
        }
    }
}

// Тестирование
public class SimpleLoggerTest {
    public static void main(String[] args) {
        System.out.println("=== ТЕСТ SINGLETON LOGGER ===\n");

        // Проверка Singleton
        Logger log1 = Logger.getInstance();
        Logger log2 = Logger.getInstance();
        System.out.println("Один экземпляр? " + (log1 == log2));

        // Меняем уровень на WARNING
        log1.setLogLevel(LogLevel.WARNING);

        // Создаем потоки
        Thread t1 = new Thread(() -> {
            Logger logger = Logger.getInstance();
            logger.log("Сообщение 1", LogLevel.INFO);
            logger.log("Ошибка 1", LogLevel.ERROR);
        });

        Thread t2 = new Thread(() -> {
            Logger logger = Logger.getInstance();
            logger.log("Сообщение 2", LogLevel.INFO);
            logger.log("Предупреждение 2", LogLevel.WARNING);
        });

        Thread t3 = new Thread(() -> {
            Logger logger = Logger.getInstance();
            logger.log("Ошибка 3", LogLevel.ERROR);
            logger.log("Инфо 3", LogLevel.INFO);
        });

        // Запускаем потоки
        t1.start();
        t2.start();
        t3.start();

        // Ждем завершения
        try {
            t1.join();
            t2.join();
            t3.join();
        } catch (InterruptedException e) {}

        // Читаем только ошибки
        new LogReader().readErrors();
    }
}