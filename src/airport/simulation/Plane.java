package airport.simulation;

import java.util.LinkedHashMap; 
import java.util.Map; 
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class Plane implements Runnable, Comparable<Plane> {

    private final String flightNumber;
    private final int priority;
    private final int passengerCapacity;
    private final AirTrafficController atc;
    private final Airport airport;
    private final Logger logger;
    private final Semaphore landingClearance = new Semaphore(0);
    private final long creationTime;
    private long waitingTime;
    private final int initialBags;
    private final AtomicInteger finalBags;
    
    private int passengersBoarded;

    public Plane(int id, boolean isEmergency, AirTrafficController atc, Airport airport) {
        this.atc = atc;
        this.airport = airport;
        this.priority = isEmergency ? 10 : 1;
        this.creationTime = System.currentTimeMillis();
        String airline = Utility.getRandomAirline();
        this.flightNumber = airline + (100 + id) + (isEmergency ? "{EMG}" : "");
        this.logger = new Logger(this.flightNumber);
        this.passengerCapacity = ThreadLocalRandom.current().nextInt(40, 51);
        this.initialBags = passengerCapacity;
        this.finalBags = new AtomicInteger(initialBags);
    }

    @Override
    public void run() {
        try {
            logger.log("Arriving in airspace, requesting landing permission.");
            atc.requestLanding(this);
            
            landingClearance.acquire(); 
            
            this.waitingTime = System.currentTimeMillis() - creationTime;

                
            try {
                landAndTaxiToGate();
                int gateId = airport.acquireGate(this);
                try {
                    logger.log("Docked at Gate " + gateId + ".");
                    performGateServices(gateId);
                } finally {
                    logger.log("Undocking from Gate " + gateId + ".");
                    airport.releaseGate(gateId);
                }
                takeoff();
            } finally {
                logger.log("Has left AP Airport airspace. Have a safe flight!");
                airport.leaveAirportGrounds();
            }

        } catch (InterruptedException e) {
            logger.log("ERROR: Flight was interrupted.");
        }
    }

    private void landAndTaxiToGate() throws InterruptedException {
        airport.acquireRunwayForLanding();
        try {
            logger.log("Landing on the runway...");
            Thread.sleep(1500);
        } finally {
            airport.releaseRunwayAfterLanding();
        }
        logger.log("Coasting to the gate...");
        Thread.sleep(1500);
    }

    private void performGateServices(int gateId) throws InterruptedException {
        logger.log("Starting services at Gate " + gateId + ".");
        
        Thread passengerThread = createPassengerExchangeThread();
        passengerThread.start();
        passengerThread.join(); 

        Thread baggageThread = new Thread(new BaggageHandling(this, airport));
        Thread refuelingThread = createRefuelingThread();
        baggageThread.start();
        refuelingThread.start();
        baggageThread.join();
        refuelingThread.join();
        
        logger.log("All services complete.");
    }
    
private Thread createRefuelingThread() {
        return new Thread(() -> {
            try {
                airport.acquireRefuelTruck();
                try {
                    logger.log("Refuel truck acquired. Starting refueling...");
                    
                    
                    for (int i = 10; i <= 100; i += 10) {
                        StringBuilder progressBar = new StringBuilder();
                        int filledBlocks = i / 10;
                        for (int j = 0; j < 10; j++) {
                            
                       
                            if (j < filledBlocks) {
                                progressBar.append("■"); 
                            } else {
                                progressBar.append("-"); 
                            }
                           

                        }
                        
                       
                        logger.log(String.format("Refueling Progress: [%s] %d%%", progressBar.toString(), i));
                        Thread.sleep(400); 
                    }
                    logger.log("Refueling complete.");
                    
                } finally {
                    airport.releaseRefuelTruck();
                }
            } catch (InterruptedException e) {
                logger.log("ERROR: Refueling was interrupted.");
            }
        });
    }

    private Thread createPassengerExchangeThread() {
        return new Thread(() -> {
            try {
                logger.log("Disembarking " + passengerCapacity + " passengers...");
                Thread.sleep(1500);
                logger.log("Cleaning and resupplying aircraft...");
                Thread.sleep(2000);
                
                logger.log("Preparing to board " + passengerCapacity + " new passengers by class.");

                // preserve the boarding order
                Map<String, Integer> passengerClasses = new LinkedHashMap<>();
                
                // Calculate passenger distribution
                int firstClassPax = (int) (passengerCapacity * 0.10);
                int businessClassPax = (int) (passengerCapacity * 0.20);
                int economyClassPax = passengerCapacity - firstClassPax - businessClassPax;
                
                passengerClasses.put("First Class", firstClassPax);
                passengerClasses.put("Business Class", businessClassPax);
                passengerClasses.put("Economy Class", economyClassPax);

                int totalBoarded = 0;

                for (Map.Entry<String, Integer> entry : passengerClasses.entrySet()) {
                    String className = entry.getKey();
                    int classSize = entry.getValue();

                    if (classSize == 0) continue; 

                    logger.log(String.format("%s (%d pax) heading to security.", className, classSize));
                    Thread.sleep(500);

                    int deniedInClass = 0;
                    if (ThreadLocalRandom.current().nextDouble() < 0.10) { 
                        deniedInClass = ThreadLocalRandom.current().nextInt(1, Math.min(classSize, 3) + 1);
                    }
                    
                    int passedSecurity = classSize - deniedInClass;
                    totalBoarded += passedSecurity;

                    if (deniedInClass > 0) {
                        logger.log(String.format("SECURITY: %s -> %d passed, %d dismissed.", className, passedSecurity, deniedInClass));
                    }
                    
                    logger.log(String.format("%s (%d pax) have boarded.", className, passedSecurity));
                    Thread.sleep(500);
                }
                
                this.passengersBoarded = totalBoarded;
                logger.log(String.format("Passenger exchange complete. Total boarded: %d.", totalBoarded));

            } 
            
            catch (InterruptedException e) {
               logger.log("ERROR: Passenger exchange was interrupted.");
            }
        });
    }


    private void takeoff() throws InterruptedException {
        logger.log("Coasting to runway for takeoff...");
        Thread.sleep(1500);
        airport.acquireRunwayForTakeoff();
        try {
            logger.log("Taking off from the runway...");
            Thread.sleep(1500);
        } finally {
            airport.releaseRunwayAfterTakeoff();
        }
    }

    public void grantLandingClearance() { landingClearance.release(); }
    public String getFlightNumber() { return flightNumber; }
    public long getWaitingTime() { return waitingTime; }
    public int getInitialBags() { return initialBags; }
    public int getFinalBags() { return finalBags.get(); }
    public int getPassengerCapacity() { return passengerCapacity; }
    public int getPassengersBoarded() { return passengersBoarded; }
    @Override
    public int compareTo(Plane other)
    {
         return Integer.compare(other.priority, this.priority);
    }
    public AtomicInteger getFinalBagsAtomic() { return finalBags; }
}