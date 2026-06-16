package sync;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;
import leaderboard.Leaderboard;
import models.Developer;
import models.SyncRequest;
import network.DeveloperNetwork;
import registry.DeveloperRegistry;

public class SyncSystem {
  private static final int VIP_THRESHOLD = 50;

  private static final int ACCEPT_BONUS = 10;

  private java.util.HashMap<Integer, Queue<SyncRequest>> regularInbox;

  private java.util.HashMap<Integer, PriorityQueue<SyncRequest>> vipInbox;

  private java.util.HashMap<Integer, SyncRequest> requestById;

  private DeveloperNetwork network;
  private Leaderboard leaderboard;
  private DeveloperRegistry registry;

  public SyncSystem(DeveloperNetwork network, Leaderboard leaderboard, DeveloperRegistry registry) {
    this.network = network;
    this.leaderboard = leaderboard;
    this.registry = registry;
    this.regularInbox = new java.util.HashMap<>();
    this.vipInbox = new java.util.HashMap<>();
    this.requestById = new java.util.HashMap<>();
  }

  public void sendRequest(int fromId, int toId, String goal) {
    Developer from = registry.getById(fromId);
    Developer to = registry.getById(toId);

    if (from == null || to == null) {
      System.out.println("✘  Developer not found.");
      return;
    }

    if (network.alreadyConnected(fromId, toId)) {
      System.out.println("✘  You are already directly connected to " + to.getName());
      return;
    }

    SyncRequest request = new SyncRequest(fromId, toId, goal, from.getShipScore());
    requestById.put(request.getId(), request);

    if (from.getShipScore() >= VIP_THRESHOLD) {
      vipInbox.putIfAbsent(
          toId, new PriorityQueue<>((a, b) -> b.getSenderShipScore() - a.getSenderShipScore()));
      vipInbox.get(toId).offer(request);
      System.out.println(
          "✔  [VIP] Sync Request sent from "
              + from.getName()
              + " → "
              + to.getName()
              + " [Request ID="
              + request.getId()
              + "]");
    } else {
      regularInbox.putIfAbsent(toId, new LinkedList<>());
      regularInbox.get(toId).offer(request);
      System.out.println(
          "✔  Sync Request sent from "
              + from.getName()
              + " → "
              + to.getName()
              + " [Request ID="
              + request.getId()
              + "]");
    }
  }

  public List<SyncRequest> viewInbox(int devId) {
    List<SyncRequest> result = new ArrayList<>();

    PriorityQueue<SyncRequest> vip = vipInbox.get(devId);
    if (vip != null && !vip.isEmpty()) {
      List<SyncRequest> vipList = new ArrayList<>(vip);
      vipList.sort((a, b) -> b.getSenderShipScore() - a.getSenderShipScore());
      result.addAll(vipList);
    }

    Queue<SyncRequest> regular = regularInbox.get(devId);
    if (regular != null) {
      result.addAll(regular);
    }

    return result;
  }

  public void acceptRequest(int requestId) {
    SyncRequest request = requestById.get(requestId);
    if (request == null) {
      System.out.println("✘  Request ID=" + requestId + " not found.");
      return;
    }

    removeFromInbox(request);

    Developer from = registry.getById(request.getFromId());
    Developer to = registry.getById(request.getToId());

    if (from == null || to == null) {
      System.out.println("✘  Developer no longer exists.");
      return;
    }

    int combinedScore = from.getShipScore() + to.getShipScore();
    network.addEdge(from.getId(), to.getId(), combinedScore);

    from.addShipScore(ACCEPT_BONUS);
    to.addShipScore(ACCEPT_BONUS);

    leaderboard.update(from);
    leaderboard.update(to);

    requestById.remove(requestId);
    System.out.println(
        "✔  Connection accepted! "
            + from.getName()
            + " ↔ "
            + to.getName()
            + " are now connected. [+"
            + ACCEPT_BONUS
            + " ship score each]");
  }

  public void rejectRequest(int requestId) {
    SyncRequest request = requestById.get(requestId);
    if (request == null) {
      System.out.println("✘  Request ID=" + requestId + " not found.");
      return;
    }

    removeFromInbox(request);
    requestById.remove(requestId);
    System.out.println("✔  Request rejected and removed from inbox.");
  }

  private void removeFromInbox(SyncRequest request) {
    int toId = request.getToId();

    PriorityQueue<SyncRequest> vip = vipInbox.get(toId);
    if (vip != null) {
      vip.remove(request);
    }

    Queue<SyncRequest> regular = regularInbox.get(toId);
    if (regular != null) {
      regular.remove(request);
    }
  }
}
