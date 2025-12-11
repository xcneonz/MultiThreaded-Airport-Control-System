package airport.simulation;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;

public class Passenger implements Runnable {

    private final int passengerId;
    private final int planeId;
    private final Action action;
    private final CountDownLatch latch;

    public enum Action {
        DISEMBARK, EMBARK
    }

    public Passenger(int passengerId, int planeId, Action action, CountDownLatch latch) {
        this.passengerId = passengerId;
        this.planeId = planeId;
        this.action = action;
        this.latch = latch;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(100, 500));

            if (action == Action.DISEMBARK) {
                 System.out.printf("Passenger %d has disembarked from Plane %d.%n", passengerId, planeId);
            } else {
                 System.out.printf("Passenger %d has boarded Plane %d.%n", passengerId, planeId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            latch.countDown();
        }
    }
}