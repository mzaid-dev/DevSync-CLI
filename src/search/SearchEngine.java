package search;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SearchEngine {
  public List<String> searchLogs(Map<Integer, List<String>> allLogs, String pattern) {
    List<String> results = new ArrayList<>();

    if (pattern == null || pattern.isEmpty()) return results;

    int[] failure = buildFailureFunction(pattern);

    for (Map.Entry<Integer, List<String>> entry : allLogs.entrySet()) {
      int projectId = entry.getKey();
      List<String> logs = entry.getValue();

      for (String logEntry : logs) {
        if (kmpSearch(logEntry, pattern, failure)) {
          results.add("Project[" + projectId + "]: " + logEntry);
        }
      }
    }

    return results;
  }

  private int[] buildFailureFunction(String pattern) {
    int m = pattern.length();
    int[] failure = new int[m];
    failure[0] = 0;

    int k = 0;
    for (int i = 1; i < m; i++) {
      while (k > 0 && pattern.charAt(i) != pattern.charAt(k)) {
        k = failure[k - 1];
      }

      if (pattern.charAt(i) == pattern.charAt(k)) {
        k++;
      }
      failure[i] = k;
    }

    return failure;
  }

  private boolean kmpSearch(String text, String pattern, int[] failure) {
    int n = text.length();
    int m = pattern.length();

    if (m == 0) return true;
    if (n < m) return false;

    text = text.toLowerCase();
    pattern = pattern.toLowerCase();

    int j = 0;
    for (int i = 0; i < n; i++) {
      while (j > 0 && text.charAt(i) != pattern.charAt(j)) {
        j = failure[j - 1];
      }

      if (text.charAt(i) == pattern.charAt(j)) {
        j++;
      }

      if (j == m) {
        return true;
      }
    }

    return false;
  }
}
