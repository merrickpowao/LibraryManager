package com.library.ui;

import com.library.model.LibraryItem;
import com.library.service.Library;
import com.library.service.LibraryFileHandler;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.KeyStroke;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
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

/**
 * The main window. All data lives in the {@link Library}; the table only shows it.
 */
public class MainFrame extends JFrame {

    private static final String[] COLUMNS = {"Title", "Author", "Year", "Genre", "Status", "ID"};
    private static final int ID_COLUMN = 5;

    private final Library library = new Library();

    private final ItemFormPanel form = new ItemFormPanel();
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return (column == 2 || column == ID_COLUMN) ? Integer.class : String.class;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JTextField searchField = new JTextField(20);
    private final JButton searchButton = new JButton("Search");
    private final JButton clearSearchButton = new JButton("Clear");
    private String activeKeyword = "";

    private final JButton addButton = new JButton("Add");
    private final JButton updateButton = new JButton("Update selected");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton borrowButton = new JButton("Borrow");
    private final JButton returnButton = new JButton("Return");

    public MainFrame() {
        super("Personal Library Manager");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(8, 8));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        setJMenuBar(buildMenuBar());
        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildButtonPanel(), BorderLayout.SOUTH);

        wireEvents();
        refreshTable();
    }

    private JMenuBar buildMenuBar() {
        JMenuItem saveItem = new JMenuItem("Save...");
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        saveItem.addActionListener(e -> saveToFile());

        JMenuItem loadItem = new JMenuItem("Load...");
        loadItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        loadItem.addActionListener(e -> loadFromFile());

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> dispose());

        JMenu fileMenu = new JMenu("File");
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenuBar menuBar = new JMenuBar();
        menuBar.add(fileMenu);
        return menuBar;
    }

    private JPanel buildTopPanel() {
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.add(new JLabel("Search title or author:"));
        searchBar.add(searchField);
        searchBar.add(searchButton);
        searchBar.add(clearSearchButton);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(searchBar, BorderLayout.SOUTH);
        return top;
    }

    private JScrollPane buildTablePanel() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true); // click a column header to sort
        // the ID lives in the model so rows can be matched to items, but it is not shown
        table.removeColumn(table.getColumnModel().getColumn(ID_COLUMN));
        return new JScrollPane(table);
    }

    private JPanel buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        panel.add(addButton);
        panel.add(updateButton);
        panel.add(deleteButton);
        panel.add(borrowButton);
        panel.add(returnButton);
        return panel;
    }

    private void wireEvents() {
        addButton.addActionListener(e -> addItem());
        updateButton.addActionListener(e -> updateSelectedItem());
        deleteButton.addActionListener(e -> deleteSelectedItem());
        borrowButton.addActionListener(e -> borrowSelectedItem());
        returnButton.addActionListener(e -> returnSelectedItem());

        searchButton.addActionListener(e -> search());
        searchField.addActionListener(e -> search());
        clearSearchButton.addActionListener(e -> clearSearch());

        // double-click shows the full details of the item
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showDetails();
                }
            }
        });

        // selecting a row copies it into the form so it can be edited
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                LibraryItem item = getSelectedItem(false);
                if (item != null) {
                    form.showItem(item);
                }
            }
        });
    }

    // ----- actions -----

    private void addItem() {
        try {
            LibraryItem item = form.buildItem(library.nextId());
            library.add(item);
            table.clearSelection();
            form.clear();
            refreshTable();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void updateSelectedItem() {
        LibraryItem selected = getSelectedItem(true);
        if (selected == null) {
            return;
        }
        try {
            library.update(form.buildItem(selected.getId()));
            refreshTable();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteSelectedItem() {
        LibraryItem selected = getSelectedItem(true);
        if (selected == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete \"" + selected.getTitle() + "\"?", "Confirm delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            library.remove(selected.getId());
            form.clear();
            refreshTable();
        }
    }

    private void borrowSelectedItem() {
        LibraryItem selected = getSelectedItem(true);
        if (selected == null) {
            return;
        }
        if (selected.isBorrowed()) {
            showError("This item is already borrowed by " + selected.getBorrower() + ".");
            return;
        }
        String name = JOptionPane.showInputDialog(this, "Borrower's name:", "Borrow",
                JOptionPane.QUESTION_MESSAGE);
        if (name == null) {
            return; // cancelled
        }
        try {
            selected.borrow(name);
            refreshTable();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void returnSelectedItem() {
        LibraryItem selected = getSelectedItem(true);
        if (selected == null) {
            return;
        }
        try {
            selected.returnItem();
            refreshTable();
        } catch (IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void search() {
        activeKeyword = searchField.getText().trim();
        refreshTable();
    }

    private void clearSearch() {
        searchField.setText("");
        activeKeyword = "";
        refreshTable();
    }

    /** Polymorphism: getDetails() is called through a LibraryItem reference. */
    private void showDetails() {
        LibraryItem selected = getSelectedItem(false);
        if (selected != null) {
            JOptionPane.showMessageDialog(this, selected.getDetails(), "Item details",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void saveToFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("library.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (file.exists() && JOptionPane.showConfirmDialog(this,
                file.getName() + " already exists. Overwrite it?", "Confirm overwrite",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            LibraryFileHandler.save(library, file);
            JOptionPane.showMessageDialog(this, "Saved " + library.size() + " item(s) to " + file.getName() + ".",
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            showError("Could not save the file: " + ex.getMessage());
        }
    }

    private void loadFromFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            List<LibraryItem> loaded = LibraryFileHandler.load(chooser.getSelectedFile());
            library.replaceAll(loaded);
            form.clear();
            clearSearch();
        } catch (IOException | IllegalArgumentException ex) {
            showError("Could not load the file: " + ex.getMessage());
        }
    }

    // ----- helpers -----

    /**
     * Returns the item for the selected row, or null when nothing is selected.
     *
     * @param warn show a message when nothing is selected
     */
    private LibraryItem getSelectedItem(boolean warn) {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            if (warn) {
                showError("Please select an item in the table first.");
            }
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = (Integer) tableModel.getValueAt(modelRow, ID_COLUMN);
        return library.getById(id);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Reloads the table from the library, applying the current search (if any). */
    private void refreshTable() {
        showItems(library.search(activeKeyword));
    }

    private void showItems(List<LibraryItem> items) {
        LibraryItem previouslySelected = getSelectedItem(false);
        tableModel.setRowCount(0);
        for (LibraryItem item : items) {
            tableModel.addRow(new Object[]{
                    item.getTitle(),
                    item.getCreator(),
                    item.getYear(),
                    item.getCategory(),
                    item.getStatus(),
                    item.getId()
            });
        }
        if (previouslySelected != null) {
            reselect(previouslySelected.getId());
        }
    }

    /** Selects the row of the given item again after the table was reloaded. */
    private void reselect(int id) {
        for (int modelRow = 0; modelRow < tableModel.getRowCount(); modelRow++) {
            if ((Integer) tableModel.getValueAt(modelRow, ID_COLUMN) == id) {
                int viewRow = table.convertRowIndexToView(modelRow);
                if (viewRow >= 0) {
                    table.setRowSelectionInterval(viewRow, viewRow);
                }
                return;
            }
        }
    }
}
