package network;

import java.util.*;

public class DeveloperNetwork {
  private HashMap<Integer, List<Edge>> adjacencyList;

  private UnionFind unionFind;

  public DeveloperNetwork(int maxDevelopers) {
    adjacencyList = new HashMap<>();
    unionFind = new UnionFind(maxDevelopers + 1);
  }

  private static class Edge {
    int to;
    double weight;

    Edge(int to, double weight) {
      this.to = to;
      this.weight = weight;
    }
  }

  public void addNode(int devId) {
    adjacencyList.putIfAbsent(devId, new ArrayList<>());
  }

  public void addEdge(int devId1, int devId2, int combinedShipScore) {
    double weight = 1.0 / (combinedShipScore + 1);

    adjacencyList.putIfAbsent(devId1, new ArrayList<>());
    adjacencyList.putIfAbsent(devId2, new ArrayList<>());

    adjacencyList.get(devId1).add(new Edge(devId2, weight));
    adjacencyList.get(devId2).add(new Edge(devId1, weight));

    unionFind.union(devId1, devId2);
  }

  public Map<Integer, List<Integer>> discover(int startId) {
    Map<Integer, List<Integer>> result = new LinkedHashMap<>();
    result.put(1, new ArrayList<>());
    result.put(2, new ArrayList<>());

    if (!adjacencyList.containsKey(startId)) return result;

    Map<Integer, Integer> visited = new HashMap<>();
    Queue<Integer> queue = new LinkedList<>();

    visited.put(startId, 0);
    queue.add(startId);

    while (!queue.isEmpty()) {
      int current = queue.poll();
      int currentLevel = visited.get(current);

      if (currentLevel >= 2) continue;

      List<Edge> neighbors = adjacencyList.getOrDefault(current, new ArrayList<>());
      for (Edge edge : neighbors) {
        if (!visited.containsKey(edge.to)) {
          int nextLevel = currentLevel + 1;
          visited.put(edge.to, nextLevel);
          queue.add(edge.to);
          result.get(nextLevel).add(edge.to);
        }
      }
    }

    return result;
  }

  public List<Integer> findPath(int startId, int targetId) {
    List<Integer> path = new ArrayList<>();
    Set<Integer> visited = new HashSet<>();
    boolean found = dfsHelper(startId, targetId, visited, path);
    if (found) return path;
    return null;
  }

  private boolean dfsHelper(int current, int target, Set<Integer> visited, List<Integer> path) {
    visited.add(current);
    path.add(current);

    if (current == target) return true;

    List<Edge> neighbors = adjacencyList.getOrDefault(current, new ArrayList<>());
    for (Edge edge : neighbors) {
      if (!visited.contains(edge.to)) {
        if (dfsHelper(edge.to, target, visited, path)) {
          return true;
        }
      }
    }

    path.remove(path.size() - 1);
    return false;
  }

  public List<Integer> dijkstra(int startId, int targetId) {
    Map<Integer, Double> dist = new HashMap<>();
    Map<Integer, Integer> prev = new HashMap<>();

    PriorityQueue<int[]> minHeap = new PriorityQueue<>(Comparator.comparingDouble(a -> a[1]));

    for (int id : adjacencyList.keySet()) {
      dist.put(id, Double.MAX_VALUE);
    }
    dist.put(startId, 0.0);
    minHeap.offer(new int[] {startId, 0});

    while (!minHeap.isEmpty()) {
      int[] current = minHeap.poll();
      int currentId = current[0];
      double currentDist = current[1];

      if (currentDist > dist.getOrDefault(currentId, Double.MAX_VALUE)) continue;

      List<Edge> neighbors = adjacencyList.getOrDefault(currentId, new ArrayList<>());
      for (Edge edge : neighbors) {
        double newDist = dist.get(currentId) + edge.weight;
        if (newDist < dist.getOrDefault(edge.to, Double.MAX_VALUE)) {
          dist.put(edge.to, newDist);
          prev.put(edge.to, currentId);
          minHeap.offer(new int[] {edge.to, (int) (newDist * 10000)});
        }
      }
    }

    if (!dist.containsKey(targetId) || dist.get(targetId) == Double.MAX_VALUE) {
      return null;
    }

    List<Integer> path = new ArrayList<>();
    Integer step = targetId;
    while (step != null) {
      path.add(0, step);
      step = prev.get(step);
    }
    return path;
  }

  public boolean areInSameCircle(int id1, int id2) {
    return unionFind.find(id1) == unionFind.find(id2);
  }

  public boolean alreadyConnected(int id1, int id2) {
    List<Edge> edges = adjacencyList.getOrDefault(id1, new ArrayList<>());
    for (Edge e : edges) {
      if (e.to == id2) return true;
    }
    return false;
  }
}
