package com.library.model;

import java.time.Year;

/**
 * Abstract base class for everything the library can hold.
 * Stores the common data (id, title, year) and the borrowing state.
 */
public abstract class LibraryItem implements Borrowable {

    public static final int MIN_YEAR = 1450;

    private final int id;
    private String title;
    private int year;
    private String borrower; // null while the item is available

    protected LibraryItem(int id, String title, int year) {
        if (id <= 0) {
            throw new IllegalArgumentException("Id must be a positive number.");
        }
        this.id = id;
        setTitle(title);
        setYear(year);
    }

    /** The newest year an item is allowed to have (the current year). */
    public static int getMaxYear() {
        return Year.now().getValue();
    }

    // ----- abstract behaviour implemented by subclasses -----

    /** A full, human-readable description of the item. */
    public abstract String getDetails();

    /** The author (books) or publisher (magazines). */
    public abstract String getCreator();

    /** The genre (books) or the kind of item (magazines). */
    public abstract String getCategory();

    // ----- getters and setters -----

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public final void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        this.title = title.trim();
    }

    public int getYear() {
        return year;
    }

    public final void setYear(int year) {
        if (year < MIN_YEAR || year > getMaxYear()) {
            throw new IllegalArgumentException(
                    "Year must be between " + MIN_YEAR + " and " + getMaxYear() + ".");
        }
        this.year = year;
    }

    public String getBorrower() {
        return borrower;
    }

    /** "Available" or "Borrowed by NAME". */
    public String getStatus() {
        return isBorrowed() ? "Borrowed by " + borrower : "Available";
    }

    // ----- Borrowable -----

    @Override
    public void borrow(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Borrower name cannot be empty.");
        }
        if (isBorrowed()) {
            throw new IllegalStateException("This item is already borrowed by " + borrower + ".");
        }
        this.borrower = name.trim();
    }

    @Override
    public void returnItem() {
        if (!isBorrowed()) {
            throw new IllegalStateException("This item is not borrowed.");
        }
        this.borrower = null;
    }

    @Override
    public boolean isBorrowed() {
        return borrower != null;
    }

    @Override
    public String toString() {
        return "#" + id + " " + title + " (" + year + ")";
    }
}
