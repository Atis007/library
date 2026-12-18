package dev.atis.library.service;

import dev.atis.library.model.Member;

import java.util.*;

public class WaitList {

    private final Map<String, Queue<Member>> queuesByIsbn = new HashMap<>();
    public int join(String isbn, Member member) {
        Queue<Member> queue = queuesByIsbn.get(isbn);
        if(queue == null) {
            queue = new ArrayDeque<>();
            queuesByIsbn.put(isbn, queue);
        }
        if(queue.contains(member)) {
            throw new IllegalArgumentException("Member is already waiting for " + isbn);
        }

        queue.add(member);
        return queue.size();
    }

    public Optional<Member> next(String isbn) {
        Queue<Member> queue = queuesByIsbn.get(isbn);
        if(queue == null || queue.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(queue.remove());
    }

    public int size(String isbn) {
        Queue<Member> queue = queuesByIsbn.get(isbn);
        if(queue == null) {
            return 0;
        }
        return queue.size();
    }
}