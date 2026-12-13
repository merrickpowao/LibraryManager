package com.library.model;

/**
 * A book: a library item with an author and a genre.
 */
public class Book extends LibraryItem {

    public static final String[] GENRES = {
            "Fiction", "Non-fiction", "Mystery", "Fantasy", "Science Fiction",
            "Romance", "History", "Biography", "Other"
    };

    private String author;
    private String genre;

    public Book(int id, String title, String author, int year, String genre) {
        super(id, title, year);
        setAuthor(author);
        setGenre(genre);
    }

    public String getAuthor() {
        return author;
    }

    public final void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }
        this.author = author.trim();
    }

    public String getGenre() {
        return genre;
    }

    public final void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException("Genre cannot be empty.");
        }
        this.genre = genre.trim();
    }

    @Override
    public String getCreator() {
        return author;
    }

    @Override
    public String getCategory() {
        return genre;
    }

    @Override
    public String getDetails() {
        return "Book #" + getId() + "\n"
                + "Title: " + getTitle() + "\n"
                + "Author: " + author + "\n"
                + "Year: " + getYear() + "\n"
                + "Genre: " + genre + "\n"
                + "Status: " + getStatus();
    }

    @Override
    public String toString() {
        return "Book " + super.toString() + " by " + author;
    }
}
