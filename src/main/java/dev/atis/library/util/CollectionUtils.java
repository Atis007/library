package dev.atis.library.util;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;

public final class CollectionUtils {
    private CollectionUtils() {}

    public static <T extends Comparable<? super T>> Optional<T> maxOf(Collection<? extends T> items) {
        Objects.requireNonNull(items, "items cannot be null");

        if (items.isEmpty()) {
            return Optional.empty();
        }
        T max = items.iterator().next();
        for (T item : items) {
            if (item.compareTo(max) > 0) {
                max = item;
            }
        }
        return Optional.of(max);
    }

    public static <T> void copyInto(Collection<? super T> target, Collection<? extends T> source) {
        Objects.requireNonNull(target, "target cannot be null");
        Objects.requireNonNull(source, "source cannot be null");
        target.addAll(source);
    }
}