import java.util.*;

/**
 * Metro Route Planner - Problem Statement 85
 * Console-based metro route planner using Graph, BFS, Dijkstra and Stack.
 */
public class MetroRoutePlanner {

    private static final int FARE_PER_STOP = 10;
    private final String[] stations = {
        "Airport", "Central", "Market", "University", "Mall", "Stadium"
    };

    // Maps station names (in lowercase) to their vertex indices.
    private final HashMap<String, Integer> stationMap = new HashMap<>();

    // Weighted adjacency list: each edge stores a neighbouring station and travel time.
    private final ArrayList<Edge>[] graph;

    // true means the station is available; false means it is closed.
    private final boolean[] stationAvailable;

    private final Scanner scanner = new Scanner(System.in);

    @SuppressWarnings("unchecked")
    public MetroRoutePlanner() {
        graph = new ArrayList[stations.length];
        stationAvailable = new boolean[stations.length];

        for (int i = 0; i < stations.length; i++) {
            graph[i] = new ArrayList<>();
            stationAvailable[i] = true;
            stationMap.put(stations[i].toLowerCase(Locale.ROOT), i);
        }

        // Blue Line
        addConnection("Airport", "Central", 5);
        addConnection("Central", "Market", 4);
        addConnection("Market", "University", 6);

        // Red Line. Market is the interchange station.
        addConnection("Market", "Mall", 3);
        addConnection("Mall", "Stadium", 4);
    }

    private static class Edge {
        int destination;
        int travelTime;

        Edge(int destination, int travelTime) {
            this.destination = destination;
            this.travelTime = travelTime;
        }
    }

    private static class Node implements Comparable<Node> {
        int station;
        int distance;

        Node(int station, int distance) {
            this.station = station;
            this.distance = distance;
        }

        @Override
        public int compareTo(Node other) {
            return Integer.compare(this.distance, other.distance);
        }
    }

    private static class RouteResult {
        int stops;
        int travelTime;
        int fare;

        RouteResult(int stops, int travelTime, int fare) {
            this.stops = stops;
            this.travelTime = travelTime;
            this.fare = fare;
        }
    }

    private void addConnection(String first, String second, int time) {
        int u = stationMap.get(first.toLowerCase(Locale.ROOT));
        int v = stationMap.get(second.toLowerCase(Locale.ROOT));

        // Add both directions because every metro connection is bidirectional.
        graph[u].add(new Edge(v, time));
        graph[v].add(new Edge(u, time));
    }

    private int getStationIndex(String stationName) {
        if (stationName == null) {
            return -1;
        }
        return stationMap.getOrDefault(stationName.trim().toLowerCase(Locale.ROOT), -1);
    }

    /**
     * BFS finds a route with the minimum number of edges (stops).
     * The returned array stores the parent of every visited vertex.
     */
    public int[] bfs(int source, int destination) {
        int[] parent = new int[stations.length];
        boolean[] visited = new boolean[stations.length];
        Arrays.fill(parent, -1);

        if (!stationAvailable[source] || !stationAvailable[destination]) {
            return parent;
        }

        Queue<Integer> queue = new LinkedList<>();
        visited[source] = true;
        parent[source] = source;
        queue.offer(source);

        while (!queue.isEmpty()) {
            int current = queue.poll();

            if (current == destination) {
                break;
            }

            for (Edge edge : graph[current]) {
                int next = edge.destination;

                if (stationAvailable[next] && !visited[next]) {
                    visited[next] = true;
                    parent[next] = current;
                    queue.offer(next);
                }
            }
        }
        return parent;
    }

