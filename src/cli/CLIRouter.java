package cli;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import leaderboard.Leaderboard;
import models.Developer;
import models.Project;
import models.SyncRequest;
import network.DeveloperNetwork;
import project.ProjectEngine;
import registry.DeveloperRegistry;
import search.SearchEngine;
import sync.SyncSystem;

public class CLIRouter {
  private DeveloperRegistry registry;
  private DeveloperNetwork network;
  private ProjectEngine projectEngine;
  private Leaderboard leaderboard;
  private SearchEngine searchEngine;
  private SyncSystem syncSystem;

  private static final int DEPLOY_SCORE = 25;

  public CLIRouter() {
    registry = new DeveloperRegistry();
    network = new DeveloperNetwork(1000);
    projectEngine = new ProjectEngine();
    leaderboard = new Leaderboard();
    searchEngine = new SearchEngine();
    syncSystem = new SyncSystem(network, leaderboard, registry);
  }

  public boolean process(String input) {
    input = input.trim();
    if (input.isEmpty()) return true;

    String[] tokens = tokenize(input);

    if (tokens.length == 0) return true;

    String command = tokens[0].toLowerCase();

    try {
      switch (command) {
        case "register":
          handleRegister(tokens);
          break;

        case "view":
          handleView(tokens);
          break;

        case "search":
          handleSearch(tokens);
          break;

        case "search-logs":
          handleSearchLogs(tokens);
          break;

        case "network":
          handleNetwork(tokens);
          break;

        case "project":
          handleProject(tokens);
          break;

        case "leaderboard":
          handleLeaderboard(tokens);
          break;

        case "sync":
          handleSync(tokens);
          break;

        case "help":
          printHelp();
          break;

        case "exit":
        case "quit":
          System.out.println("\n  Goodbye! Keep shipping. 🚀");
          return false;

        default:
          System.out.println(
              "✘  Unknown command: \"" + command + "\". Type 'help' to see all commands.");
      }
    } catch (NumberFormatException e) {
      System.out.println("✘  Invalid ID format. IDs must be integers.");
    } catch (ArrayIndexOutOfBoundsException e) {
      System.out.println("✘  Missing arguments. Type 'help' for usage.");
    }

    return true;
  }

  private void handleRegister(String[] tokens) {
    if (tokens.length < 3) {
      System.out.println("Usage: register <name> <tech1> [tech2 ...]");
      return;
    }
    String name = tokens[1];
    List<String> techs = Arrays.asList(Arrays.copyOfRange(tokens, 2, tokens.length));
    Developer dev = registry.register(name, techs);

    network.addNode(dev.getId());

    leaderboard.update(dev);
  }

  private void handleView(String[] tokens) {
    if (tokens.length < 2) {
      System.out.println("Usage: view <devId>");
      return;
    }
    int devId = Integer.parseInt(tokens[1]);
    Developer dev = registry.view(devId);
    if (dev != null) {
      printDeveloperProfile(dev);
    }
  }

  private void handleSearch(String[] tokens) {
    if (tokens.length < 2) {
      System.out.println("Usage: search <tech-prefix>");
      return;
    }
    String prefix = tokens[1];
    List<Developer> results = registry.searchByTech(prefix);
    if (results.isEmpty()) {
      System.out.println("  No developers found with tech matching \"" + prefix + "\"");
      return;
    }
    System.out.println("  Search results for prefix \"" + prefix + "\":");
    for (Developer d : results) {
      System.out.println(
          "   → ["
              + d.getId()
              + "] "
              + d.getName()
              + " | Tech: "
              + d.getTechStack()
              + " | Score: "
              + d.getShipScore());
    }
  }

  private void handleSearchLogs(String[] tokens) {
    if (tokens.length < 2) {
      System.out.println("Usage: search-logs \"<phrase>\"");
      return;
    }
    String phrase = tokens[1];
    Map<Integer, List<String>> allLogs = projectEngine.getAllLogs();
    List<String> results = searchEngine.searchLogs(allLogs, phrase);

    if (results.isEmpty()) {
      System.out.println("  No log entries found matching \"" + phrase + "\"");
      return;
    }
    System.out.println("  KMP Search results for \"" + phrase + "\":");
    for (String r : results) {
      System.out.println("   → " + r);
    }
  }

