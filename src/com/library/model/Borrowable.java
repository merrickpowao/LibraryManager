package com.library.model;

/**
 * Contract for items that can be lent out to a borrower.
 */
public interface Borrowable {

    /** Marks the item as borrowed by the given person. */
    void borrow(String name);

    /** Marks the item as available again. */
    void returnItem();

    /** Returns true while the item is lent out. */
    boolean isBorrowed();
}
