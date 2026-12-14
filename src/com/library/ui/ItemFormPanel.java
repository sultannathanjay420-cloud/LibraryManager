package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.GridLayout;
import java.time.Year;


public class ItemFormPanel extends JPanel {
public static final String[] TYPES = {"Book", "Magazine"};
public static final String[] GENRES = {
"Fiction", "Non-Fiction", "Fantasy", "Mystery", "Romance",
"Science", "History", "Biography", "Technology", "Other"
};

private final JComboBox<String> typeBox = new JComboBox<>(TYPES);
private final JTextField titleField = new JTextField(15);
private final JLabel creatorLabel = new JLabel("Author:");
private final JTextField creatorField = new JTextField(15);
private final JTextField yearField = new JTextField(6);
private final JComboBox<String> genreBox = new JComboBox<>(GENRES);
private final JLabel issueLabel = new JLabel("Issue No.:");
private final JTextField issueField = new JTextField(6);

public ItemFormPanel() {
setLayout(new GridLayout(3, 4, 10, 8));
setBorder(BorderFactory.createCompoundBorder(
BorderFactory.createTitledBorder("Item Details"),
BorderFactory.createEmptyBorder(5, 10, 10, 10)));

add(new JLabel("Type:"));
add(typeBox);
add(new JLabel("Title:"));
add(titleField);

add(creatorLabel);
add(creatorField);
add(new JLabel("Year:"));
add(yearField);

add(new JLabel("Genre:"));
add(genreBox);
add(issueLabel);
add(issueField);


typeBox.addActionListener(e -> updateFieldsForType());
updateFieldsForType();
}

private boolean isMagazineSelected() {
return "Magazine".equals(typeBox.getSelectedItem());
}

private void updateFieldsForType() {
boolean magazine = isMagazineSelected();

creatorLabel.setEnabled(!magazine);
creatorField.setEnabled(!magazine);
genreBox.setEnabled(!magazine);
issueField.setEnabled(magazine);
issueLabel.setEnabled(magazine);
if (magazine) {
creatorField.setText("");
} else {
issueField.setText("");
}
}


public LibraryItem buildItem(int id) {
String title = titleField.getText().trim();
String creator = creatorField.getText().trim();
String yearText = yearField.getText().trim();

if (title.isEmpty()) {
titleField.requestFocus();
throw new IllegalArgumentException("Title cannot be empty.");
}
if (!isMagazineSelected() && creator.isEmpty()) {
creatorField.requestFocus();
throw new IllegalArgumentException("Author cannot be empty.");
}

int year;
try {
year = Integer.parseInt(yearText);
} catch (NumberFormatException ex) {
yearField.requestFocus();
throw new IllegalArgumentException("Year must be a whole number (e.g. 2005).");
}
int currentYear = Year.now().getValue();
if (year < LibraryItem.MIN_YEAR || year > currentYear) {
yearField.requestFocus();
throw new IllegalArgumentException(
"Year must be between " + LibraryItem.MIN_YEAR + " and " + currentYear + ".");
}

if (isMagazineSelected()) {
int issue;
try {
issue = Integer.parseInt(issueField.getText().trim());
} catch (NumberFormatException ex) {
issueField.requestFocus();
throw new IllegalArgumentException("Issue number must be a whole number.");
}
if (issue <= 0) {
issueField.requestFocus();
throw new IllegalArgumentException("Issue number must be greater than 0.");
}
return new Magazine(id, title, year, issue);
} else {
String genre = (String) genreBox.getSelectedItem();
return new Book(id, title, creator, year, genre);
}
}

// loads the selected item into the form
public void fillFrom(LibraryItem item) {
typeBox.setSelectedItem(item.getType());
titleField.setText(item.getTitle());
yearField.setText(String.valueOf(item.getYear()));

if (item instanceof Book) {
Book book = (Book) item;
creatorField.setText(book.getAuthor());
genreBox.setSelectedItem(book.getGenre());
} else if (item instanceof Magazine) {
creatorField.setText("");
issueField.setText(String.valueOf(((Magazine) item).getIssueNumber()));
}
updateFieldsForType();
}


public void setTypeLocked(boolean locked) {
typeBox.setEnabled(!locked);
}

public void clear() {
typeBox.setSelectedIndex(0);
titleField.setText("");
creatorField.setText("");
yearField.setText("");
genreBox.setSelectedIndex(0);
issueField.setText("");
setTypeLocked(false);
updateFieldsForType();
titleField.requestFocus();
}
}