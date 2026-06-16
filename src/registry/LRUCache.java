package registry;

import java.util.HashMap;
import models.Developer;

public class LRUCache {
  private static class Node {
    int key;
    Developer value;
    Node prev;
    Node next;

    Node(int key, Developer value) {
      this.key = key;
      this.value = value;
    }
  }

  private int capacity;
  private HashMap<Integer, Node> map;
  private Node head;
  private Node tail;

  public LRUCache(int capacity) {
    this.capacity = capacity;
    this.map = new HashMap<>();

    head = new Node(-1, null);
    tail = new Node(-1, null);
    head.next = tail;
    tail.prev = head;
  }

  public Developer get(int key) {
    if (!map.containsKey(key)) return null;

    Node node = map.get(key);
    moveToFront(node);
    return node.value;
  }

  public void put(int key, Developer value) {
    if (map.containsKey(key)) {
      Node node = map.get(key);
      node.value = value;
      moveToFront(node);
      return;
    }

    if (map.size() == capacity) {
      Node lru = tail.prev;
      removeNode(lru);
      map.remove(lru.key);
    }

    Node newNode = new Node(key, value);
    map.put(key, newNode);
    addToFront(newNode);
  }

  private void addToFront(Node node) {
    node.next = head.next;
    node.prev = head;
    head.next.prev = node;
    head.next = node;
  }

  private void removeNode(Node node) {
    node.prev.next = node.next;
    node.next.prev = node.prev;
  }

  private void moveToFront(Node node) {
    removeNode(node);
    addToFront(node);
  }
}
