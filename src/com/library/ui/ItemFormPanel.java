package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.BorderFactory;
import java.awt.GridLayout;

/**
 * The form used to add and edit items.
 */
public class ItemFormPanel extends JPanel {

    private static final String TYPE_BOOK = "Book";
    private static final String TYPE_MAGAZINE = "Magazine";

    private final JComboBox<String> typeCombo = new JComboBox<>(new String[]{TYPE_BOOK, TYPE_MAGAZINE});
    private final JTextField titleField = new JTextField();
    private final JTextField authorField = new JTextField();
    private final JTextField yearField = new JTextField();
    private final JComboBox<String> genreCombo = new JComboBox<>(Book.GENRES);
    private final JTextField issueField = new JTextField();
    private final JLabel authorLabel = new JLabel("Author:");

    public ItemFormPanel() {
        setLayout(new GridLayout(3, 4, 8, 6));
        setBorder(BorderFactory.createTitledBorder("Item details"));

        add(new JLabel("Type:"));
        add(typeCombo);
        add(new JLabel("Title:"));
        add(titleField);

        add(authorLabel);
        add(authorField);
        add(new JLabel("Year:"));
        add(yearField);

        add(new JLabel("Genre:"));
        add(genreCombo);
        add(new JLabel("Issue number (magazines):"));
        add(issueField);

        typeCombo.addActionListener(e -> updateTypeFields());
        updateTypeFields();
    }

    /** Enables only the fields that make sense for the chosen type. */
    private void updateTypeFields() {
        boolean isBook = TYPE_BOOK.equals(typeCombo.getSelectedItem());
        authorLabel.setText(isBook ? "Author:" : "Publisher:");
        genreCombo.setEnabled(isBook);
        issueField.setEnabled(!isBook);
        if (isBook) {
            issueField.setText("");
        }
    }

    /** Fills the form with the data of an existing item. */
    public void showItem(LibraryItem item) {
        if (item instanceof Magazine) {
            Magazine magazine = (Magazine) item;
            typeCombo.setSelectedItem(TYPE_MAGAZINE);
            issueField.setText(String.valueOf(magazine.getIssueNumber()));
        } else if (item instanceof Book) {
            typeCombo.setSelectedItem(TYPE_BOOK);
            genreCombo.setSelectedItem(((Book) item).getGenre());
        }
        titleField.setText(item.getTitle());
        authorField.setText(item.getCreator());
        yearField.setText(String.valueOf(item.getYear()));
    }

    /** Empties every field. */
    public void clear() {
        typeCombo.setSelectedItem(TYPE_BOOK);
        titleField.setText("");
        authorField.setText("");
        yearField.setText("");
        genreCombo.setSelectedIndex(0);
        issueField.setText("");
        titleField.requestFocusInWindow();
    }
}
