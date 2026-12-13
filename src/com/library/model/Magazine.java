package com.library.model;

/**
 * A magazine: a library item with a publisher and an issue number.
 */
public class Magazine extends LibraryItem {

    private String publisher;
    private int issueNumber;

    public Magazine(int id, String title, String publisher, int year, int issueNumber) {
        super(id, title, year);
        setPublisher(publisher);
        setIssueNumber(issueNumber);
    }

    public String getPublisher() {
        return publisher;
    }

    public final void setPublisher(String publisher) {
        if (publisher == null || publisher.trim().isEmpty()) {
            throw new IllegalArgumentException("Publisher cannot be empty.");
        }
        this.publisher = publisher.trim();
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public final void setIssueNumber(int issueNumber) {
        if (issueNumber <= 0) {
            throw new IllegalArgumentException("Issue number must be a positive whole number.");
        }
        this.issueNumber = issueNumber;
    }

    @Override
    public String getCreator() {
        return publisher;
    }

    @Override
    public String getCategory() {
        return "Magazine";
    }

    @Override
    public String getDetails() {
        return "Magazine #" + getId() + "\n"
                + "Title: " + getTitle() + "\n"
                + "Publisher: " + publisher + "\n"
                + "Year: " + getYear() + "\n"
                + "Issue number: " + issueNumber + "\n"
                + "Status: " + getStatus();
    }

    @Override
    public String toString() {
        return "Magazine " + super.toString() + " issue " + issueNumber;
    }
}
