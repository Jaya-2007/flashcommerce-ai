package com.commerce.service;

import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class WarehouseRouterService {

    public record RouteResult(String warehouse, int distanceKm, int deliveryDays) {}

    private record Edge(String to, int weight) {}
    private record Node(String city, int dist) implements Comparable<Node> {
        @Override
        public int compareTo(Node other) {
            return Integer.compare(this.dist, other.dist);
        }
    }

    private final Map<String, List<Edge>> graph = new HashMap<>();
    private final Set<String> warehouses = Set.of("Hyderabad", "Bengaluru", "Mumbai", "Delhi");

    public WarehouseRouterService() {
        addRoute("Hyderabad", "Bengaluru", 570);
        addRoute("Hyderabad", "Mumbai", 710);
        addRoute("Hyderabad", "Chennai", 630);
        addRoute("Bengaluru", "Chennai", 350);
        addRoute("Mumbai", "Delhi", 1400);
        addRoute("Mumbai", "Pune", 150);
        addRoute("Delhi", "Kolkata", 1500);
        addRoute("Hyderabad", "Kolkata", 1490);
    }

    private void addRoute(String u, String v, int km) {
        graph.computeIfAbsent(u, k -> new ArrayList<>()).add(new Edge(v, km));
        graph.computeIfAbsent(v, k -> new ArrayList<>()).add(new Edge(u, km));
    }

    public RouteResult findNearestWarehouse(String destinationCity) {
        String start = graph.keySet().stream()
                .filter(c -> c.equalsIgnoreCase(destinationCity.trim()))
                .findFirst()
                .orElse("Hyderabad"); // Default hub if city isn't in graph

        Map<String, Integer> dist = new HashMap<>();
        for (String city : graph.keySet()) dist.put(city, Integer.MAX_VALUE);
        dist.put(start, 0);

        PriorityQueue<Node> pq = new PriorityQueue<>();
        pq.add(new Node(start, 0));

        while (!pq.isEmpty()) {
            Node curr = pq.poll();
            if (warehouses.contains(curr.city())) {
                int days = curr.dist() == 0 ? 1 : Math.max(1, (int) Math.ceil(curr.dist() / 500.0));
                return new RouteResult(curr.city() + " Fulfillment Center", curr.dist(), days);
            }
            if (curr.dist() > dist.get(curr.city())) continue;

            for (Edge edge : graph.getOrDefault(curr.city(), List.of())) {
                int newDist = curr.dist() + edge.weight();
                if (newDist < dist.get(edge.to())) {
                    dist.put(edge.to(), newDist);
                    pq.add(new Node(edge.to(), newDist));
                }
            }
        }
        return new RouteResult("Hyderabad Fulfillment Center", 0, 2);
    }
}