    /**
     * Dijkstra finds the route with the minimum total travel time.
     * The returned array stores the parent of every reached vertex.
     */
    public int[] dijkstra(int source, int destination) {
        int[] parent = new int[stations.length];
        int[] distance = new int[stations.length];
        Arrays.fill(parent, -1);
        Arrays.fill(distance, Integer.MAX_VALUE);

        if (!stationAvailable[source] || !stationAvailable[destination]) {
            return parent;
        }

        PriorityQueue<Node> priorityQueue = new PriorityQueue<>();
        distance[source] = 0;
        parent[source] = source;
        priorityQueue.offer(new Node(source, 0));

        while (!priorityQueue.isEmpty()) {
            Node current = priorityQueue.poll();
            int u = current.station;

            // Ignore an outdated queue entry.
            if (current.distance != distance[u]) {
                continue;
            }

            if (u == destination) {
                break;
            }

            for (Edge edge : graph[u]) {
                int v = edge.destination;

                if (!stationAvailable[v]) {
                    continue;
                }

                int newDistance = distance[u] + edge.travelTime;
                if (newDistance < distance[v]) {
                    distance[v] = newDistance;
                    parent[v] = u;
                    priorityQueue.offer(new Node(v, newDistance));
                }
            }
        }
        return parent;
    }

    private int calculateFare(int numberOfStops) {
        return numberOfStops * FARE_PER_STOP;
    }

    /**
     * Rebuilds a route by following parent links backwards from destination.
     * A Stack reverses that order so stations are printed source-to-destination.
     */
    private void reconstructAndDisplayRoute(int source, int destination, int[] parent) {
        if (source == destination) {
            System.out.println("You are already at " + stations[source] + ".");
            System.out.println("Stops: 0 | Fare: Rs. 0");
            System.out.println("Total travel time: 0 minutes");
            return;
        }

        if (parent[destination] == -1) {
            System.out.println("No route available.");
            return;
        }

        Stack<Integer> routeStack = new Stack<>();
        int current = destination;

        while (current != source) {
            if (current == -1) {
                System.out.println("No route available.");
                return;
            }
            routeStack.push(current);
            current = parent[current];
        }
        routeStack.push(source);

        ArrayList<Integer> route = new ArrayList<>();
        while (!routeStack.isEmpty()) {
            route.add(routeStack.pop());
        }

        int totalTravelTime = 0;
        System.out.print("Route: ");
        for (int i = 0; i < route.size(); i++) {
            int station = route.get(i);
            System.out.print(stations[station]);

            if (i < route.size() - 1) {
                System.out.print(" -> ");
                totalTravelTime += getTravelTime(station, route.get(i + 1));
            }
        }

        int stops = route.size() - 1;
        int fare = calculateFare(stops);

        System.out.println();
        System.out.println("Stops: " + stops + " | Fare: Rs. " + fare);
        System.out.println("Total travel time: " + totalTravelTime + " minutes");
    }

    private int getTravelTime(int from, int to) {
        for (Edge edge : graph[from]) {
            if (edge.destination == to) {
                return edge.travelTime;
            }
        }
        return 0; // A reconstructed route should always use an existing edge.
    }

    private void planRoute(int algorithmChoice) {
        String sourceName = readStationName("Enter source station: ");
        if (sourceName == null) {
            return;
        }

        String destinationName = readStationName("Enter destination station: ");
        if (destinationName == null) {
            return;
        }

        int source = getStationIndex(sourceName);
        int destination = getStationIndex(destinationName);

        if (source == -1) {
            System.out.println("Station " + sourceName.trim() + " not found.");
            return;
        }
        if (destination == -1) {
            System.out.println("Station " + destinationName.trim() + " not found.");
            return;
        }

        if (!stationAvailable[source]) {
            System.out.println("Source station " + stations[source] + " is closed.");
            return;
        }
        if (!stationAvailable[destination]) {
            System.out.println("Destination station " + stations[destination] + " is closed.");
            return;
        }

        int[] parent;
        if (algorithmChoice == 1) {
            parent = bfs(source, destination);
        } else {
            parent = dijkstra(source, destination);
        }

        reconstructAndDisplayRoute(source, destination, parent);
    }

