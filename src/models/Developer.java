package models;

import java.util.ArrayList;
import java.util.List;

public class Developer {
  private static int idCounter = 1;

  private int id;
  private String name;
  private List<String> techStack;
  private int shipScore;

  public Developer(String name, List<String> techStack) {
    this.id = idCounter++;
    this.name = name;
    this.techStack = new ArrayList<>(techStack);
    this.shipScore = 0;
  }

  public int getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public List<String> getTechStack() {
    return techStack;
  }

  public int getShipScore() {
    return shipScore;
  }

  public void addShipScore(int points) {
    this.shipScore += points;
  }

  @Override
  public String toString() {
    return "Developer{id="
        + id
        + ", name="
        + name
        + ", tech="
        + techStack
        + ", score="
        + shipScore
        + "}";
  }
}
