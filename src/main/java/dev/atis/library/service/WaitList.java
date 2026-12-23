package dev.atis.library.service;

import dev.atis.library.model.Member;

import java.util.*;

public class WaitList {

    private final Map<String, Queue<Member>> queuesByIsbn = new HashMap<>();
    public int join(String isbn, Member member) {
        Queue<Member> queue = queuesByIsbn.computeIfAbsent(isbn, key -> new ArrayDeque<>());

        if(queue.contains(member)) {
            throw new IllegalArgumentException("Member is already waiting for " + isbn);
        }

        queue.add(member);
        return queue.size();
    }

    public Optional<Member> next(String isbn) {
        return Optional.ofNullable(queuesByIsbn.get(isbn)).map(Queue::poll);
    }

    public int size(String isbn) {
        Queue<Member> queue = queuesByIsbn.get(isbn);
        if(queue == null) {
            return 0;
        }
        return queue.size();
    }
}