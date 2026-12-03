import java.util.*;

class Solution {
    public int[] sortItems(int n, int m, int[] group, List<List<Integer>> beforeItems) {
        int nextGroupId = m;
        for (int i = 0; i < n; i++) {
            if (group[i] == -1) {
                group[i] = nextGroupId++;
            }
        }

        int totalGroups = nextGroupId;
        List<List<Integer>> itemGraph = new ArrayList<>(n);
        int[] itemInDegree = new int[n];
        for (int i = 0; i < n; i++) {
            itemGraph.add(new ArrayList<>());
        }

        List<Set<Integer>> groupGraph = new ArrayList<>(totalGroups);
        int[] groupInDegree = new int[totalGroups];
        for (int g = 0; g < totalGroups; g++) {
            groupGraph.add(new HashSet<>());
        }

        List<List<Integer>> groupMembers = new ArrayList<>(totalGroups);
        for (int g = 0; g < totalGroups; g++) {
            groupMembers.add(new ArrayList<>());
        }
        for (int i = 0; i < n; i++) {
            groupMembers.get(group[i]).add(i);
        }

        for (int v = 0; v < n; v++) {
            int gv = group[v];
            for (int u : beforeItems.get(v)) {
                int gu = group[u];
                if (gu == gv) {
                    // Dependency within the same group
                    itemGraph.get(u).add(v);
                    itemInDegree[v]++;
                } else {
                    // Dependency across different groups
                    if (groupGraph.get(gu).add(gv)) {
                        groupInDegree[gv]++;
                    }
                }
            }
        }

        // 1. Sort items within each group (using only intra-group dependencies)
        List<List<Integer>> sortedInGroup = new ArrayList<>(totalGroups);
        for (int g = 0; g < totalGroups; g++) {
            List<Integer> members = groupMembers.get(g);
            if (members.isEmpty()) {
                sortedInGroup.add(Collections.emptyList());
                continue;
            }
            List<Integer> ordered = topoSortSubset(members, itemGraph, itemInDegree);
            if (ordered.size() != members.size()) {
                return new int[0];
            }
            sortedInGroup.add(ordered);
        }

        // 2. Sort groups topologically
        Queue<Integer> groupQueue = new ArrayDeque<>();
        for (int g = 0; g < totalGroups; g++) {
            if (groupInDegree[g] == 0) {
                groupQueue.offer(g);
            }
        }

        List<Integer> groupOrder = new ArrayList<>(totalGroups);
        while (!groupQueue.isEmpty()) {
            int g = groupQueue.poll();
            groupOrder.add(g);
            for (int nextG : groupGraph.get(g)) {
                if (--groupInDegree[nextG] == 0) {
                    groupQueue.offer(nextG);
                }
            }
        }

        if (groupOrder.size() != totalGroups) {
            return new int[0];
        }

        // 3. Build final output
        int[] result = new int[n];
        int idx = 0;
        for (int g : groupOrder) {
            for (int item : sortedInGroup.get(g)) {
                result[idx++] = item;
            }
        }
        return result;
    }

    private List<Integer> topoSortSubset(
            List<Integer> nodes,
            List<List<Integer>> graph,
            int[] inDegree
    ) {
        Set<Integer> allowed = new HashSet<>(nodes);
        Queue<Integer> queue = new ArrayDeque<>();
        for (int node : nodes) {
            if (inDegree[node] == 0) {
                queue.offer(node);
            }
        }

        List<Integer> order = new ArrayList<>(nodes.size());
        while (!queue.isEmpty()) {
            int curr = queue.poll();
            order.add(curr);
            for (int next : graph.get(curr)) {
                if (allowed.contains(next) && --inDegree[next] == 0) {
                    queue.offer(next);
                }
            }
        }
        return order;
    }
}