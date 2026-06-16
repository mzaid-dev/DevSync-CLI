package registry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import models.Developer;

public class DeveloperRegistry {
  private HashMap<Integer, Developer> developerMap;

  private Trie techTrie;

  private LRUCache lruCache;

  public DeveloperRegistry() {
    developerMap = new HashMap<>();
    techTrie = new Trie();
    lruCache = new LRUCache(5);
  }

  public Developer register(String name, List<String> techStack) {
    Developer dev = new Developer(name, techStack);
    developerMap.put(dev.getId(), dev);

    for (String tech : techStack) {
      techTrie.insert(tech.toLowerCase(), dev.getId());
    }

    System.out.println("✔  Developer registered: " + dev.getName() + " [ID=" + dev.getId() + "]");
    return dev;
  }

  public Developer view(int devId) {
    Developer cached = lruCache.get(devId);
    if (cached != null) {
      System.out.println("[Cache HIT]");
      return cached;
    }

    Developer dev = developerMap.get(devId);
    if (dev == null) {
      System.out.println("✘  Developer not found: ID=" + devId);
      return null;
    }

    System.out.println("[Cache MISS — loaded from registry]");
    lruCache.put(devId, dev);
    return dev;
  }

  public List<Developer> searchByTech(String prefix) {
    List<Integer> ids = techTrie.search(prefix.toLowerCase());
    List<Developer> results = new ArrayList<>();
    for (int id : ids) {
      Developer dev = developerMap.get(id);
      if (dev != null) results.add(dev);
    }
    return results;
  }

  public Developer getById(int devId) {
    return developerMap.get(devId);
  }

  public List<Developer> getAllDevelopers() {
    return new ArrayList<>(developerMap.values());
  }
}
