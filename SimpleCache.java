import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class SimpleCache {
    // Thread-safe map to store our data
    private final Map<String, String> cacheMap;

    public SimpleCache(int capacity) {
        // Create a LinkedHashMap with access-order set to true (LRU behavior)
        this.cacheMap = Collections.synchronizedMap(
            new LinkedHashMap<String, String>(capacity, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                    // Automatically delete the oldest item if we exceed capacity
                    return size() > capacity;
                }
            }
        );
    }

    public void put(String key, String value) {
        cacheMap.put(key, value);
    }

    public String get(String key) {
        return cacheMap.get(key);
    }

    public boolean contains(String key) {
        return cacheMap.containsKey(key);
    }
}