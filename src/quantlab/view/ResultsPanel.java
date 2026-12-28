package quantlab.view;

import quantlab.controller.BacktestController;
import quantlab.model.BacktestResult;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class ResultsPanel extends JPanel {
    private final BacktestController controller;
    private final MainFrame mainFrame;
    private final DefaultTableModel tableModel;
    private final JTable resultsTable;

    public ResultsPanel(BacktestController controller, MainFrame mainFrame) {
        this.controller = controller;
        this.mainFrame = mainFrame;

        setBackground(UiTheme.CONTENT_BG);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JLabel title = UiTheme.heading("Results");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Search & Sort controls reserved for Milestone 2
        JPanel filterBar = new JPanel(new GridLayout(1, 3, 14, 0));
        filterBar.setOpaque(false);
        filterBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        filterBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JTextField searchField = new JTextField();
        searchField.setBorder(UiTheme.inputBorder());
        searchField.setFont(UiTheme.FONT_BODY);
        searchField.setEnabled(false);
        searchField.setToolTipText("Search arrives in Milestone 2");

        JComboBox<String> searchByBox = new JComboBox<>(new String[]{"Title / description / date"});
        searchByBox.setEnabled(false);

        JComboBox<String> sortByBox = new JComboBox<>(new String[]{"Return, high to low"});
        sortByBox.setEnabled(false);

        filterBar.add(wrapLabeled("Search (Milestone 2)", searchField));
        filterBar.add(wrapLabeled("Search by", searchByBox));
        filterBar.add(wrapLabeled("Sort by", sortByBox));

        tableModel = new DefaultTableModel(
                new String[]{"ID", "Title", "Category", "Capital (Rs)", "Return", "Run date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        resultsTable = new JTable(tableModel);
        UiTheme.styleTable(resultsTable);
        resultsTable.getColumnModel().getColumn(0).setPreferredWidth(45);

        JScrollPane scrollPane = new JScrollPane(resultsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionRow.setOpaque(false);
        actionRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton viewBtn = UiTheme.primaryButton("View details");
        viewBtn.addActionListener(e -> handleViewDetails());
        JButton editBtn = UiTheme.secondaryButton("Edit");
        editBtn.addActionListener(e -> handleEdit());
        JButton deleteBtn = UiTheme.secondaryButton("Delete");
        deleteBtn.addActionListener(e -> handleDelete());
        JButton undoBtn = UiTheme.secondaryButton("Undo delete");
        undoBtn.setEnabled(false);
        undoBtn.setToolTipText("Undo Delete (Stack) arrives in Milestone 2");
        JButton saveBtn = UiTheme.secondaryButton("Save CSV");
        saveBtn.addActionListener(e -> handleSaveCsv());
        JButton loadBtn = UiTheme.secondaryButton("Load CSV");
        loadBtn.addActionListener(e -> handleLoadCsv());

        actionRow.add(viewBtn);
        actionRow.add(editBtn);
        actionRow.add(deleteBtn);
        actionRow.add(undoBtn);
        actionRow.add(saveBtn);
        actionRow.add(loadBtn);

        add(title);
        add(Box.createVerticalStrut(14));
        add(filterBar);
        add(Box.createVerticalStrut(16));
        add(scrollPane);
        add(Box.createVerticalStrut(16));
        add(actionRow);

        refresh();
    }

    private JPanel wrapLabeled(String labelText, Component comp) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = new JLabel(labelText);
        l.setFont(UiTheme.FONT_LABEL);
        l.setForeground(UiTheme.TEXT_MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (comp instanceof JComponent jc) {
            jc.setAlignmentX(Component.LEFT_ALIGNMENT);
            jc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        }
        p.add(l);
        p.add(Box.createVerticalStrut(4));
        p.add(comp);
        return p;
    }

    public void refresh() {
        tableModel.setRowCount(0);
        ArrayList<BacktestResult> all = controller.getAll();
        for (BacktestResult r : all) {
            tableModel.addRow(new Object[]{
                    r.getId(), r.getTitle(), r.getCategory(),
                    BacktestController.formatNepaliRupees(r.getInitialCapital()),
                    String.format("%+.1f%%", r.getReturnPercent()),
                    r.getDate().toString()
            });
        }
    }

    private Integer getSelectedId() {
        int row = resultsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a backtest result first.");
            return null;
        }
        return (Integer) tableModel.getValueAt(row, 0);
    }

    private void handleViewDetails() {
        Integer id = getSelectedId();
        if (id == null) return;
        BacktestResult result = controller.getById(id);
        if (result != null) mainFrame.showResultDetails(result);
    }

    private void handleEdit() {
        Integer id = getSelectedId();
        if (id == null) return;
        BacktestResult existing = controller.getById(id);
        if (existing == null) return;
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        EditBacktestDialog dialog = new EditBacktestDialog(owner, controller, existing);
        dialog.setVisible(true);
        if (dialog.isSaved()) mainFrame.refreshAllViews();
    }

    private void handleDelete() {
        Integer id = getSelectedId();
        if (id == null) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this backtest?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && controller.deleteBacktest(id)) {
            mainFrame.refreshAllViews();
        }
    }

    private void handleSaveCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        chooser.setSelectedFile(new File("quantlab_results.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            controller.saveResults(chooser.getSelectedFile());
            JOptionPane.showMessageDialog(this, "Saved to " + chooser.getSelectedFile().getName());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Save failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleLoadCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            int count = controller.loadResults(chooser.getSelectedFile());
            mainFrame.refreshAllViews();
            JOptionPane.showMessageDialog(this, "Loaded " + count + " results.");
        } catch (IOException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Load failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}