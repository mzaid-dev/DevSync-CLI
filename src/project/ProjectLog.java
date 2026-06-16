package project;

import java.util.ArrayList;
import java.util.List;

public class ProjectLog {
  private LogNode head;
  private LogNode tail;
  private int size;

  public ProjectLog() {
    head = null;
    tail = null;
    size = 0;
  }

  public LogNode addEntry(String message) {
    LogNode newNode = new LogNode(message);

    if (tail == null) {
      head = newNode;
      tail = newNode;
    } else {
      newNode.prev = tail;
      tail.next = newNode;
      tail = newNode;
    }
    size++;
    return newNode;
  }

  public void removeNode(LogNode node) {
    if (node == null) return;

    if (node.prev != null) {
      node.prev.next = node.next;
    } else {
      head = node.next;
    }

    if (node.next != null) {
      node.next.prev = node.prev;
    } else {
      tail = node.prev;
    }

    size--;
  }

  public List<String> getEntries() {
    List<String> result = new ArrayList<>();
    LogNode current = head;
    int i = 1;
    while (current != null) {
      result.add("[" + i + "] " + current.message);
      current = current.next;
      i++;
    }
    return result;
  }

  public List<String> getEntriesReverse() {
    List<String> result = new ArrayList<>();
    LogNode current = tail;
    int i = size;
    while (current != null) {
      result.add("[" + i + "] " + current.message);
      current = current.prev;
      i--;
    }
    return result;
  }

  public int getSize() {
    return size;
  }
}
