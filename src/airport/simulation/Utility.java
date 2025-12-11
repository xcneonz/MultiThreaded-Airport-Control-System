package airport.simulation;

import java.util.concurrent.ThreadLocalRandom;

public class Utility {
    private static final String[] AIRLINES = {
        "Turki", 
        "Etihad", 
        "Flynas", 
        "Saudia", 
        "Qatar",
        "Delta",
        "Badr",
        "AirAsia"
    };

    public static String getRandomAirline() {
        return AIRLINES[ThreadLocalRandom.current().nextInt(AIRLINES.length)];
    }
}