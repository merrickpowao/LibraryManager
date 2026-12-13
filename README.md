# Personal Library Manager

**Name:** Karl Merrick Powao
**Section:** G7
**Course:** OOP 1 - Final Project

A desktop application built with Java Swing that lets a user manage a personal collection of books and magazines.

## Features

- View every item in a table (title, author, year, genre, status).
- Add books and magazines with a form (text fields plus a genre drop-down).
- Edit or delete the selected row (deleting asks for confirmation).
- Search by title or author; the Clear button shows everything again.
- Borrow and return items; the borrower's name is asked when borrowing.
- Double-click a row to see the full details of the item.
- Input validation: title and author cannot be empty, and the year must be a whole number between 1450 and the current year. Errors are shown in dialogs and the program does not crash on bad input.
- Bonus: save and load the library as a CSV file (File menu), a menu bar, and sorting by clicking a column header.

## How to run

1. Install JDK 17 or newer.
2. Open the project folder in IntelliJ IDEA (File > Open).
3. Make sure the project SDK is set to your JDK (File > Project Structure).
4. Open `src/com/library/Main.java` and click the green Run button beside `main`.

The data lives in memory while the program runs. Use File > Save... to keep it in a CSV file and File > Load... to open it again.

## Screenshot

![Screenshot of the running application](docs/screenshot.png)

## UML class diagram

![UML class diagram](docs/uml.png)

## Project structure

```
src/com/library/
  Main.java
  model/    LibraryItem (abstract), Borrowable (interface), Book, Magazine
  service/  Library, LibraryFileHandler
  ui/       MainFrame, ItemFormPanel
docs/       uml.png, screenshot.png
```

## Reflection

The hardest part of this project was keeping the window and the data separate. At first it felt easier to read values straight from the table, but I learned that the table should only display what the `Library` holds. The table keeps a hidden ID column so every row can be matched to its item, which also kept selection working after sorting and searching. Another tricky part was making the table remember the selected row after an edit or a borrow, because reloading the rows cleared it.

I used each OOP principle on purpose. Abstraction is the abstract class `LibraryItem`, which holds the shared fields and declares abstract methods such as `getDetails()`. Inheritance appears in `Book` and `Magazine`, which extend it and add their own data (author and genre, or publisher and issue number). Encapsulation means every field is private, and the setters reject bad values, for example an empty title or a year outside 1450 to the current year. Polymorphism shows when a row is double-clicked: the program calls `getDetails()` through a `LibraryItem` reference and each subclass answers in its own way. The `Borrowable` interface describes borrowing and returning, and the `Library` class keeps everything in an `ArrayList<LibraryItem>` so the GUI classes never keep their own copy.

Writing the validation taught me to think about everything a user might type, such as empty fields, letters in the year, or no selected row. I also learned that small commits after each milestone make mistakes much easier to find. Next time I would add unit tests for the model and service classes early on, and let the table save its sorting between runs.
