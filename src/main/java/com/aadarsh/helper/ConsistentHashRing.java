package com.aadarsh.helper;

import java.security.MessageDigest;
import java.util.*;
import java.nio.charset.StandardCharsets;

public class ConsistentHashRing {

    private final SortedMap<Long, String> circle = new TreeMap<>();
    private static final int VIRTUAL_NODES = 100; // 100 points per server for better distribution

    // Logic 1: Add a Server Instance to the Ring
    public void addNode(String instanceId) {
        for (int i = 0; i < VIRTUAL_NODES; i++) {
            long hash = hash(instanceId + "-node-" + i);
            circle.put(hash, instanceId);
        }
    }

    // Logic 2: Find which Instance owns a specific Device
    public String getOwner(String deviceId) {
        if (circle.isEmpty()) return null;

        long hash = hash(deviceId);

        // Find the first node >= hash
        if (!circle.containsKey(hash)) {
            SortedMap<Long, String> tailMap = circle.tailMap(hash);
            hash = tailMap.isEmpty() ? circle.firstKey() : tailMap.firstKey();
        }
        return circle.get(hash);
    }

    // Helper: MD5 Hashing (returns a Long)
    private long hash(String key) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(key.getBytes(StandardCharsets.UTF_8));
            // Convert first 8 bytes to long
            long h = 0;
            for (int i = 0; i < 8; i++) {
                h = (h << 8) | (digest[i] & 0xFF);
            }
            return h;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
