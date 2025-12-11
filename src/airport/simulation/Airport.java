package airport.simulation;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.IntStream;

public class Airport {

    private final Semaphore groundCapacity;
    private final Lock runway;
    private final Semaphore gates;
    private final ConcurrentLinkedQueue<Integer> availableGateIds;
    private final Lock refuelTruck;
    private final Semaphore baggageTractors;

    private final int totalGroundCapacity;
    private final int totalGates;

    public Airport(int groundCapacityCount, int gateCount, int baggageTractorCount) {

        this.groundCapacity = new Semaphore(groundCapacityCount, false);
        this.runway = new ReentrantLock(true);
        this.gates = new Semaphore(gateCount, true);
        this.refuelTruck = new ReentrantLock(true);
        this.baggageTractors = new Semaphore(baggageTractorCount, true);
        this.availableGateIds = new ConcurrentLinkedQueue<>();
        IntStream.rangeClosed(1, gateCount).forEach(availableGateIds::add);
        
        this.totalGroundCapacity = groundCapacityCount;
        this.totalGates = gateCount; 
    }

    private String buildGroundBar() {
        int groundUsed = totalGroundCapacity - groundCapacity.availablePermits();
        StringBuilder sb = new StringBuilder("AIRPORT GROUND: ");
        for (int i = 0; i < groundUsed; i++) {
            sb.append("█ ");
        }
        for (int i = 0; i < (totalGroundCapacity - groundUsed); i++) {
            sb.append("░ ");
        }

        if (totalGroundCapacity > 0)
        {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString() + ""; 
    }

    private synchronized void logGroundStatus() {
        Logger.log("AIRPORT", buildGroundBar());
    }

    public boolean tryEnterAirportGrounds() {
        if (groundCapacity.tryAcquire()) {
            logGroundStatus();
            return true;
        }
        return false;
    }

    public void enterAirportGrounds() throws InterruptedException {
        groundCapacity.acquire();
        logGroundStatus();
    }

    public void leaveAirportGrounds() {
        groundCapacity.release();
        logGroundStatus(); 
    }


    public void acquireRunwayForLanding() {
        runway.lock();
    }

    public void releaseRunwayAfterLanding() {
        runway.unlock();
    }

    public int acquireGate(Plane plane) throws InterruptedException {
        gates.acquire();
        return availableGateIds.poll();
    }

    public void releaseGate(int gateId) {
        availableGateIds.add(gateId);
        gates.release();
    }

    public void acquireRefuelTruck() {
        refuelTruck.lock();
    }

    public void releaseRefuelTruck() {
        refuelTruck.unlock();
    }

    public void acquireBaggageTractor() throws InterruptedException {
        baggageTractors.acquire();
    }

    public void releaseBaggageTractor() {
        baggageTractors.release();
    }

    public void acquireRunwayForTakeoff() {
        runway.lock();
    }

    public void releaseRunwayAfterTakeoff() {
        runway.unlock();
    }
    
    public int getAvailableGatePermits() {
        return gates.availablePermits();
    }

    public int getTotalGates() {
        return this.totalGates;
    }
}