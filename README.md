# Personal Library Manager

A desktop Java Swing application to manage someone's own personal collection of books and magazines. This is for learning OOP in a real GUI application.

**Author:** Nathan Jay G. Sultan<br>
**Section:** G7<br>
**Course:** Object Oriented Programming (CSIT227)

![Personal Library Manager screenshot](docs/screenshot.png)


![UML class diagram](docs/uml.png)

## Features

| Area | What it does |
|---|---|
| **Manage items** | Add books and magazines with a validated form, edit the selected row, or delete it after a confirmation dialog. Invalid input is rejected with a clear message and the item stays unchanged. |
| **Search** | Filter by title or author (case-insensitive) with the **Search** button or the **Enter** key. **Clear** resets the table. A counter shows how many items match. |
| **Borrow / Return** | Enter a borrower's name when borrowing, and the Status column shows whether the item is Borrowed or Available. The borrower's name is kept out of the table for privacy. Items that are already borrowed are rejected with a clear message. |
| **Details view** | Double-click a row to see every field of the item, including who borrowed it. |
| **Sorting** | Click any column header to sort. ID and Year sort as numbers. |
| **Save / Load** | Save the library to a CSV file and load it again later. A bad file never replaces the current library, and the error names the line that failed. |
| **Menu bar** | **File > Save, Load, Exit** (`Ctrl+S` and `Ctrl+O` also work). |

Books store a title, author, year and genre. Magazines store a title, year and issue number.

## Input validation

- Title cannot be empty, and a book's author cannot be empty.
- Year must be a whole number between 1450 and the current year.
- A magazine's issue number must be a whole number of 1 or more.
- Borrower name cannot be empty.
- Invalid input shows an error dialog. The application does not crash.

## Requirements

- JDK 17 or newer
- IntelliJ IDEA (optional, for development)

## How to Run

**IntelliJ IDEA**

1. Open the `LibraryManager` folder as a project.
2. Open `src/com/library/Main.java`.
3. Click the green Run icon next to `main`.

**Command line (macOS / Linux)**

```
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out com.library.Main
```

**Command line (Windows PowerShell)**

```
mkdir -Force out
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out com.library.Main
```

## Project Structure

```
LibraryManager/
├── src/com/library/
│   ├── Main.java
│   ├── model/      LibraryItem, Borrowable, Book, Magazine
│   ├── service/    Library
│   └── ui/         MainFrame, ItemFormPanel
├── docs/
│   ├── screenshot.png
│   └── uml.png
├── .gitignore
└── README.md
```

The GUI never keeps its own list of items. `MainFrame` asks `Library` for them and redraws the table every time something changes.

## Design

| OOP principle | Where it is used |
|---|---|
| **Abstraction** | `LibraryItem` is abstract and declares `getDetails()` and `getType()`, so every item type has to describe itself. |
| **Inheritance** | `Book` and `Magazine` extend `LibraryItem` and reuse its title, year and borrowing logic through `super(...)`. |
| **Encapsulation** | All fields are private. Setters validate their input (blank title, author or genre, year range, issue number below 1) and are `final` because the constructors call them. `Library.getAll()` returns an unmodifiable list. |
| **Polymorphism** | `getDetails()` is called through a `LibraryItem` reference when you double-click a row, and `Book.matches()` also checks the author when `Library.search()` runs. |
| **Interface** | `Borrowable` defines `borrow`, `returnItem` and `isBorrowed`. `LibraryItem` implements it, so both `Book` and `Magazine` can be borrowed. |

## Reflection

This was my first time using IntelliJ IDEA, so even getting the project set up took some time. I was unfamiliar with the interface and had to learn where things were and how the project was organized before I could focus on the code. It took a while for me to understand how the different parts fit together, but I was able to complete a working version despite the difficult circumstances and timing around being assigned the final project.

Building the application helped me connect the OOP concepts from class to a program that people can actually use. I found it useful to keep the item classes, library logic, and Swing interface separate. One challenge was handling sorted table rows: the row number shown in the interface can differ from its position in the model, so I needed to convert the selected row before editing, deleting, or borrowing an item. I also had to make sure CSV values are quoted correctly so commas in a title do not break the saved file.

I learned that validation and error handling matter just as much as the main features. Checking input before changing an item helps prevent invalid data, and reporting which CSV line failed makes loading problems easier to understand. Overall, this project gave me more practice with inheritance, encapsulation, interfaces, and keeping a GUI in sync with its underlying data. I still have more to learn about IntelliJ IDEA, but finishing this project gave me a better starting point for using it again.
