package dev.atis.library.util;

import java.util.Collection;
import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;

public final class CollectionUtils {
    private CollectionUtils() {}

    public static <T extends Comparable<? super T>> Optional<T> maxOf(Collection<? extends T> items) {
        Objects.requireNonNull(items, "items cannot be null");

        return items.stream()
                .<T>map(item -> item)
                .max(Comparator.naturalOrder());
    }

    public static <T> void copyInto(Collection<? super T> target, Collection<? extends T> source) {
        Objects.requireNonNull(target, "target cannot be null");
        Objects.requireNonNull(source, "source cannot be null");
        target.addAll(source);
    }
}