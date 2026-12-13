package com.library.service;

import com.library.model.LibraryItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages the collection of library items. The GUI only talks to this class
 * and never keeps its own copy of the data.
 */
public class Library {

    private final ArrayList<LibraryItem> items = new ArrayList<>();
    private int nextId = 1;

    /** The id the next new item should use. */
    public int nextId() {
        return nextId;
    }

    public void add(LibraryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }
        if (getById(item.getId()) != null) {
            throw new IllegalArgumentException("An item with id " + item.getId() + " already exists.");
        }
        items.add(item);
        nextId = Math.max(nextId, item.getId() + 1);
    }

    /** Removes the item with the given id. Returns true if something was removed. */
    public boolean remove(int id) {
        LibraryItem item = getById(id);
        return item != null && items.remove(item);
    }

    /**
     * Replaces the stored item that has the same id as {@code updated}.
     * The borrowed state of the old item is kept.
     */
    public void update(LibraryItem updated) {
        if (updated == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }
        for (int i = 0; i < items.size(); i++) {
            LibraryItem old = items.get(i);
            if (old.getId() == updated.getId()) {
                if (old.isBorrowed() && !updated.isBorrowed()) {
                    updated.borrow(old.getBorrower());
                }
                items.set(i, updated);
                return;
            }
        }
        throw new IllegalArgumentException("No item with id " + updated.getId() + " exists.");
    }

    /** Returns the item with the given id, or null if there is none. */
    public LibraryItem getById(int id) {
        for (LibraryItem item : items) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    /** A read-only view of every item. */
    public List<LibraryItem> getAll() {
        return Collections.unmodifiableList(items);
    }

    /** Items whose title or author/publisher contains the keyword (ignoring case). */
    public List<LibraryItem> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }
        String needle = keyword.trim().toLowerCase();
        List<LibraryItem> matches = new ArrayList<>();
        for (LibraryItem item : items) {
            if (item.getTitle().toLowerCase().contains(needle)
                    || item.getCreator().toLowerCase().contains(needle)) {
                matches.add(item);
            }
        }
        return matches;
    }

    public int size() {
        return items.size();
    }

    /** Replaces the whole collection (used when loading from a file). */
    public void replaceAll(List<LibraryItem> newItems) {
        items.clear();
        nextId = 1;
        for (LibraryItem item : newItems) {
            add(item);
        }
    }
}
