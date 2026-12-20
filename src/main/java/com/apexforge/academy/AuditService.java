package com.apexforge.academy;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

  private final Map<String, AuditEntry> entries = new ConcurrentHashMap<>();
  private int counter = 0;

  record AuditEntry(String id, Instant timestamp, String action, String userId, String details) {}

  public synchronized void log(String action, String userId, String details) {
    String id = "AUDIT-" + (++counter) + "-" + System.currentTimeMillis();
    entries.put(id, new AuditEntry(id, Instant.now(), action, userId, details));
  }

  public Map<String, AuditEntry> getAll() {
    return Map.copyOf(entries);
  }

  public Map<String, AuditEntry> getByUser(String userId) {
    Map<String, AuditEntry> result = new ConcurrentHashMap<>();
    entries.forEach((k, v) -> { if (userId.equals(v.userId())) result.put(k, v); });
    return Map.copyOf(result);
  }
}
