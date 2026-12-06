# RescueRoute

**Emergency response simulation | Java Swing + JavaScript**

An interactive city navigation project demonstrating weighted graph traversal, autonomous vehicle routing, and resource management.

## Play in your browser
[Launch RescueRoute](https://shahariarfahimdev.github.io/RescueRoute/) (requires GitHub Pages to be enabled).

## Mission
Dispatch a rescue vehicle to collect three stranded civilians and deliver them to a hospital, one passenger at a time. Avoid blocked buildings, account for damaged roads, and refuel when necessary.

## Features
- Animated rescue vehicle and highlighted planned routes
- Dijkstra shortest-path algorithm with weighted roads
- Fuel management, hospital deliveries and passenger capacity
- Start, pause, resume, reset and adjustable animation speed
- Live movement history and planning time
- Responsive browser simulator and Java Swing desktop application

## Run locally
Open `index.html` in a browser for the web version. For Java, import the project into Eclipse and run `rescueroute.RescueSimulator` as a Java Application. Java Swing requires `java.desktop` in a modular project.

## Algorithm
Each navigable tile is a graph vertex, connected to its orthogonal neighbors. Normal roads cost one fuel unit; damaged roads cost three. Dijkstra finds a minimum-cost path to each candidate destination. Greedy destination selection and fuel-reserve checks guide the mission. This does not guarantee a globally optimal rescue schedule.

## Technology
Java, Swing, AWT, HTML, CSS, JavaScript, graph algorithms and priority queues (Java implementation).

## Scope
One sample city map. Educational simulation only; not a real emergency dispatch system.

Developed by Shahariar Fahim with AI-assisted development.

## Portfolio navigation

**Featured project · Project 1 of 27.** Weighted-graph routing and emergency-response simulation.

[Browse projects in recommended order](https://github.com/shahariarfahimdev/ShahariarFahimDev-Studio#project-index--recommended-viewing-order).
