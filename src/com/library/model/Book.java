package com.library.model;

public class Book extends LibraryItem {

private String author;
private String genre;

public Book(String title, String author, int year, String genre) {
super(title, year);
setAuthor(author);
setGenre(genre);
}

public Book(int id, String title, String author, int year, String genre) {
super(id, title, year);
setAuthor(author);
setGenre(genre);
}

public String getAuthor(){
return author;
}

public final void setAuthor(String author){
if (author == null || author.isBlank()) {
throw new IllegalArgumentException("Author cannot be empty.");
}
this.author = author.trim();
}

public String getGenre() {
return genre;
}

public final void setGenre(String genre) {
if (genre == null || genre.isBlank()) {
throw new IllegalArgumentException("Genre cannot be empty.");
}
this.genre = genre.trim();
}

@Override
public String getType() {
return "Book";
}

@Override
public String getDetails() {
return String.join("\n",
"Type: Book",
"ID: " + getId(),
"Title: " + getTitle(),
"Author: " + author,
"Year: " + getYear(),
"Genre: " + genre,
"Status: " + getStatus());
}

@Override
public boolean matches(String keyword) {
return super.matches(keyword) || author.toLowerCase().contains(keyword.trim().toLowerCase());
}

@Override
public String toString() {
return "Book[id=" + getId() + ", title=" + getTitle() + ", author=" + author + ", year=" + getYear() + ", genre=" + genre + ", status=" + getStatus() + "]";
}
}
