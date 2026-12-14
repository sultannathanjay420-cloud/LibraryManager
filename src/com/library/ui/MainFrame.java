package com.library.ui;

import com.library.model.Book;
import com.library.model.Borrowable;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import com.library.service.Library;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class MainFrame extends JFrame {
private static final String[] COLUMNS = {"ID", "Type", "Title", "Author", "Year", "Genre", "Status"};

private final Library library = new Library();
private final ItemFormPanel form = new ItemFormPanel();
private final JTextField searchField = new JTextField(20);
private final JLabel countLabel = new JLabel();

private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
@Override
public boolean isCellEditable(int row, int column) {
return false;
}

@Override
public Class<?> getColumnClass(int column) {
return (column == 0 || column == 4) ? Integer.class : String.class;
}
};
private final JTable table = new JTable(tableModel);

public MainFrame() {
setTitle("Personal Library Manager");
setSize(950, 600);
setLocationRelativeTo(null);
setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

library.loadSampleData();

setJMenuBar(createMenuBar());
setLayout(new BorderLayout(10, 10));
add(form, BorderLayout.NORTH);
add(createTablePanel(), BorderLayout.CENTER);
add(createButtonPanel(), BorderLayout.SOUTH);

refreshTable();
}

private JMenuBar createMenuBar() {
JMenuBar menuBar = new JMenuBar();
JMenu fileMenu = new JMenu("File");
fileMenu.setMnemonic(KeyEvent.VK_F);

JMenuItem saveItem = new JMenuItem("Save...");
saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
saveItem.addActionListener(e -> saveToFile());

JMenuItem loadItem = new JMenuItem("Load...");
loadItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
loadItem.addActionListener(e -> loadFromFile());

JMenuItem exitItem = new JMenuItem("Exit");
exitItem.addActionListener(e -> System.exit(0));

fileMenu.add(saveItem);
fileMenu.add(loadItem);
fileMenu.addSeparator();
fileMenu.add(exitItem);
menuBar.add(fileMenu);
return menuBar;
}

private JPanel createTablePanel() {
JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
JButton searchButton = new JButton("Search");
JButton clearSearchButton = new JButton("Clear");
searchPanel.add(new JLabel("Search (title or author):"));
searchPanel.add(searchField);
searchPanel.add(searchButton);
searchPanel.add(clearSearchButton);
searchPanel.add(countLabel);

searchButton.addActionListener(e -> doSearch());
searchField.addActionListener(e -> doSearch());
clearSearchButton.addActionListener(e -> {
searchField.setText("");
refreshTable();
});

table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
table.setAutoCreateRowSorter(true);
table.setRowHeight(22);
table.getTableHeader().setReorderingAllowed(false);
table.getColumnModel().getColumn(0).setPreferredWidth(40);
table.getColumnModel().getColumn(1).setPreferredWidth(70);
table.getColumnModel().getColumn(2).setPreferredWidth(220);
table.getColumnModel().getColumn(3).setPreferredWidth(180);
table.getColumnModel().getColumn(4).setPreferredWidth(50);
table.getColumnModel().getColumn(5).setPreferredWidth(100);
table.getColumnModel().getColumn(6).setPreferredWidth(180);

table.getSelectionModel().addListSelectionListener(e -> {
if (!e.getValueIsAdjusting()) {
LibraryItem item = getSelectedItem();
if (item != null) {
form.fillFrom(item);
form.setTypeLocked(true);
}
}
});

table.addMouseListener(new MouseAdapter() {
@Override
public void mouseClicked(MouseEvent e) {
if (e.getClickCount() == 2 && table.rowAtPoint(e.getPoint()) >= 0) {
LibraryItem item = getSelectedItem();
if (item != null) {
JOptionPane.showMessageDialog(MainFrame.this, item.getDetails(),
"Item Details", JOptionPane.INFORMATION_MESSAGE);
}
}
}
});

JPanel panel = new JPanel(new BorderLayout());
panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
panel.add(searchPanel, BorderLayout.NORTH);
panel.add(new JScrollPane(table), BorderLayout.CENTER);
return panel;
}

private JPanel createButtonPanel() {
JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

JButton addButton = new JButton("Add");
JButton updateButton = new JButton("Update");
JButton deleteButton = new JButton("Delete");
JButton borrowButton = new JButton("Borrow");
JButton returnButton = new JButton("Return");
JButton clearButton = new JButton("Clear Form");

addButton.addActionListener(e -> addItem());
updateButton.addActionListener(e -> updateItem());
deleteButton.addActionListener(e -> deleteItem());
borrowButton.addActionListener(e -> borrowItem());
returnButton.addActionListener(e -> returnItem());
clearButton.addActionListener(e -> clearForm());

panel.add(addButton);
panel.add(updateButton);
panel.add(deleteButton);
panel.add(borrowButton);
panel.add(returnButton);
panel.add(clearButton);
return panel;
}

private void refreshTable() {
tableModel.setRowCount(0);
List<LibraryItem> items = library.search(searchField.getText());
for (LibraryItem item : items) {
tableModel.addRow(new Object[]{
item.getId(),
item.getType(),
item.getTitle(),
authorOf(item),
item.getYear(),
genreOf(item),
statusOf(item)
});
}
countLabel.setText("   Showing " + items.size() + " of " + library.size() + " item(s)");
}

private String authorOf(LibraryItem item) {
return item instanceof Book ? ((Book) item).getAuthor() : "-";
}

private String genreOf(LibraryItem item) {
if (item instanceof Book) {
return ((Book) item).getGenre();
}
if (item instanceof Magazine) {
return "Issue #" + ((Magazine) item).getIssueNumber();
}
return "-";
}

