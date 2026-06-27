import java.util.*;

public class SpaceportTransitPlanner {

    Map<String, Double>  dist      = new HashMap<>(); // best known time to reach each station
    Map<String, Station> prev      = new HashMap<>(); // where we came from on the best path
    Map<String, Boolean> byShuttle = new HashMap<>(); // true if the arrival edge was a shuttle

    // straight-line distance in metres between two stations
    double distMetres(Station a, Station b) {
        double dx = a.p.x - b.p.x;
        double dy = a.p.y - b.p.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    // Dijkstra over a mixed graph: all-pairs walking + directed shuttle edges
    public List<RouteInstruction> solve(SpaceportTransitNetwork net) {
        // 1. Collect all nodes
        List<Station> nodes = new ArrayList<>();
        nodes.add(net.start);
        for (ShuttleCorridor c : net.corridors)
            nodes.addAll(c.stations);
        nodes.add(net.end);

        // start = index 0, end = last element
        for (Station s : nodes) dist.put(s.name, Double.MAX_VALUE);
        dist.put(net.start.name, 0.0);

        // priority queue entries: [cost, node index]
        PriorityQueue<double[]> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a[0]));

        Map<String, Station> nameToStation = new HashMap<>();
        for (Station s : nodes) nameToStation.put(s.name, s);

        pq.offer(new double[]{0.0, System.identityHashCode(net.start)});
        Map<Integer, Station> hashToStation = new HashMap<>();
        for (Station s : nodes) hashToStation.put(System.identityHashCode(s), s);

        // reset everything cleanly before the real Dijkstra 
        dist.clear(); prev.clear(); byShuttle.clear();
        for (Station s : nodes) dist.put(s.name, Double.MAX_VALUE);
        dist.put(net.start.name, 0.0);

        // PQ entries: [cost, nodeIndex]
        int n = nodes.size();
        int[] indexByName = new int[n];
        for (int i = 0; i < n; i++) nameToStation.put(nodes.get(i).name, nodes.get(i));

        PriorityQueue<double[]> queue = new PriorityQueue<>(Comparator.comparingDouble(a -> a[0]));
        queue.offer(new double[]{0.0, 0}); // index 0 = start

        // Build shuttle edge set for O(1) lookup: "from:to" -> true
        Set<String> shuttleEdges = new HashSet<>();
        for (ShuttleCorridor c : net.corridors) {
            for (int i = 0; i < c.stations.size() - 1; i++) {
                shuttleEdges.add(c.stations.get(i).name + "|" + c.stations.get(i + 1).name);
            }
        }

        Set<String> visited = new HashSet<>();

        while (!queue.isEmpty()) {
            double[] entry = queue.poll();
            double   curCost  = entry[0];
            int      curIdx   = (int) entry[1];
            Station  cur      = nodes.get(curIdx);

            if (visited.contains(cur.name)) continue;
            visited.add(cur.name);

            // Relax all edges from cur
            for (int j = 0; j < n; j++) {
                if (j == curIdx) continue;
                Station nb = nodes.get(j);

                // walking is always an option between any two points
                double walkTime = distMetres(cur, nb) / net.walkSpeed;
                relax(cur, nb, curCost, walkTime, false, queue, j);

                // shuttle is faster but only allowed on defined corridor segments
                if (shuttleEdges.contains(cur.name + "|" + nb.name)) {
                    double shuttleTime = distMetres(cur, nb) / net.shuttleSpeed;
                    relax(cur, nb, curCost, shuttleTime, true, queue, j);
                }
            }
        }

        // trace back from destination to source using prev map
        List<Station> path = new ArrayList<>();
        Station cur = net.end;
        while (cur != null) {
            path.add(cur);
            cur = prev.get(cur.name);
        }
        Collections.reverse(path);

        // build the step-by-step instruction list
        List<RouteInstruction> instructions = new ArrayList<>();
        for (int i = 0; i < path.size() - 1; i++) {
            Station from = path.get(i);
            Station to   = path.get(i + 1);
            boolean shuttle = byShuttle.getOrDefault(to.name, false);
            double  d    = distMetres(from, to);
            double  speed = shuttle ? net.shuttleSpeed : net.walkSpeed;
            double  time  = d / speed;
            instructions.add(new RouteInstruction(from.name, to.name, time, shuttle));
        }

        return instructions;
    }

    // update best known cost to nb if going through cur is shorter
    private void relax(Station cur, Station nb, double curCost, double edgeCost,
                       boolean shuttle,
                       PriorityQueue<double[]> queue, int nbIdx) {
        double newCost = curCost + edgeCost;
        if (newCost < dist.get(nb.name)) {
            dist.put(nb.name, newCost);
            prev.put(nb.name, cur);
            byShuttle.put(nb.name, shuttle);
            queue.offer(new double[]{newCost, nbIdx});
        }
    }


    // print the route; total time is rounded, individual steps keep 2 decimal places
    public void print(List<RouteInstruction> route) {
        double total = 0;
        for (RouteInstruction r : route) total += r.t;
        long rounded = Math.round(total);

        System.out.printf("Fastest route takes %d minute(s).%n", rounded);
        System.out.println("Route Instructions");
        System.out.println("------------------");

        int step = 1;
        for (RouteInstruction r : route) {
            if (r.shuttle) {
                System.out.printf("%d. Take the shuttle from \"%s\" to \"%s\" for %.2f minutes.%n",
                        step++, r.a, r.b, r.t);
            } else {
                System.out.printf("%d. Walk from \"%s\" to \"%s\" for %.2f minutes.%n",
                        step++, r.a, r.b, r.t);
            }
        }
    }
}