  private void handleNetwork(String[] tokens) {
    if (tokens.length < 2) {
      System.out.println("Usage: network <discover|path|fastest|circle-check> ...");
      return;
    }
    String sub = tokens[1].toLowerCase();

    switch (sub) {
      case "discover":
        {
          int devId = Integer.parseInt(tokens[2]);
          Developer dev = registry.getById(devId);
          if (dev == null) {
            System.out.println("✘  Developer not found.");
            return;
          }

          Map<Integer, List<Integer>> result = network.discover(devId);
          System.out.println("  Network for " + dev.getName() + " [" + devId + "]:");

          List<Integer> firstDegree = result.get(1);
          System.out.println("  1st degree connections (" + firstDegree.size() + "):");
          if (firstDegree.isEmpty()) System.out.println("    (none)");
          for (int id : firstDegree) {
            Developer d = registry.getById(id);
            System.out.println("    → [" + id + "] " + (d != null ? d.getName() : "Unknown"));
          }

          List<Integer> secondDegree = result.get(2);
          System.out.println("  2nd degree connections (" + secondDegree.size() + "):");
          if (secondDegree.isEmpty()) System.out.println("    (none)");
          for (int id : secondDegree) {
            Developer d = registry.getById(id);
            System.out.println("    → [" + id + "] " + (d != null ? d.getName() : "Unknown"));
          }
          break;
        }

      case "path":
        {
          int id1 = Integer.parseInt(tokens[2]);
          int id2 = Integer.parseInt(tokens[3]);
          List<Integer> path = network.findPath(id1, id2);
          if (path == null) {
            System.out.println("  No path found between " + id1 + " and " + id2);
          } else {
            System.out.println("  DFS Path: " + formatPath(path));
          }
          break;
        }

      case "fastest":
        {
          int id1 = Integer.parseInt(tokens[2]);
          int id2 = Integer.parseInt(tokens[3]);
          List<Integer> path = network.dijkstra(id1, id2);
          if (path == null) {
            System.out.println("  No path found between " + id1 + " and " + id2);
          } else {
            System.out.println("  Dijkstra Strongest Path: " + formatPath(path));
          }
          break;
        }

      case "circle-check":
        {
          int id1 = Integer.parseInt(tokens[2]);
          int id2 = Integer.parseInt(tokens[3]);
          boolean same = network.areInSameCircle(id1, id2);
          Developer d1 = registry.getById(id1);
          Developer d2 = registry.getById(id2);
          String n1 = (d1 != null) ? d1.getName() : "ID=" + id1;
          String n2 = (d2 != null) ? d2.getName() : "ID=" + id2;
          if (same) {
            System.out.println(
                "  ✔  " + n1 + " and " + n2 + " are in the SAME collaboration circle.");
          } else {
            System.out.println("  ✘  " + n1 + " and " + n2 + " are NOT in the same circle.");
          }
          break;
        }

      default:
        System.out.println("✘  Unknown network command: " + sub);
    }
  }

