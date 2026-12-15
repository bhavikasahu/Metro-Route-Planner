# Metro Route Planner (PS No. 85)
A beginner-friendly Java console application that finds metro routes using
Breadth-First Search (BFS) and Dijkstra's shortest path algorithm.
Metro network
- Blue Line: Airport - Central - Market - University
- Red Line: Market - Mall - Stadium
- Interchange: Market
- Fare: Rs. 10 per stop
Connection	Travel time
Airport - Central	5 minutes
Central - Market	4 minutes
Market - University	6 minutes
Market - Mall	3 minutes
Mall - Stadium	4 minutes
All connections are bidirectional.
Features
1. Fewest-stop route using BFS and a Queue.
2. Fastest route using Dijkstra and a PriorityQueue.
3. Stack-based route reconstruction using a parent array.
4. Close and reopen stations for maintenance.
5. Display the metro network and closed stations.
6. Case-insensitive station lookup and input validation.
Requirements
- Java JDK (Java 8 or later)
- Command Prompt, Terminal, or an IDE
Compile and run
Place MetroRoutePlanner.java in your working directory, then run:
javac MetroRoutePlanner.java
java MetroRoutePlanner
Menu
1. Plan Route (Fewest Stops - BFS)
2. Plan Route (Fastest Route - Dijkstra)
3. Close Station
4. Reopen Station
5. Display Metro Network
6. Display Closed Stations
7. Exit
Sample routes
Fewest stops: Airport to Stadium
Route: Airport -> Central -> Market -> Mall -> Stadium
Stops: 4 | Fare: Rs. 40
Total travel time: 16 minutes
Fastest route: University to Mall
Route: University -> Market -> Mall
Stops: 2 | Fare: Rs. 20
Total travel time: 9 minutes
Same source and destination: Central to Central
You are already at Central.
Stops: 0 | Fare: Rs. 0
Total travel time: 0 minutes
Algorithms and complexity
Let V be the number of stations and E the number of connections.
- BFS: O(V + E) time and O(V) auxiliary space.
- Dijkstra with a binary-heap PriorityQueue: O((V + E) log V) time and
  O(V) auxiliary space (the adjacency list itself uses O(V + E)).
- Route reconstruction: O(V) time and O(V) stack space in the worst case.
BFS is appropriate for fewest stops because every connection counts as one
edge, so an unweighted BFS discovers a path with the minimum edge count.
Dijkstra is appropriate for fastest travel because each edge has a travel-time
weight and all weights are non-negative.
Notes
This is an educational simulation. It uses a fixed sample network and does not
connect to live metro services, real-time train schedules, or ticketing systems.
