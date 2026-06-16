package registry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Trie {
  private static class TrieNode {
    HashMap<Character, TrieNode> children;
    List<Integer> devIds;
    boolean isEnd;

    TrieNode() {
      children = new HashMap<>();
      devIds = new ArrayList<>();
      isEnd = false;
    }
  }

  private TrieNode root;

  public Trie() {
    root = new TrieNode();
  }

  public void insert(String word, int devId) {
    TrieNode current = root;
    for (char ch : word.toCharArray()) {
      current.children.putIfAbsent(ch, new TrieNode());
      current = current.children.get(ch);
    }
    current.isEnd = true;
    if (!current.devIds.contains(devId)) {
      current.devIds.add(devId);
    }
  }

  public List<Integer> search(String prefix) {
    List<Integer> result = new ArrayList<>();
    TrieNode current = root;

    for (char ch : prefix.toCharArray()) {
      if (!current.children.containsKey(ch)) {
        return result;
      }
      current = current.children.get(ch);
    }

    collectIds(current, result);
    return result;
  }

  private void collectIds(TrieNode node, List<Integer> result) {
    if (node.isEnd) {
      for (int id : node.devIds) {
        if (!result.contains(id)) {
          result.add(id);
        }
      }
    }
    for (TrieNode child : node.children.values()) {
      collectIds(child, result);
    }
  }
}
