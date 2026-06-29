import java.util.Scanner;

public class MinCostMaxFlow {

    static final int MAX_NODES = 100;
    static final int INF = 1000000;

    static class Edge {
        int u, v;
        int capacity;
        int flow;
        double cost;
    }

    static boolean bellmanFord(int source, int sink, int n, Edge[] edges, int edgeCount,
                                int[] parent, double[] dist) {
        for (int i = 0; i < n; i++) {
            dist[i] = INF;
        }
        dist[source] = 0;

        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < edgeCount; j++) {
                Edge e = edges[j];
                if (e.flow < e.capacity && dist[e.u] + e.cost < dist[e.v]) {
                    dist[e.v] = dist[e.u] + e.cost;
                    parent[e.v] = j;
                }
            }
        }
        return dist[sink] != INF;
    }

    static double minCostMaxFlow(int source, int sink, int n, Edge[] edges, int edgeCount, int[] totalFlowOut) {
        double totalCost = 0.0;
        int totalFlow = 0;

        int[] parent = new int[MAX_NODES];
        double[] dist = new double[MAX_NODES];

        while (bellmanFord(source, sink, n, edges, edgeCount, parent, dist)) {
            int flow = INF;
            for (int v = sink; v != source; v = edges[parent[v]].u) {
                flow = Math.min(flow, edges[parent[v]].capacity - edges[parent[v]].flow);
            }
            for (int v = sink; v != source; v = edges[parent[v]].u) {
                edges[parent[v]].flow += flow;
            }
            totalCost += flow * dist[sink];
            totalFlow += flow;
        }

        totalFlowOut[0] = totalFlow;
        return totalCost;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n, source, sink;

        System.out.print("Enter the number of edges: ");
        n = scanner.nextInt();

        Edge[] edges = new Edge[MAX_NODES];

        System.out.println("Enter the edges (u, v, capacity, cost) one by one:");
        System.out.println("(Note: u and v are the start and end vertices of a directed edge.)");

        for (int i = 0; i < n; i++) {
            edges[i] = new Edge();
            System.out.println("Edge " + (i + 1) + ": ");
            System.out.print("enter the u:");
            edges[i].u = scanner.nextInt();
            System.out.print("enter the v:");
            edges[i].v = scanner.nextInt();
            System.out.print("enter the capacity:");
            edges[i].capacity = scanner.nextInt();
            System.out.print("enter the cost:");
            edges[i].cost = scanner.nextDouble();
            edges[i].flow = 0;
        }

        System.out.print("Enter the source and sink nodes (0 to " + (MAX_NODES - 1) + "): ");
        source = scanner.nextInt();
        sink = scanner.nextInt();

        if (source < 0 || source >= MAX_NODES || sink < 0 || sink >= MAX_NODES) {
            System.out.println("Error: Source and sink must be between 0 and " + (MAX_NODES - 1) + ".");
            scanner.close();
            return;
        }

        int[] totalFlowOut = new int[1];
        double minCost = minCostMaxFlow(source, sink, MAX_NODES, edges, n, totalFlowOut);
        int maxFlow = totalFlowOut[0];

        System.out.println("The minimum cost of the maximum flow is: " + minCost);
        System.out.println("The maximum flow is: " + maxFlow);

        scanner.close();
    }
}
