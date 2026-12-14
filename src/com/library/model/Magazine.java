package com.library.model;

public class Magazine extends LibraryItem {

private int issueNumber;

public Magazine(String title, int year, int issueNumber) {
super(title, year);
setIssueNumber(issueNumber);
}

public Magazine(int id, String title, int year, int issueNumber) {
super(id, title, year);
setIssueNumber(issueNumber);
}

public int getIssueNumber() {
return issueNumber;
}

public final void setIssueNumber(int issueNumber) {
if (issueNumber < 1) {
throw new IllegalArgumentException("Issue number must be a positive whole number.");
}
this.issueNumber = issueNumber;
}

@Override
public String getType() {
return "Magazine";
}

@Override
public String getDetails() {
return String.join("\n",
"Type: Magazine",
"ID: " + getId(),
"Title: " + getTitle(),
"Issue number: " + issueNumber,
"Year: " + getYear(),
"Status: " + getStatus());
}

@Override
public String toString() {
return "Magazine[id=" + getId() + ", title=" + getTitle() + ", issue=" + issueNumber + ", year=" + getYear() + ", status=" + getStatus() + "]";
}
}
