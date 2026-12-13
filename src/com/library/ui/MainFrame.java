package com.library.ui;

import com.library.model.LibraryItem;
import com.library.service.Library;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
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

        add(form, BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildButtonPanel(), BorderLayout.SOUTH);

        refreshTable();
    }

    private JScrollPane buildTablePanel() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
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

    /** Reloads every row of the table from the library. */
    private void refreshTable() {
        showItems(library.getAll());
    }

    private void showItems(List<LibraryItem> items) {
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
    }
}
