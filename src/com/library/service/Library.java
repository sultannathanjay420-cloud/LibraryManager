package com.library.service;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class Library {

private static final String CSV_HEADER = "type,title,author,year,genre,issue,borrowedBy";
private final ArrayList<LibraryItem> items = new ArrayList<>();

public void add(LibraryItem item) {
if (item == null) {
throw new IllegalArgumentException("Item cannot be null.");
}
items.add(item);
}

public boolean remove(int id) {
return items.removeIf(item -> item.getId() == id);
}


public boolean update(LibraryItem updated) {
for (int i = 0; i < items.size(); i++) {
if (items.get(i).getId() == updated.getId()) {
items.set(i, updated);
return true;
}
}
return false;
}

public LibraryItem findById(int id) {
for (LibraryItem item : items) {
if (item.getId() == id) {
return item;
}
}
return null;
}


public List<LibraryItem> getAll() {
return Collections.unmodifiableList(items);
}

public List<LibraryItem> search(String keyword) {
List<LibraryItem> result = new ArrayList<>();
for (LibraryItem item : items) {

if (item.matches(keyword)) {
result.add(item);
}
}
return result;
}

public int size() {
return items.size();
}


public int getNextId() {
int max = 0;
for (LibraryItem item : items) {
max = Math.max(max, item.getId());
}
return max + 1;
}


public void loadSampleData() {
add(new Book("Noli Me Tangere", "Jose Rizal", 1887, "Fiction"));
add(new Book("Clean Code", "Robert C. Martin", 2008, "Technology"));
add(new Book("The Hobbit", "J.R.R. Tolkien", 1937, "Fantasy"));
add(new Book("Sapiens", "Yuval Noah Harari", 2011, "History"));
add(new Magazine("National Geographic", 2023, 145));
Book headFirst = new Book("Head First Java", "Kathy Sierra", 2005, "Technology");
headFirst.borrow("Juan Dela Cruz");
add(headFirst);
}

public void saveToFile(File file) throws IOException {
try (PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8)))) {
out.println(CSV_HEADER);
for (LibraryItem item : items) {
out.println(toCsvLine(item));
}
if (out.checkError()) {
throw new IOException("Writing to " + file.getName() + " failed.");
}
}
}


public void loadFromFile(File file) throws IOException {
List<LibraryItem> loaded = new ArrayList<>();
try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
int lineNo = 0;
while (scanner.hasNextLine()) {
String line = scanner.nextLine();
lineNo++;
if (line.isBlank() || (lineNo == 1 && line.startsWith("type,"))) {
continue;
}
try {
loaded.add(fromCsvLine(line));
} catch (IllegalArgumentException | IllegalStateException e) {
throw new IOException("Line " + lineNo + ": " + e.getMessage(), e);
}
}
}
items.clear();
items.addAll(loaded);
}

private static String toCsvLine(LibraryItem item) {
String author = "";
String genre = "";
String issue = "";
if (item instanceof Book book) {
author = book.getAuthor();
genre = book.getGenre();
} else if (item instanceof Magazine magazine) {
issue = String.valueOf(magazine.getIssueNumber());
}
String borrower = item.getBorrowedBy() == null ? "" : item.getBorrowedBy();
return String.join(",", csv(item.getType()), csv(item.getTitle()), csv(author),
String.valueOf(item.getYear()), csv(genre), issue, csv(borrower));
}


private static LibraryItem fromCsvLine(String line) {
List<String> f = splitCsv(line);
if (f.size() != 7) {
throw new IllegalArgumentException("expected 7 fields but found " + f.size());
}
String type = f.get(0).trim();
LibraryItem item;
try {
int year = Integer.parseInt(f.get(3).trim());
if (type.equals("Book")) {
item = new Book(f.get(1), f.get(2), year, f.get(4));
} else if (type.equals("Magazine")) {
item = new Magazine(f.get(1), year, Integer.parseInt(f.get(5).trim()));
} else {
throw new IllegalArgumentException("unknown type '" + type + "'");
}
} catch (NumberFormatException e) {
throw new IllegalArgumentException("year or issue number is not a whole number");
}


String borrower = f.get(6).trim();
if (!borrower.isEmpty()) {
item.borrow(borrower);
}
return item;
}


private static String csv(String value) {
if (value == null) {
return "";
}
String escaped = value.replace("\"", "\"\"");
boolean needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n");
return needsQuotes ? "\"" + escaped + "\"" : escaped;
}


private static List<String> splitCsv(String line) {
List<String> fields = new ArrayList<>();
StringBuilder current = new StringBuilder();
boolean inQuotes = false;
for (int i = 0; i < line.length(); i++) {
char c = line.charAt(i);
if (inQuotes) {
if (c == '"') {
if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
current.append('"');
i++;
} else {
inQuotes = false;
}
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