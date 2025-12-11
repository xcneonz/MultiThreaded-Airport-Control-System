package airport.simulation;

import java.util.concurrent.PriorityBlockingQueue;

public class AirTrafficController implements Runnable {

    private final PriorityBlockingQueue<Plane> landingQueue;
    private volatile boolean isAcceptingPlanes = true;
    private final Airport airport; 

    public AirTrafficController(Airport airport) {
        this.landingQueue = new PriorityBlockingQueue<>();
        this.airport = airport; 
        Logger.log("ATC", "Online. The skies are under control.");
    }

    @Override
    public void run() {
        while (isAcceptingPlanes || !landingQueue.isEmpty()) {
            try {
                Plane plane = landingQueue.peek();

                if (plane != null) {
                    if (airport.tryEnterAirportGrounds()) {
                    
                        landingQueue.poll();
                        
                        Logger.log("ATC", "Ground slot secured for " + plane.getFlightNumber() + ". Clearing for landing.");
                        plane.grantLandingClearance();
                    } else {
                     
                        Thread.sleep(500); 
                    }
                } else {
                  
                    Thread.sleep(500);
                }
            } catch (InterruptedException e) {
                if (!isAcceptingPlanes) break;
                Logger.log("ATC", "Interrupted.");
            }
        }
        Logger.log("ATC", "Landing queue processed. Shutting down.");
    }


    public void requestLanding(Plane plane) {
        if (isAcceptingPlanes) {
            Logger.log("ATC", plane.getFlightNumber() + " requesting landing. Adding to queue.");
            landingQueue.add(plane);
        }
    }

    public void stopAcceptingPlanes() {
        this.isAcceptingPlanes = false;
    }
}