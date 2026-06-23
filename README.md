# Advanced CPU Scheduling Analysis System

## Overview

Advanced CPU Scheduling Analysis System is a Java-based Operating Systems project that simulates and compares multiple CPU scheduling algorithms. The application allows users to manually enter process information, visualize scheduling execution, analyze performance metrics, and compare algorithms on the same workload.

The project was enhanced with arrival-aware scheduling, automated verification, algorithm comparison, and support for both preemptive and non-preemptive scheduling techniques.

---

## Features

### Scheduling Algorithms

* First Come First Serve (FCFS)
* Shortest Job First (SJF)
* Shortest Remaining Time First (SRTF)
* Round Robin (RR)
* Priority Scheduling

### Process Management

* Manual process input
* Arrival time support
* Burst time support
* Priority support
* Dynamic ready queue handling

### Performance Metrics

* Completion Time
* Waiting Time
* Turnaround Time
* Average Waiting Time
* Average Turnaround Time
* Total Execution Time

### Compare-All Mode

Run all scheduling algorithms on the same dataset and compare:

* Average Waiting Time
* Average Turnaround Time
* Total Execution Time

### Automated Verification

The project includes an AlgorithmVerifier module that validates:

* FCFS
* SJF
* SRTF
* Round Robin
* Priority Scheduling
* Compare-All functionality

---

## Project Structure

```text
src/main/java/
├── CPUScheduler.java
├── SchedulingGUI.java
├── FCFSPolicy.java
├── SJFPolicy.java
├── SRTFPolicy.java
├── RoundRobinPolicy.java
├── PriorityPolicy.java
├── CompareAllRunner.java
├── SimulationEngine.java
├── SimulationMetrics.java
├── AlgorithmVerifier.java
└── ...
```

---

## Technologies Used

* Java
* Java Swing
* Object-Oriented Programming
* Operating Systems Concepts
* CPU Scheduling Algorithms

---

## How to Run

### Compile

```bash
javac -encoding UTF-8 *.java
```

### Launch Application

```bash
java SchedulingGUI
```

### Run Verification Suite

```bash
java AlgorithmVerifier
```

---

## Learning Outcomes

* CPU Scheduling Algorithms
* Process Management
* Preemptive Scheduling
* Operating Systems Concepts
* Performance Analysis
* Software Testing
* Object-Oriented Design

---

## Future Improvements

* CPU Utilization Analysis
* Throughput Calculation
* Algorithm Recommendation Engine
* Export Reports
* Enhanced Scheduling Visualizations

```
```