package airport.simulation;

import java.util.ArrayList;
import java.util.List;
import java.util.LongSummaryStatistics;
import java.util.concurrent.ThreadLocalRandom;

public class Main {

    public static void main(String[] args) throws InterruptedException {
        Logger.log("AIRPORT", "--- Welcome to Asia Pacific Airport ---");

        final int TOTAL_PLANES = 6;
        final int EMERGENCY_PLANE_ID = 5;

        Airport airport = new Airport(3, 3, 3); 
        
        AirTrafficController atc = new AirTrafficController(airport);
        List<Plane> planes = new ArrayList<>();
        List<Thread> planeThreads = new ArrayList<>();

        Thread atcThread = new Thread(atc);
        atcThread.start();

        for (int i = 1; i <= TOTAL_PLANES; i++) {
            boolean isEmergency = (i == EMERGENCY_PLANE_ID);
            Plane plane = new Plane(i, isEmergency, atc, airport);
            planes.add(plane);
            planeThreads.add(new Thread(plane));
        }

        Logger.log("AIRPORT", "--- Planes are now arriving... ---");
        for (int i = 0; i < planeThreads.size(); i++) {
            planeThreads.get(i).start();
            Thread.sleep(ThreadLocalRandom.current().nextInt(2500, 4000));
        }

        atc.stopAcceptingPlanes();
        Logger.log("AIRPORT", "All planes dispatched. No new arrivals will be accepted.");

        for (Thread thread : planeThreads) {
            thread.join();
        }
        atcThread.join();

        Logger.log("AIRPORT", "All flight operations completed. Generating final report.");
        
        printFinalReport(planes, airport);
    }

    public static void printFinalReport(List<Plane> planes, Airport airport) {
        int flightColWidth = 23; 
        int passColWidth = 19;
        int bagColWidth = 28;
        int statsRightColWidth = passColWidth + bagColWidth + 1;
        int totalWidth = flightColWidth + passColWidth + bagColWidth + 4;

        String separator = "+" + buildString("-", flightColWidth) + "+" + buildString("-", passColWidth) + "+" + buildString("-", bagColWidth) + "+";
        String topBorder = "+" + buildString("-", totalWidth) + "+";
        String statsSeparator = "+" + buildString("-", flightColWidth) + "+" + buildString("-", statsRightColWidth) + "+";
        
        System.out.println("\n\n" + topBorder);
        System.out.println("|" + centerString("FINAL SIMULATION REPORT", totalWidth) + "|");
        
        System.out.println(statsSeparator);
        System.out.println("|" + centerString("SANITY CHECK", flightColWidth) + "|" + centerString("GATE STATUS", statsRightColWidth) + "|");
        System.out.println(statsSeparator);
        
        int availableGates = airport.getAvailableGatePermits();
        int totalGates = airport.getTotalGates();
        String status = String.format(" -> %d / %d gates free", availableGates, totalGates);
        String check = (availableGates == totalGates) ? " Status: OK" : " Status: ERROR";
        
        System.out.printf("|%-" + flightColWidth + "s|%-" + statsRightColWidth + "s|\n", check, status);


        System.out.println(statsSeparator);
        System.out.println("|" + centerString("OVERALL STATS", flightColWidth) + "|" + centerString("WAIT TIME STATS (ms)", statsRightColWidth) + "|");
        System.out.println(statsSeparator);

        LongSummaryStatistics waitStats = planes.stream().mapToLong(Plane::getWaitingTime).summaryStatistics();
        int totalPassengers = planes.stream().mapToInt(Plane::getPassengersBoarded).sum();

        String planesServed = String.format(" Total Planes: %d", planes.size());
        String minWait = String.format(" -> Min Wait Time : %d", waitStats.getMin());
        System.out.printf("|%-" + flightColWidth + "s|%-" + statsRightColWidth + "s|\n", planesServed, minWait);
        
        String totalPax = String.format(" Total Passengers: %d", totalPassengers);
        String avgWait = String.format(" -> Avg Wait Time : %.0f", waitStats.getAverage());
        System.out.printf("|%-" + flightColWidth + "s|%-" + statsRightColWidth + "s|\n", totalPax, avgWait);

        String maxWait = String.format(" -> Max Wait Time : %d", waitStats.getMax());
        System.out.printf("|%-" + flightColWidth + "s|%-" + statsRightColWidth + "s|\n", "", maxWait);
        
        System.out.println(separator);
        System.out.println("|" + centerString("AIRLINES", flightColWidth) + "|" + centerString("PASSENGERS (B/C)", passColWidth) + "|" + centerString("BAGGAGE (FINAL/INIT)", bagColWidth) + "|");
        System.out.println(separator);

        for (Plane p : planes) {
            String passengerStat = String.format("%d / %d", p.getPassengersBoarded(), p.getPassengerCapacity());
            String baggageStat = String.format("%d / %d", p.getFinalBags(), p.getInitialBags());
            
            System.out.printf("|%-" + flightColWidth + "s|%-" + passColWidth + "s|%-" + bagColWidth + "s|\n", 
                centerString(p.getFlightNumber(), flightColWidth), 
                centerString(passengerStat, passColWidth), 
                centerString(baggageStat, bagColWidth));
        }

        System.out.println(separator + "\n");
    }

    private static String buildString(String character, int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(character);
        }
        return sb.toString();
    }

    private static String centerString(String text, int length) {
        if (text.length() >= length) {
            return text;
        }
        int padding = length - text.length();
        int padLeft = padding / 2;
        int padRight = padding - padLeft;
        return buildString(" ", padLeft) + text + buildString(" ", padRight);
    }
}