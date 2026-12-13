package com.library.service;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Saves a library to a CSV file and loads it back.
 * Columns: type, id, title, creator, year, genre or issue number, borrower
 */
public class LibraryFileHandler {

    private static final String HEADER = "type,id,title,creator,year,genre_or_issue,borrower";

    private LibraryFileHandler() {
    }

    public static void save(Library library, File file) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
            out.println(HEADER);
            for (LibraryItem item : library.getAll()) {
                String type = (item instanceof Magazine) ? "MAGAZINE" : "BOOK";
                String extra = (item instanceof Magazine)
                        ? String.valueOf(((Magazine) item).getIssueNumber())
                        : item.getCategory();
                out.println(String.join(",",
                        type,
                        String.valueOf(item.getId()),
                        quote(item.getTitle()),
                        quote(item.getCreator()),
                        String.valueOf(item.getYear()),
                        quote(extra),
                        quote(item.isBorrowed() ? item.getBorrower() : "")));
            }
            if (out.checkError()) {
                throw new IOException("Could not write to " + file.getName());
            }
        }
    }

    /**
     * Reads items from a CSV file. Nothing is returned unless the whole file is valid.
     *
     * @throws IOException if the file cannot be read or contains an invalid line
     */
    public static List<LibraryItem> load(File file) throws IOException {
        List<LibraryItem> items = new ArrayList<>();
        try (Scanner in = new Scanner(file, StandardCharsets.UTF_8)) {
            int lineNumber = 0;
            while (in.hasNextLine()) {
                String line = in.nextLine();
                lineNumber++;
                if (lineNumber == 1 && line.startsWith("type,")) {
                    continue; // header
                }
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    items.add(parseLine(line));
                } catch (IllegalArgumentException e) {
                    throw new IOException("Line " + lineNumber + ": " + e.getMessage());
                }
            }
        }
        return items;
    }

    private static LibraryItem parseLine(String line) {
        List<String> f = splitCsv(line);
        if (f.size() != 7) {
            throw new IllegalArgumentException("expected 7 columns but found " + f.size() + ".");
        }
        int id = parseInt(f.get(1), "id");
        int year = parseInt(f.get(4), "year");
        LibraryItem item;
        if (f.get(0).equals("BOOK")) {
            item = new Book(id, f.get(2), f.get(3), year, f.get(5));
        } else if (f.get(0).equals("MAGAZINE")) {
            item = new Magazine(id, f.get(2), f.get(3), year, parseInt(f.get(5), "issue number"));
        } else {
            throw new IllegalArgumentException("unknown type '" + f.get(0) + "'.");
        }
        if (!f.get(6).isEmpty()) {
            item.borrow(f.get(6));
        }
        return item;
    }

    private static int parseInt(String text, String name) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be a whole number.");
        }
    }

    /** Wraps a value in quotes so commas and quotes inside it are safe. */
    private static String quote(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    /** Splits one CSV line, understanding quoted values. */
    private static List<String> splitCsv(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else if (c == '"') {
                    inQuotes = false;
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }
}
