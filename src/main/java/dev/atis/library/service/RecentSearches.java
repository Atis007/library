package dev.atis.library.service;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class RecentSearches {
    private final Deque<String> recentSearches;
    private final int capacity;

    public RecentSearches(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be greater than 0.");
        }
        this.capacity = capacity;
        recentSearches = new ArrayDeque<>(capacity);
    }

    public void record(String text) {
        String stripped = text.strip();
        if (stripped.isEmpty()) {
            throw new IllegalArgumentException("Text must not be empty.");
        }

        recentSearches.remove(stripped);
        recentSearches.addFirst(stripped);
        if(recentSearches.size() > capacity) {
            recentSearches.removeLast();
        }
    }

    public List<String> asList() {
        return new ArrayList<>(recentSearches);
    }
}