    private void closeStation() {
        String stationName = readStationName("Enter station to close: ");
        if (stationName == null) {
            return;
        }

        int index = getStationIndex(stationName);
        if (index == -1) {
            System.out.println("Station " + stationName.trim() + " not found.");
            return;
        }
        if (!stationAvailable[index]) {
            System.out.println(stations[index] + " is already closed.");
            return;
        }

        stationAvailable[index] = false;
        System.out.println(stations[index] + " closed.");
    }

    private void reopenStation() {
        String stationName = readStationName("Enter station to reopen: ");
        if (stationName == null) {
            return;
        }

        int index = getStationIndex(stationName);
        if (index == -1) {
            System.out.println("Station " + stationName.trim() + " not found.");
            return;
        }
        if (stationAvailable[index]) {
            System.out.println(stations[index] + " is already open.");
            return;
        }

        stationAvailable[index] = true;
        System.out.println(stations[index] + " reopened.");
    }

    private void displayMetroNetwork() {
        System.out.println("\nMetro Network (travel time in minutes)");
        System.out.println("Blue Line: Airport -> Central -> Market -> University");
        System.out.println("Red Line : Market -> Mall -> Stadium");
        System.out.println("Market is the interchange station.");
        System.out.println("\nAdjacency List:");
        for (int i = 0; i < stations.length; i++) {
            System.out.print(stations[i] + " (" +
                (stationAvailable[i] ? "Open" : "Closed") + ") : ");
            for (int j = 0; j < graph[i].size(); j++) {
                Edge edge = graph[i].get(j);
                System.out.print(stations[edge.destination] + " (" +
                    edge.travelTime + " min)");
                if (j < graph[i].size() - 1) {
                    System.out.print(", ");
                }
            }
            System.out.println();
        }
    }

    private void displayClosedStations() {
        System.out.println("\nClosed Stations:");
        boolean found = false;
        for (int i = 0; i < stations.length; i++) {
            if (!stationAvailable[i]) {
                System.out.println("- " + stations[i]);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No stations are currently closed.");
        }
    }

    private String readStationName(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return null;
            }
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Station name cannot be empty. Please try again.");
        }
    }

    private void displayMenu() {
        System.out.println("\n========================================");
        System.out.println("          METRO ROUTE PLANNER");
        System.out.println("========================================");
        System.out.println("1. Plan Route (Fewest Stops - BFS)");
        System.out.println("2. Plan Route (Fastest Route - Dijkstra)");
        System.out.println("3. Close Station");
        System.out.println("4. Reopen Station");
        System.out.println("5. Display Metro Network");
        System.out.println("6. Display Closed Stations");
        System.out.println("7. Exit");
        System.out.println("========================================");
        System.out.print("Enter your choice: ");
    }

    public void run() {
        while (true) {
            displayMenu();

            if (!scanner.hasNextLine()) {
                System.out.println("\nInput ended. Exiting Metro Route Planner.");
                break;
            }

            String input = scanner.nextLine().trim();
            int choice;
            try {
                if (input.isEmpty()) {
                    System.out.println("Please enter a menu choice.");
                    continue;
                }
                choice = Integer.parseInt(input);
            } catch (NumberFormatException exception) {
                System.out.println("Invalid choice. Please enter a number from 1 to 7.");
                continue;
            }

            switch (choice) {
                case 1:
                    planRoute(1);
                    break;
                case 2:
                    planRoute(2);
                    break;
                case 3:
                    closeStation();
                    break;
                case 4:
                    reopenStation();
                    break;
                case 5:
                    displayMetroNetwork();
                    break;
                case 6:
                    displayClosedStations();
                    break;
                case 7:
                    System.out.println("Thank you for using Metro Route Planner. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice. Please enter a number from 1 to 7.");
            }
        }
    }

    public static void main(String[] args) {
        new MetroRoutePlanner().run();
    }
}
