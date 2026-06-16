package models;

public class SyncRequest {
  private static int idCounter = 1;

  private int id;
  private int fromId;
  private int toId;
  private String goal;
  private int senderShipScore;

  public SyncRequest(int fromId, int toId, String goal, int senderShipScore) {
    this.id = idCounter++;
    this.fromId = fromId;
    this.toId = toId;
    this.goal = goal;
    this.senderShipScore = senderShipScore;
  }

  public int getId() {
    return id;
  }

  public int getFromId() {
    return fromId;
  }

  public int getToId() {
    return toId;
  }

  public String getGoal() {
    return goal;
  }

  public int getSenderShipScore() {
    return senderShipScore;
  }

  @Override
  public String toString() {
    return "SyncRequest{id="
        + id
        + ", from="
        + fromId
        + ", to="
        + toId
        + ", score="
        + senderShipScore
        + ", goal=\""
        + goal
        + "\"}";
  }
}