private String statusOf(LibraryItem item) {
if (item instanceof Borrowable) {
Borrowable b = (Borrowable) item;
return b.isBorrowed() ? "Borrowed" : "Available";
}
return "N/A";
}

private LibraryItem getSelectedItem() {
int viewRow = table.getSelectedRow();
if (viewRow < 0) {
return null;
}
int modelRow = table.convertRowIndexToModel(viewRow);
int id = (Integer) tableModel.getValueAt(modelRow, 0);
return library.findById(id);
}

private void selectById(int id) {
for (int row = 0; row < table.getRowCount(); row++) {
int modelRow = table.convertRowIndexToModel(row);
if ((Integer) tableModel.getValueAt(modelRow, 0) == id) {
table.setRowSelectionInterval(row, row);
return;
}
}
}

private void clearForm() {
table.clearSelection();
form.clear();
}

private void addItem() {
try {
LibraryItem item = form.buildItem(library.getNextId());
library.add(item);
refreshTable();
clearForm();
JOptionPane.showMessageDialog(this, item.getType() + " added.");
} catch (IllegalArgumentException ex) {
showError(ex.getMessage());
}
}

private void updateItem() {
LibraryItem selected = getSelectedItem();
if (selected == null) {
showWarning("Please select an item in the table to edit.");
return;
}
try {
LibraryItem updated = form.buildItem(selected.getId());
if (selected.isBorrowed()) {
updated.borrow(selected.getBorrowedBy());
}
library.update(updated);
refreshTable();
clearForm();
JOptionPane.showMessageDialog(this, "Item updated.");
} catch (IllegalArgumentException | IllegalStateException ex) {
showError(ex.getMessage());
}
}

private void deleteItem() {
LibraryItem selected = getSelectedItem();
if (selected == null) {
showWarning("Please select an item in the table to delete.");
return;
}
int choice = JOptionPane.showConfirmDialog(this,
"Delete \"" + selected.getTitle() + "\"?",
"Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
if (choice == JOptionPane.YES_OPTION) {
library.remove(selected.getId());
refreshTable();
clearForm();
}
}

private void borrowItem() {
LibraryItem selected = getSelectedItem();
if (selected == null) {
showWarning("Please select an item to borrow.");
return;
}
if (!(selected instanceof Borrowable)) {
showWarning("This item cannot be borrowed.");
return;
}
Borrowable item = (Borrowable) selected;
if (item.isBorrowed()) {
showWarning("\"" + selected.getTitle() + "\" is already borrowed by " + selected.getBorrowedBy() + ".");
return;
}

String name = JOptionPane.showInputDialog(this, "Enter the borrower's name:",
"Borrow Item", JOptionPane.QUESTION_MESSAGE);
if (name == null) {
return;
}
if (name.trim().isEmpty()) {
showError("Borrower's name cannot be empty.");
return;
}
try {
item.borrow(name);
refreshTable();
selectById(selected.getId());
JOptionPane.showMessageDialog(this,
"\"" + selected.getTitle() + "\" is now borrowed by " + name.trim() + ".");
} catch (IllegalArgumentException | IllegalStateException ex) {
showError(ex.getMessage());
}
}

private void returnItem() {
LibraryItem selected = getSelectedItem();
if (selected == null) {
showWarning("Please select an item to return.");
return;
}
if (!(selected instanceof Borrowable)) {
showWarning("This item cannot be borrowed or returned.");
return;
}
Borrowable item = (Borrowable) selected;
if (!item.isBorrowed()) {
showWarning("\"" + selected.getTitle() + "\" is already available.");
return;
}
try {
item.returnItem();
refreshTable();
selectById(selected.getId());
JOptionPane.showMessageDialog(this, "\"" + selected.getTitle() + "\" has been returned.");
} catch (IllegalStateException ex) {
showError(ex.getMessage());
}
}

private void doSearch() {
refreshTable();
if (tableModel.getRowCount() == 0) {
JOptionPane.showMessageDialog(this, "No items match \"" + searchField.getText().trim() + "\".",
"Search", JOptionPane.INFORMATION_MESSAGE);
}
}

private JFileChooser createChooser() {
JFileChooser chooser = new JFileChooser(new File("."));
chooser.setFileFilter(new FileNameExtensionFilter("CSV files (*.csv)", "csv"));
return chooser;
}

private void saveToFile() {
JFileChooser chooser = createChooser();
chooser.setSelectedFile(new File("library.csv"));
if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
return;
}
File file = chooser.getSelectedFile();
if (!file.getName().toLowerCase().endsWith(".csv")) {
file = new File(file.getParentFile(), file.getName() + ".csv");
}
try {
library.saveToFile(file);
JOptionPane.showMessageDialog(this, "Saved " + library.size() + " item(s) to " + file.getName());
} catch (IOException ex) {
showError("Could not save the file:\n" + ex.getMessage());
}
}

private void loadFromFile() {
JFileChooser chooser = createChooser();
if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
return;
}
File file = chooser.getSelectedFile();
try {
library.loadFromFile(file);
searchField.setText("");
refreshTable();
clearForm();
JOptionPane.showMessageDialog(this, "Loaded " + library.size() + " item(s) from " + file.getName());
} catch (IOException ex) {
showError("Could not load the file:\n" + ex.getMessage());
}
}

private void showError(String message) {
JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
}

private void showWarning(String message) {
JOptionPane.showMessageDialog(this, message, "Notice", JOptionPane.WARNING_MESSAGE);
}
}