  private void handleProject(String[] tokens) {
    if (tokens.length < 2) {
      System.out.println("Usage: project <create|log|timeline|deploy> ...");
      return;
    }
    String sub = tokens[1].toLowerCase();

    switch (sub) {
      case "create":
        {
          int devId = Integer.parseInt(tokens[2]);
          String name = tokens[3];
          List<Integer> deps = new java.util.ArrayList<>();
          for (int i = 4; i < tokens.length; i++) {
            deps.add(Integer.parseInt(tokens[i]));
          }
          projectEngine.createProject(devId, name, deps);
          break;
        }

      case "log":
        {
          if (tokens.length >= 3 && tokens[2].equalsIgnoreCase("undo")) {
            int devId = Integer.parseInt(tokens[3]);
            projectEngine.undoLog(devId);
          } else {
            int projectId = Integer.parseInt(tokens[2]);
            String message = tokens[3];
            projectEngine.postLog(projectId, message);
          }
          break;
        }

      case "timeline":
        {
          int projectId = Integer.parseInt(tokens[2]);
          boolean reverse = tokens.length > 3 && tokens[3].equalsIgnoreCase("--reverse");
          List<String> entries = projectEngine.getTimeline(projectId, reverse);

          Project p = projectEngine.getProject(projectId);
          String pName = (p != null) ? p.getName() : "ID=" + projectId;
          System.out.println(
              "  Timeline for project \""
                  + pName
                  + "\""
                  + (reverse ? " (newest → oldest)" : " (oldest → newest)")
                  + ":");

          if (entries.isEmpty()) {
            System.out.println("  (no log entries yet)");
          } else {
            for (String e : entries) {
              System.out.println("  " + e);
            }
          }
          break;
        }

      case "deploy":
        {
          int projectId = Integer.parseInt(tokens[2]);
          boolean success = projectEngine.deployProject(projectId);
          if (success) {
            Project p = projectEngine.getProject(projectId);
            if (p != null) {
              Developer dev = registry.getById(p.getOwnerId());
              if (dev != null) {
                dev.addShipScore(DEPLOY_SCORE);
                leaderboard.update(dev);
                System.out.println(
                    "  +"
                        + DEPLOY_SCORE
                        + " Ship Score → "
                        + dev.getName()
                        + " [Total: "
                        + dev.getShipScore()
                        + "]");
              }
            }
          }
          break;
        }

      default:
        System.out.println("✘  Unknown project command: " + sub);
    }
  }

  private void handleLeaderboard(String[] tokens) {
    if (tokens.length < 2) {
      System.out.println("Usage: leaderboard <top <n>|full>");
      return;
    }
    String sub = tokens[1].toLowerCase();

    if (sub.equals("top")) {
      int n = Integer.parseInt(tokens[2]);
      List<Developer> top = leaderboard.getTopN(n);
      System.out.println("  ─── Top " + n + " Developers ───────────────");
      printRanking(top);
    } else if (sub.equals("full")) {
      List<Developer> all = leaderboard.getFullRanking();
      System.out.println("  ─── Full Leaderboard ──────────────────");
      printRanking(all);
    } else {
      System.out.println("✘  Unknown leaderboard command: " + sub);
    }
  }

  private void handleSync(String[] tokens) {
    if (tokens.length < 2) {
      System.out.println("Usage: sync <send|inbox|accept|reject> ...");
      return;
    }
    String sub = tokens[1].toLowerCase();

    switch (sub) {
      case "send":
        {
          int fromId = Integer.parseInt(tokens[2]);
          int toId = Integer.parseInt(tokens[3]);
          String goal = tokens[4];
          syncSystem.sendRequest(fromId, toId, goal);
          break;
        }

      case "inbox":
        {
          int devId = Integer.parseInt(tokens[2]);
          Developer dev = registry.getById(devId);
          String name = (dev != null) ? dev.getName() : "ID=" + devId;
          List<SyncRequest> inbox = syncSystem.viewInbox(devId);
          System.out.println("  ─── Inbox for " + name + " ───────────────");
          if (inbox.isEmpty()) {
            System.out.println("  (empty inbox)");
          } else {
            for (SyncRequest req : inbox) {
              Developer sender = registry.getById(req.getFromId());
              String senderName = (sender != null) ? sender.getName() : "ID=" + req.getFromId();
              String vipTag = req.getSenderShipScore() >= 50 ? " [★ VIP]" : "";
              System.out.println(
                  "  [Req #"
                      + req.getId()
                      + "]"
                      + vipTag
                      + " From: "
                      + senderName
                      + " | Score: "
                      + req.getSenderShipScore()
                      + " | Goal: \""
                      + req.getGoal()
                      + "\"");
            }
          }
          break;
        }

      case "accept":
        {
          int requestId = Integer.parseInt(tokens[2]);
          syncSystem.acceptRequest(requestId);
          break;
        }

      case "reject":
        {
          int requestId = Integer.parseInt(tokens[2]);
          syncSystem.rejectRequest(requestId);
          break;
        }

      default:
        System.out.println("✘  Unknown sync command: " + sub);
    }
  }

  private String[] tokenize(String input) {
    List<String> tokens = new java.util.ArrayList<>();
    boolean inQuotes = false;
    StringBuilder current = new StringBuilder();

    for (int i = 0; i < input.length(); i++) {
      char c = input.charAt(i);
      if (c == '"') {
        inQuotes = !inQuotes;
      } else if (c == ' ' && !inQuotes) {
        if (current.length() > 0) {
          tokens.add(current.toString());
          current = new StringBuilder();
        }
      } else {
        current.append(c);
      }
    }
    if (current.length() > 0) tokens.add(current.toString());
    return tokens.toArray(new String[0]);
  }

