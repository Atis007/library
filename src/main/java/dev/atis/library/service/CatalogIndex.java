package dev.atis.library.service;

import dev.atis.library.model.Book;

import java.util.*;

public class CatalogIndex {

    Map<String, List<Book>> index = new TreeMap<>();
    public CatalogIndex(Collection<Book> books) {
        for(Book book : books){
            List<Book> booksOfAuthor = index.get(book.author());
            if(booksOfAuthor == null){
                booksOfAuthor = new ArrayList<>();
                index.put(book.author(), booksOfAuthor);
            }
            booksOfAuthor.add(book);
        }
    }

    public SortedSet<String> authors(){
        return Collections.unmodifiableSortedSet(new TreeSet<>(index.keySet()));
    }

    public List<Book> booksByAuthor(String author){
        Objects.requireNonNull(author, "author must not be null");
        List<Book> list = index.get(author);
        if(list == null) return List.of(); // the author is not known
        return List.copyOf(list);
    }

    public int size() {
        int size = 0;
        for (List<Book> booksOfAuthor : index.values()) {
            size += booksOfAuthor.size();
        }
        return size;
    }

    public int removeOlderThanYear(int year){
        int removed = 0;
        Iterator<List<Book>> authorIterator = index.values().iterator();
        while(authorIterator.hasNext()) {
            List<Book> booksOfAuthor = authorIterator.next();
            Iterator<Book> iterator = booksOfAuthor.iterator();
            while(iterator.hasNext()){
                Book book = iterator.next();
                if(book.year() < year){
                    iterator.remove();
                    removed++;
                }
            }

            if(booksOfAuthor.isEmpty()){
                authorIterator.remove();
            }
        }
        return removed;
    }
}