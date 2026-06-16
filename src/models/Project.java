package models;

import java.util.ArrayList;
import java.util.List;

public class Project {
  private static int idCounter = 1;

  private int id;
  private int ownerId;
  private String name;
  private boolean deployed;
  private List<Integer> dependencyIds;

  public Project(int ownerId, String name, List<Integer> dependencyIds) {
    this.id = idCounter++;
    this.ownerId = ownerId;
    this.name = name;
    this.deployed = false;
    this.dependencyIds = new ArrayList<>(dependencyIds);
  }

  public int getId() {
    return id;
  }

  public int getOwnerId() {
    return ownerId;
  }

  public String getName() {
    return name;
  }

  public boolean isDeployed() {
    return deployed;
  }

  public List<Integer> getDependencyIds() {
    return dependencyIds;
  }

  public void setDeployed(boolean deployed) {
    this.deployed = deployed;
  }

  @Override
  public String toString() {
    return "Project{id="
        + id
        + ", name="
        + name
        + ", owner="
        + ownerId
        + ", deployed="
        + deployed
        + ", deps="
        + dependencyIds
        + "}";
  }
}
