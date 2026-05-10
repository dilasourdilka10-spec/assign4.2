import java.util.*;
public class Main {
    public static void main(String[] args) {
        System.out.println("Cheapest flight");
        int[][] flights = {{0, 1, 100}, {1, 2, 100}, {0, 2, 500}};
        System.out.println("Output" + cheapestPrice(3, flights, 0, 2, 1));
        System.out.println();
        System.out.println("Delay Time");
        int[][] times = {{2, 1, 1}, {2, 3, 1}, {3, 4, 1}};
        System.out.println("Output: " + delayTime(times, 4, 2));
        System.out.println();
        System.out.println("Reconstruct route");
        List<List<String>> tickets = new ArrayList<>();
        tickets.add(Arrays.asList("MUC", "LHR"));
        tickets.add(Arrays.asList("JFK", "MUC"));
        tickets.add(Arrays.asList("SFO", "SJC"));
        tickets.add(Arrays.asList("LHR", "SFO"));
        System.out.println("Output: " + findRoute(tickets));
    }

    public static int cheapestPrice(int n, int[][] flights, int src, int dst, int k) {
        Map<Integer, List<int[]>> adj = new HashMap<>();
        for (int[] f : flights) {
            adj.computeIfAbsent(f[0], x -> new ArrayList<>()).add(new int[]{f[1], f[2]});
        }
        int[] prices = new int[n];
        Arrays.fill(prices, Integer.MAX_VALUE);
        prices[src] = 0;
        Queue<int[]> q = new LinkedList<>();
        q.offer(new int[]{src, 0});
        int stops = 0;
        while (!q.isEmpty() && stops <= k) {
            int size = q.size();
            for (int i = 0; i < size; i++) {
                int[] curr = q.poll();
                int u = curr[0];
                int price = curr[1];
                if (!adj.containsKey(u)) continue;
                for (int[] next : adj.get(u)) {
                    if (price + next[1] < prices[next[0]]) {
                        prices[next[0]] = price + next[1];
                        q.offer(new int[]{next[0], prices[next[0]]});
                    }
                }
            }
            stops++;
        }
        return prices[dst] == Integer.MAX_VALUE ? -1 : prices[dst];
    }

    public static int delayTime(int[][] times, int n, int k) {
        Map<Integer, List<int[]>> adj = new HashMap<>();
        for (int[] t : times) {
            adj.computeIfAbsent(t[0], x -> new ArrayList<>()).add(new int[]{t[1], t[2]});
        }
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        pq.offer(new int[]{0, k});
        Map<Integer, Integer> dist = new HashMap<>();
        while (!pq.isEmpty()) {
            int[] curr = pq.poll();
            int d = curr[0];
            int u = curr[1];
            if (dist.containsKey(u)) continue;
            dist.put(u, d);
            if (adj.containsKey(u)) {
                for (int[] next : adj.get(u)) {
                    if (!dist.containsKey(next[0])) {
                        pq.offer(new int[]{d + next[1], next[0]});
                    }
                }
            }
        }
        return dist.size() == n ? Collections.max(dist.values()) : -1;
    }

    private static Map<String, PriorityQueue<String>> targets = new HashMap<>();
    private static List<String> route = new LinkedList<>();

    public static List<String> findRoute(List<List<String>> tickets) {
        targets.clear();
        route.clear();
        for (List<String> ticket : tickets) {
            targets.computeIfAbsent(ticket.get(0), k -> new PriorityQueue<>()).add(ticket.get(1));
        }
        visit("JFK");
        return route;
    }
    private static void visit(String airport) {
        while (targets.containsKey(airport) && !targets.get(airport).isEmpty()) {
            visit(targets.get(airport).poll());
        }
        route.add(0, airport);
    }
}