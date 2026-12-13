package com.library;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import com.library.service.Library;

public class Main {
    public static void main(String[] args) {
        Library library = new Library();
        library.add(new Book(library.nextId(), "Dune", "Frank Herbert", 1965, "Science Fiction"));
        library.add(new Book(library.nextId(), "Emma", "Jane Austen", 1815, "Romance"));
        library.add(new Magazine(library.nextId(), "National Geographic", "NG Society", 2020, 5));

        System.out.println("All items:");
        for (LibraryItem item : library.getAll()) {
            System.out.println("  " + item);
        }

        System.out.println("Search 'jane': " + library.search("jane"));
        System.out.println("Search 'dune': " + library.search("dune"));

        library.getById(1).borrow("Ana");
        System.out.println(library.getById(1).getDetails());

        System.out.println("Removed id 2: " + library.remove(2));
        System.out.println("Items left: " + library.size());

        try {
            new Book(10, "", "Nobody", 1900, "Fiction");
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected bad input: " + e.getMessage());
        }
        try {
            new Book(11, "Future Book", "Nobody", 3000, "Fiction");
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected bad input: " + e.getMessage());
        }
    }
}