  private String formatPath(List<Integer> path) {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < path.size(); i++) {
      int id = path.get(i);
      Developer dev = registry.getById(id);
      String name = (dev != null) ? dev.getName() : "ID=" + id;
      sb.append("[").append(id).append("] ").append(name);
      if (i < path.size() - 1) sb.append(" → ");
    }
    return sb.toString();
  }

  private void printDeveloperProfile(Developer dev) {
    System.out.println("  ┌─────────────────────────────────────┐");
    System.out.println("  │  Developer Profile                   │");
    System.out.println("  ├─────────────────────────────────────┤");
    System.out.println("  │  ID         : " + dev.getId());
    System.out.println("  │  Name       : " + dev.getName());
    System.out.println("  │  Tech Stack : " + dev.getTechStack());
    System.out.println("  │  Ship Score : " + dev.getShipScore());
    System.out.println("  └─────────────────────────────────────┘");
  }

  private void printRanking(List<Developer> list) {
    if (list.isEmpty()) {
      System.out.println("  (no developers registered)");
      return;
    }
    int rank = 1;
    for (Developer dev : list) {
      System.out.println(
          "  #"
              + rank
              + "  ["
              + dev.getId()
              + "] "
              + dev.getName()
              + " | Score: "
              + dev.getShipScore()
              + " | Tech: "
              + dev.getTechStack());
      rank++;
    }
  }

  private void printHelp() {
    System.out.println();
    System.out.println("  ╔══════════════════════════════════════════════════════════╗");
    System.out.println("  ║               DevSync CLI — Command Reference            ║");
    System.out.println("  ╠══════════════════════════════════════════════════════════╣");
    System.out.println("  ║  REGISTRY                                                ║");
    System.out.println("  ║   register <name> <tech1> [tech2 ...]                   ║");
    System.out.println("  ║   view <devId>                                           ║");
    System.out.println("  ║   search <tech-prefix>                                   ║");
    System.out.println("  ║   search-logs \"<phrase>\"                                 ║");
    System.out.println("  ╠══════════════════════════════════════════════════════════╣");
    System.out.println("  ║  NETWORK                                                 ║");
    System.out.println("  ║   network discover <devId>                               ║");
    System.out.println("  ║   network path <id1> <id2>                               ║");
    System.out.println("  ║   network fastest <id1> <id2>                            ║");
    System.out.println("  ║   network circle-check <id1> <id2>                       ║");
    System.out.println("  ╠══════════════════════════════════════════════════════════╣");
    System.out.println("  ║  PROJECT                                                 ║");
    System.out.println("  ║   project create <devId> <name> [dep1 dep2 ...]          ║");
    System.out.println("  ║   project log <projectId> \"<message>\"                    ║");
    System.out.println("  ║   project log undo <devId>                               ║");
    System.out.println("  ║   project timeline <projectId>                           ║");
    System.out.println("  ║   project timeline <projectId> --reverse                 ║");
    System.out.println("  ║   project deploy <projectId>                             ║");
    System.out.println("  ╠══════════════════════════════════════════════════════════╣");
    System.out.println("  ║  LEADERBOARD                                             ║");
    System.out.println("  ║   leaderboard top <n>                                    ║");
    System.out.println("  ║   leaderboard full                                       ║");
    System.out.println("  ╠══════════════════════════════════════════════════════════╣");
    System.out.println("  ║  SYNC                                                    ║");
    System.out.println("  ║   sync send <fromId> <toId> \"<goal>\"                     ║");
    System.out.println("  ║   sync inbox <devId>                                     ║");
    System.out.println("  ║   sync accept <requestId>                                ║");
    System.out.println("  ║   sync reject <requestId>                                ║");
    System.out.println("  ╠══════════════════════════════════════════════════════════╣");
    System.out.println("  ║   help | exit                                            ║");
    System.out.println("  ╚══════════════════════════════════════════════════════════╝");
    System.out.println();
  }
}
