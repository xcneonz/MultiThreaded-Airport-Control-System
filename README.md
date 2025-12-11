# MultiThreaded-Airport-Control-System
 A  Java simulation modeling Air Traffic Control (ATC), emergency landings, and concurrent ground services.

# ✈️ Asia Pacific Airport Simulation

A robust, multi-threaded simulation of airport operations built in Java. This project demonstrates core concurrency principles by modeling complex interactions between aircraft, Air Traffic Control (ATC), and limited ground resources without deadlocks or race conditions.

## Key Features

* **Advanced ATC Scheduling:** Uses a `PriorityBlockingQueue` to manage landing requests, ensuring Emergency planes (`{EMG}`) are proactively prioritized over normal flights.
* **Resource Pooling:** Implements `Semaphore` to manage limited ground slots (3), gates (3), and baggage tractors (2).
* **Mutual Exclusion:** Uses `ReentrantLock` to enforce strict single-access rules for the Runway and Refuel Truck.
* **Concurrent Ground Services:** Simulates parallel execution of Refueling and Baggage Handling using distinct threads for each service.
* **Thread-Safe Architecture:**
    * **Atomic Operations:** Uses `AtomicInteger` for thread-safe baggage counting.
    * **Memory Visibility:** Uses `volatile` for ATC signal flags.
    * **Synchronized Logging:** A custom thread-safe Logger prevents console output corruption.

## 🛠️ Tech Stack

* **Language:** Java (JDK 8+)
* **Concurrency Utilities:**
    * `java.util.concurrent.Semaphore`
    * `java.util.concurrent.locks.ReentrantLock`
    * `java.util.concurrent.PriorityBlockingQueue`
    * `java.util.concurrent.atomic.AtomicInteger`

## Simulation Workflow

1.  **Arrival:** Planes arrive at staggered intervals and request landing.
2.  **ATC Control:** The ATC monitors the `PriorityQueue`. If the airport is full, planes circle. Emergency planes cut the line.
3.  **Landing:** Planes acquire the Runway lock, land, and taxi to a gate.
4.  **Gate Services:**
    * **Passenger Exchange:** Sequential boarding by class (First -> Business -> Economy).
    * **Refueling:** Visual progress bar with exclusive truck access.
    * **Baggage:** Concurrent handling with a 15% chance of lost bags (Atomic counting).
5.  **Departure:** Planes undock, re-acquire the runway, and takeoff.

## Output Preview

```text
[18:26:38.165] [ATC       ] -> Ground slot secured for Turki104. Clearing for landing.
[18:26:38.166] [Turki104  ] -> Landing on the runway...
[18:26:39.655] [OmanAir105] -> Refueling Progress: [■---------] 10%
[18:26:40.229] [OmanAir105] -> WARNING: 1 bags lost during handling!