package airport.simulation;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class BaggageHandling implements Runnable {

    private final Plane plane;
    private final Airport airport;
    private final Logger logger;

    public BaggageHandling(Plane plane, Airport airport) {
        this.plane = plane;
        this.airport = airport;
        this.logger = new Logger(plane.getFlightNumber()); 
    }

    @Override
    public void run() {
        try {
            airport.acquireBaggageTractor();
            logger.log("Baggage tractor acquired.");
            
            Thread.sleep(ThreadLocalRandom.current().nextInt(500, 1000));
            
            AtomicInteger bags = plane.getFinalBagsAtomic();
            int initialBags = plane.getInitialBags();
            if (ThreadLocalRandom.current().nextDouble() < 0.15) { // 15% chance to lose bags
                int lostBags = ThreadLocalRandom.current().nextInt(1, 3);
                bags.addAndGet(-lostBags);
                logger.log("WARNING: " + lostBags + " bags lost during handling!");
            }

            Thread.sleep(ThreadLocalRandom.current().nextInt(500, 1000)); 
            logger.log("Baggage handling complete. Final count: " + bags.get() + "/" + initialBags + ".");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            airport.releaseBaggageTractor();
        }
    }
}