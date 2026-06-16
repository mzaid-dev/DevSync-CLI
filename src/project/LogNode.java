package project;

public class LogNode {
  String message;
  LogNode prev;
  LogNode next;

  public LogNode(String message) {
    this.message = message;
    this.prev = null;
    this.next = null;
  }
}
