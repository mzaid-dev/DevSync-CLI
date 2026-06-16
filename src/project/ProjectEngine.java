package project;

import java.util.*;

public class ProjectEngine {
  private HashMap<Integer, models.Project> projectMap;

  private HashMap<Integer, ProjectLog> logMap;

  private HashMap<Integer, Stack<LogUndoEntry>> undoStacks;

  public ProjectEngine() {
    projectMap = new HashMap<>();
    logMap = new HashMap<>();
    undoStacks = new HashMap<>();
  }

  public models.Project createProject(int devId, String name, List<Integer> depIds) {
    for (int depId : depIds) {
      if (!projectMap.containsKey(depId)) {
        System.out.println("✘  Dependency project ID=" + depId + " does not exist.");
        return null;
      }
    }

    models.Project project = new models.Project(devId, name, depIds);

    projectMap.put(project.getId(), project);
    if (hasCycleDFS(project.getId(), new HashSet<>(), new HashSet<>())) {
      projectMap.remove(project.getId());
      System.out.println("✘  Circular dependency detected! Project not created.");
      return null;
    }

    logMap.put(project.getId(), new ProjectLog());
    undoStacks.putIfAbsent(devId, new Stack<>());

    System.out.println("✔  Project created: \"" + name + "\" [ID=" + project.getId() + "]");
    return project;
  }

  public void postLog(int projectId, String message) {
    models.Project project = projectMap.get(projectId);
    if (project == null) {
      System.out.println("✘  Project ID=" + projectId + " not found.");
      return;
    }

    ProjectLog log = logMap.get(projectId);
    LogNode newNode = log.addEntry(message);

    int devId = project.getOwnerId();
    undoStacks.putIfAbsent(devId, new Stack<>());
    undoStacks.get(devId).push(new LogUndoEntry(projectId, newNode));

    System.out.println("✔  Log posted to project [" + projectId + "]: \"" + message + "\"");
  }

  public void undoLog(int devId) {
    Stack<LogUndoEntry> stack = undoStacks.get(devId);
    if (stack == null || stack.isEmpty()) {
      System.out.println("✘  No log entries to undo for developer ID=" + devId);
      return;
    }

    LogUndoEntry entry = stack.pop();
    ProjectLog log = logMap.get(entry.projectId);
    log.removeNode(entry.node);

    System.out.println("✔  Undo successful — removed log from project [" + entry.projectId + "]");
  }

  public List<String> getTimeline(int projectId, boolean reverse) {
    ProjectLog log = logMap.get(projectId);
    if (log == null) {
      System.out.println("✘  Project ID=" + projectId + " not found.");
      return new ArrayList<>();
    }
    if (reverse) {
      return log.getEntriesReverse();
    } else {
      return log.getEntries();
    }
  }

  public boolean deployProject(int projectId) {
    models.Project project = projectMap.get(projectId);
    if (project == null) {
      System.out.println("✘  Project ID=" + projectId + " not found.");
      return false;
    }
    if (project.isDeployed()) {
      System.out.println("✘  Project \"" + project.getName() + "\" is already deployed.");
      return false;
    }

    List<Integer> topoOrder = topologicalSort(projectId);
    if (topoOrder == null) {
      System.out.println("✘  Circular dependency detected in project graph.");
      return false;
    }

    for (int depId : topoOrder) {
      if (depId == projectId) continue;
      models.Project dep = projectMap.get(depId);
      if (dep != null && !dep.isDeployed()) {
        System.out.println(
            "✘  BLOCKED — Dependency \""
                + dep.getName()
                + "\" [ID="
                + depId
                + "] must be deployed first.");
        return false;
      }
    }

    project.setDeployed(true);
    System.out.println(
        "✔  Project \"" + project.getName() + "\" [ID=" + projectId + "] deployed successfully!");
    return true;
  }

  private List<Integer> topologicalSort(int targetId) {
    Set<Integer> reachable = new HashSet<>();
    collectReachable(targetId, reachable);

    Map<Integer, Integer> inDegree = new HashMap<>();
    Map<Integer, List<Integer>> adj = new HashMap<>();

    for (int id : reachable) {
      inDegree.put(id, 0);
      adj.put(id, new ArrayList<>());
    }

    for (int id : reachable) {
      models.Project p = projectMap.get(id);
      for (int depId : p.getDependencyIds()) {
        if (reachable.contains(depId)) {
          adj.get(depId).add(id);
          inDegree.put(id, inDegree.get(id) + 1);
        }
      }
    }

    Queue<Integer> queue = new LinkedList<>();
    for (int id : reachable) {
      if (inDegree.get(id) == 0) queue.add(id);
    }

    List<Integer> order = new ArrayList<>();
    while (!queue.isEmpty()) {
      int current = queue.poll();
      order.add(current);
      for (int neighbor : adj.get(current)) {
        inDegree.put(neighbor, inDegree.get(neighbor) - 1);
        if (inDegree.get(neighbor) == 0) {
          queue.add(neighbor);
        }
      }
    }

    if (order.size() != reachable.size()) return null;
    return order;
  }

  private void collectReachable(int id, Set<Integer> visited) {
    if (visited.contains(id)) return;
    visited.add(id);
    models.Project p = projectMap.get(id);
    if (p == null) return;
    for (int depId : p.getDependencyIds()) {
      collectReachable(depId, visited);
    }
  }

  private boolean hasCycleDFS(int id, Set<Integer> visited, Set<Integer> recursionStack) {
    visited.add(id);
    recursionStack.add(id);

    models.Project p = projectMap.get(id);
    if (p != null) {
      for (int depId : p.getDependencyIds()) {
        if (!visited.contains(depId)) {
          if (hasCycleDFS(depId, visited, recursionStack)) return true;
        } else if (recursionStack.contains(depId)) {
          return true;
        }
      }
    }

    recursionStack.remove(id);
    return false;
  }

  public Map<Integer, List<String>> getAllLogs() {
    Map<Integer, List<String>> allLogs = new HashMap<>();
    for (Map.Entry<Integer, ProjectLog> entry : logMap.entrySet()) {
      allLogs.put(entry.getKey(), entry.getValue().getEntries());
    }
    return allLogs;
  }

  public models.Project getProject(int id) {
    return projectMap.get(id);
  }

  private static class LogUndoEntry {
    int projectId;
    LogNode node;

    LogUndoEntry(int projectId, LogNode node) {
      this.projectId = projectId;
      this.node = node;
    }
  }
}
