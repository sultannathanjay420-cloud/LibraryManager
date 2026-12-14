package com.library.model;

import java.time.Year;

public abstract class LibraryItem implements Borrowable {

public static final int MIN_YEAR = 1450;
private static int nextId = 1;
private final int id;
private String title;
private int year;
private String borrowedBy;

protected LibraryItem(String title, int year) {
this(nextId, title, year);
}

protected LibraryItem(int id, String title, int year) {

setTitle(title);
setYear(year);
this.id = id;

if (id >= nextId) {
nextId = id + 1;
}
}

public static int currentYear() {
return Year.now().getValue();
}

public int getId() {
return id;
}

public String getTitle() {
return title;
}

public final void setTitle(String title) {
if (title == null || title.isBlank()) {
throw new IllegalArgumentException("Title cannot be empty.");
}
this.title = title.trim();
}

public int getYear() {
return year;
}

public final void setYear(int year) {
int max = currentYear();
if (year < MIN_YEAR || year > max) {
throw new IllegalArgumentException("Year must be between " + MIN_YEAR + " and " + max + ".");
}
this.year = year;
}

public String getBorrowedBy() {
return borrowedBy;
}


@Override
public void borrow(String name) {
if (name == null || name.isBlank()) {
throw new IllegalArgumentException("Borrower name cannot be empty.");
}
if (isBorrowed()) {
throw new IllegalStateException("'" + title + "' is already borrowed by " + borrowedBy + ".");
}
borrowedBy = name.trim();
}

@Override
public void returnItem() {
if (!isBorrowed()) {
throw new IllegalStateException("'" + title + "' is not currently borrowed.");
}
borrowedBy = null;
}

@Override
public boolean isBorrowed() {
return borrowedBy != null;
}

public String getStatus() {
return isBorrowed() ? "Borrowed by " + borrowedBy : "Available";
}


public abstract String getDetails();

public abstract String getType();

public boolean matches(String keyword) {
if (keyword == null || keyword.isBlank()) {
return true;
}
return title.toLowerCase().contains(keyword.trim().toLowerCase());
}

@Override
public String toString() {
return getType() + "[id=" + id + ", title=" + title + ", year=" + year + ", status=" + getStatus() + "]";
}
}