# Custom HTTP Load Balancer (Java)

A high-performance, multi-threaded **HTTP Load Balancer** built entirely using **core Java libraries** — no Spring Boot, no external frameworks.
This project demonstrates strong concepts of **distributed systems**, **concurrency**, and **networking**.

---

## Key Features

### **Round-Robin Scheduling**

Distributes incoming requests evenly across all backend servers.

### **Active Health Checks**

A background **Heartbeat Thread** pings each server every **5 seconds**.
If a server becomes unresponsive, it is automatically **removed from rotation**.
When it recovers, it is added back.

### **High Concurrency**

Uses a custom **Thread Pool** to process multiple client requests simultaneously without blocking.

### **LRU Caching**

Implements a thread-safe **Least Recently Used Cache** that returns frequent responses instantly, reducing backend load.

---

## Tech Stack

* **Language:** Java (Core Libraries only: `java.net`, `java.util.concurrent`)
* **Networking:** `HttpServer`, `HttpClient`
* **Concurrency:** `Executors`, `synchronized` blocks, `ScheduledExecutorService`
* **Data Structures:** `ArrayList` (Server List), `LinkedHashMap` (LRU Cache)
---

## Project Structure

```
.
├── LoadBalancer.java      # Main entry: routing, threads, health checks
├── BackendServer.java     # Simple mock backend HTTP server
├── SimpleCache.java       # Thread-safe LRU cache implementation
└── README.md              # Project documentation
```

---
