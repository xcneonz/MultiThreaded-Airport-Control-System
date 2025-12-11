package airport.simulation;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Logger {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    private final String source;

    public Logger(String source) {
        this.source = source;
    }

    public void log(String message) {
        logMessage(this.source, message);
    }

    public static void log(String source, String message) {
        logMessage(source, message);
    }

    private static synchronized void logMessage(String source, String message) {
        String timestamp = LocalDateTime.now().format(TIME_FORMATTER);
        System.out.printf("[%s] [%-10s] -> %s%n", timestamp, source, message);
    }
}

