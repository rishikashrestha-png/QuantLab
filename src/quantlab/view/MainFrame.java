package quantlab.view;

import quantlab.controller.BacktestController;
import quantlab.model.BacktestResult;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    public static final String SCREEN_HOME = "HOME";
    public static final String SCREEN_DASHBOARD = "DASHBOARD";
    public static final String SCREEN_NEW_BACKTEST = "NEW_BACKTEST";
    public static final String SCREEN_RESULTS = "RESULTS";
    public static final String SCREEN_RESULT_DETAILS = "RESULT_DETAILS";
    public static final String SCREEN_CATEGORIES = "CATEGORIES";

    private final CardLayout cardLayout;
    private final JPanel contentPanel;
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private final HomePanel homePanel;
    private final DashboardPanel dashboardPanel;
    private final NewBacktestPanel newBacktestPanel;
    private final ResultsPanel resultsPanel;
    private final ResultDetailsPanel resultDetailsPanel;
    private final CategoriesPanel categoriesPanel;

    public MainFrame(BacktestController controller) {
        setTitle("QuantLab · Milestone 1");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 620);
        setMinimumSize(new Dimension(860, 540));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel();
        sidebar.setBackground(UiTheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(180, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));

        addNavButton(sidebar, "Home", SCREEN_HOME);
        addNavButton(sidebar, "Dashboard", SCREEN_DASHBOARD);
        addNavButton(sidebar, "New Backtest", SCREEN_NEW_BACKTEST);
        addNavButton(sidebar, "Results", SCREEN_RESULTS);
        addNavButton(sidebar, "Categories", SCREEN_CATEGORIES);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UiTheme.CONTENT_BG);

        homePanel = new HomePanel(controller, this);
        dashboardPanel = new DashboardPanel(controller);
        newBacktestPanel = new NewBacktestPanel(controller, this);
        resultsPanel = new ResultsPanel(controller, this);
        resultDetailsPanel = new ResultDetailsPanel(this);
        categoriesPanel = new CategoriesPanel(controller, this);

        contentPanel.add(homePanel, SCREEN_HOME);
        contentPanel.add(dashboardPanel, SCREEN_DASHBOARD);
        contentPanel.add(newBacktestPanel, SCREEN_NEW_BACKTEST);
        contentPanel.add(resultsPanel, SCREEN_RESULTS);
        contentPanel.add(resultDetailsPanel, SCREEN_RESULT_DETAILS);
        contentPanel.add(categoriesPanel, SCREEN_CATEGORIES);

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        showScreen(SCREEN_DASHBOARD);
    }

    private void addNavButton(JPanel sidebar, String label, String screenKey) {
        JButton btn = new JButton(label);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(UiTheme.FONT_BODY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 16));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.addActionListener(e -> showScreen(screenKey));
        navButtons.put(screenKey, btn);
        sidebar.add(btn);
    }

    public void showScreen(String screenKey) {
        refreshAllViews();
        cardLayout.show(contentPanel, screenKey);

        String highlightKey = SCREEN_RESULT_DETAILS.equals(screenKey) ? SCREEN_RESULTS : screenKey;
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton btn = entry.getValue();
            boolean active = entry.getKey().equals(highlightKey);
            btn.setBackground(active ? UiTheme.PRIMARY_BLUE : UiTheme.SIDEBAR_BG);
            btn.setForeground(active ? Color.WHITE : UiTheme.TEXT_DARK);
            btn.setFont(active ? UiTheme.FONT_BODY_BOLD : UiTheme.FONT_BODY);
        }
    }

    public void showResultDetails(BacktestResult result) {
        resultDetailsPanel.displayResult(result);
        showScreen(SCREEN_RESULT_DETAILS);
    }

    public void refreshAllViews() {
        homePanel.refresh();
        dashboardPanel.refresh();
        newBacktestPanel.refreshCategories();
        resultsPanel.refresh();
        categoriesPanel.refresh();
    }
}