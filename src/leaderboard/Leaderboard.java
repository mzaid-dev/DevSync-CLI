package leaderboard;

import java.util.ArrayList;
import java.util.List;
import models.Developer;

public class Leaderboard {
  private List<Developer> heap;

  public Leaderboard() {
    heap = new ArrayList<>();
  }

  public void update(Developer dev) {
    heap.removeIf(d -> d.getId() == dev.getId());
    heap.add(dev);
    heapifyUp(heap.size() - 1);
  }

  public List<Developer> getTopN(int n) {
    List<Developer> tempHeap = new ArrayList<>(heap);
    List<Developer> result = new ArrayList<>();

    int count = Math.min(n, tempHeap.size());
    for (int i = 0; i < count; i++) {
      int maxIdx = 0;
      for (int j = 1; j < tempHeap.size(); j++) {
        if (tempHeap.get(j).getShipScore() > tempHeap.get(maxIdx).getShipScore()) {
          maxIdx = j;
        }
      }
      result.add(tempHeap.get(maxIdx));
      tempHeap.remove(maxIdx);
    }

    return result;
  }

  public List<Developer> getFullRanking() {
    return getTopN(heap.size());
  }

  private void heapifyUp(int i) {
    while (i > 0) {
      int parent = (i - 1) / 2;
      if (heap.get(i).getShipScore() > heap.get(parent).getShipScore()) {
        Developer temp = heap.get(i);
        heap.set(i, heap.get(parent));
        heap.set(parent, temp);
        i = parent;
      } else {
        break;
      }
    }
  }

  private void heapifyDown(int i) {
    int size = heap.size();
    while (true) {
      int left = 2 * i + 1;
      int right = 2 * i + 2;
      int largest = i;

      if (left < size && heap.get(left).getShipScore() > heap.get(largest).getShipScore()) {
        largest = left;
      }
      if (right < size && heap.get(right).getShipScore() > heap.get(largest).getShipScore()) {
        largest = right;
      }

      if (largest != i) {
        Developer temp = heap.get(i);
        heap.set(i, heap.get(largest));
        heap.set(largest, temp);
        i = largest;
      } else {
        break;
      }
    }
  }
}
