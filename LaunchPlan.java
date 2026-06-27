import java.util.*;

public class LaunchPlan {

    String name;
    List<Operation> ops;

    public LaunchPlan(String n, List<Operation> o) {
        name = n;
        ops = o;
    }

    // compute earliest start time for each operation using topological sort
    public int[] earliest() {
        // operation codes are not necessarily consecutive, find the max to size arrays
        int maxCode = 0;
        for (Operation op : ops) {
            if (op.code > maxCode) maxCode = op.code;
        }

        int[] earliestStart = new int[maxCode + 1];
        int[] inDegree      = new int[maxCode + 1];

        // adjacency list: prereq -> list of operations that depend on it
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i <= maxCode; i++) adj.add(new ArrayList<>());

        for (Operation op : ops) {
            for (int prereq : op.prereq) {
                adj.get(prereq).add(op.code);
                inDegree[op.code]++;
            }
        }

        // seed the queue with operations that have no prerequisites
        Queue<Integer> queue = new LinkedList<>();
        for (Operation op : ops) {
            if (inDegree[op.code] == 0) {
                queue.add(op.code);
                earliestStart[op.code] = 0;
            }
        }

        // quick lookup by code so we don't iterate ops list every time
        Map<Integer, Operation> opMap = new HashMap<>();
        for (Operation op : ops) opMap.put(op.code, op);

        while (!queue.isEmpty()) {
            int u     = queue.poll();
            int uEnd  = earliestStart[u] + opMap.get(u).time;

            for (int v : adj.get(u)) {
                earliestStart[v] = Math.max(earliestStart[v], uEnd);
                if (--inDegree[v] == 0) queue.add(v);
            }
        }

        return earliestStart;
    }

    // total launch-readiness time = latest finish across all operations
    public int total(int[] schedule) {
        int maxFinish = 0;
        for (Operation op : ops) {
            int finish = schedule[op.code] + op.time;
            if (finish > maxFinish) maxFinish = finish;
        }
        return maxFinish;
    }

    // prints a separator line of dashes
    public static void printLine(int n) {
        for (int i = 0; i < n; i++) System.out.print("-");
        System.out.println();
    }

    // print timeline table for this plan
    public void print() {

        int[] schedule = earliest();

        int width = 65;

        printLine(width);
        System.out.println("Launch Plan: " + name);
        printLine(width);

        // column headers
        System.out.printf("%-8s%-35s%-8s%-8s\n", "Code", "Operation", "Begin", "Finish");

        printLine(width);

        for (Operation op : ops) {
            int begin  = schedule[op.code];
            int finish = begin + op.time;
            System.out.printf("%-8d%-35s%-8d%-8d\n", op.code, op.label, begin, finish);
        }

        printLine(width);
        System.out.printf("Launch-ready in %d hour(s).\n", total(schedule));

        printLine(width);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LaunchPlan)) return false;

        LaunchPlan other = (LaunchPlan) o;

        return name.equals(other.name) && ops.equals(other.ops);
    }
}