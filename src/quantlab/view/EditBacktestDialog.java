package quantlab.view;

import quantlab.controller.BacktestController;
import quantlab.model.BacktestResult;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.time.LocalDate;

public class EditBacktestDialog extends JDialog {
    private final BacktestController controller;
    private final BacktestResult target;
    private boolean saved = false;

    private final JTextField titleField;
    private final JTextField stockField;
    private final JComboBox<String> categoryBox;
    private final JTextField shortField;
    private final JTextField longField;
    private final JTextField capitalField;
    private final JTextField dateField;
    private final JTextField descField;

    public EditBacktestDialog(Frame owner, BacktestController controller, BacktestResult target) {
        super(owner, "Edit Backtest #" + target.getId(), true);
        this.controller = controller;
        this.target = target;

        setSize(480, 440);
        setLocationRelativeTo(owner);

        JPanel content = new JPanel();
        content.setBackground(Color.WHITE);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        titleField = field(target.getTitle());
        stockField = field(target.getStockSymbol());
        categoryBox = new JComboBox<>(controller.getCategoryNameArray());
        categoryBox.setSelectedItem(target.getCategory());
        shortField = field(String.valueOf(target.getShortPeriod()));
        longField = field(String.valueOf(target.getLongPeriod()));
        capitalField = field(String.valueOf((long) target.getInitialCapital()));
        dateField = field(target.getDate().toString());
        descField = field(target.getDescription());

        JPanel grid = new JPanel(new GridLayout(4, 2, 12, 10));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);

        grid.add(wrap("Title", titleField));
        grid.add(wrap("Stock Symbol", stockField));
        grid.add(wrap("Category", categoryBox));
        grid.add(wrap("Run Date (YYYY-MM-DD)", dateField));
        grid.add(wrap("Short average (days)", shortField));
        grid.add(wrap("Long average (days)", longField));
        grid.add(wrap("Capital (Rs)", capitalField));
        grid.add(wrap("Description", descField));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton cancelBtn = UiTheme.secondaryButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());
        JButton saveBtn = UiTheme.primaryButton("Save changes");
        saveBtn.addActionListener(e -> handleSave());
        buttons.add(cancelBtn);
        buttons.add(saveBtn);

        content.add(grid);
        content.add(Box.createVerticalStrut(20));
        content.add(buttons);
        setContentPane(content);
    }

    private JTextField field(String value) {
        JTextField tf = new JTextField(value);
        tf.setFont(UiTheme.FONT_BODY);
        tf.setBorder(UiTheme.inputBorder());
        return tf;
    }

    private JPanel wrap(String labelText, Component c) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = new JLabel(labelText);
        l.setFont(UiTheme.FONT_LABEL);
        l.setForeground(UiTheme.TEXT_MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (c instanceof JComponent jc) {
            jc.setAlignmentX(Component.LEFT_ALIGNMENT);
            jc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        }
        p.add(l);
        p.add(Box.createVerticalStrut(4));
        p.add(c);
        return p;
    }

    private void handleSave() {
        String err = controller.validateTitle(titleField.getText());
        if (err != null) { showError(err); return; }
        err = controller.validateAverages(shortField.getText(), longField.getText());
        if (err != null) { showError(err); return; }
        err = controller.validateCapital(capitalField.getText());
        if (err != null) { showError(err); return; }
        err = controller.validateDate(dateField.getText());
        if (err != null) { showError(err); return; }

        double capital = Double.parseDouble(capitalField.getText().trim().replace(",", ""));
        int shortP = Integer.parseInt(shortField.getText().trim());
        int longP = Integer.parseInt(longField.getText().trim());
        LocalDate date = LocalDate.parse(dateField.getText().trim());
        String category = categoryBox.getSelectedItem() == null ? target.getCategory() : categoryBox.getSelectedItem().toString();

        controller.updateBacktest(
                target.getId(), titleField.getText().trim(),
                stockField.getText().trim().isEmpty() ? target.getStockSymbol() : stockField.getText().trim(),
                category, descField.getText().trim(), date, capital, shortP, longP);
        saved = true;
        dispose();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    public boolean isSaved() { return saved; }
}
