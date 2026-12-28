package quantlab.view;

import quantlab.controller.BacktestController;
import quantlab.model.Category;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;

public class CategoriesPanel extends JPanel {
    private final BacktestController controller;
    private final MainFrame mainFrame;
    private final JTextField newCategoryField;
    private final DefaultTableModel categoryTableModel;

    public CategoriesPanel(BacktestController controller, MainFrame mainFrame) {
        this.controller = controller;
        this.mainFrame = mainFrame;

        setBackground(UiTheme.CONTENT_BG);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JLabel title = UiTheme.heading("Categories");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel fieldLabel = new JLabel("New category");
        fieldLabel.setFont(UiTheme.FONT_LABEL);
        fieldLabel.setForeground(UiTheme.TEXT_MUTED);
        fieldLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        newCategoryField = new JTextField();
        newCategoryField.setFont(UiTheme.FONT_BODY);
        newCategoryField.setBorder(UiTheme.inputBorder());
        newCategoryField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        newCategoryField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton addButton = UiTheme.primaryButton("Add category");
        addButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        addButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        addButton.addActionListener(e -> handleAddCategory());

        categoryTableModel = new DefaultTableModel(new String[]{"Category", "Backtests"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(categoryTableModel);
        UiTheme.styleTable(table);
        table.setRowSelectionAllowed(false);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);

        add(title);
        add(Box.createVerticalStrut(16));
        add(fieldLabel);
        add(Box.createVerticalStrut(6));
        add(newCategoryField);
        add(Box.createVerticalStrut(14));
        add(addButton);
        add(Box.createVerticalStrut(20));
        add(scrollPane);

        refresh();
    }

    private void handleAddCategory() {
        String err = controller.addCategory(newCategoryField.getText());
        if (err != null) {
            JOptionPane.showMessageDialog(this, err, "Category Validation", JOptionPane.ERROR_MESSAGE);
            return;
        }
        newCategoryField.setText("");
        mainFrame.refreshAllViews();
    }

    public void refresh() {
        categoryTableModel.setRowCount(0);
        ArrayList<Category> cats = controller.getCategories();
        for (Category c : cats) {
            categoryTableModel.addRow(new Object[]{
                    c.getName(),
                    controller.countBacktestsInCategory(c.getName())
            });
        }
    }
}