package quantlab.controller;

import quantlab.model.BacktestResult;
import quantlab.model.Category;
import quantlab.model.PriceBar;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class BacktestController {
    private final ArrayList<BacktestResult> results = new ArrayList<>();
    private final ArrayList<PriceBar> priceBars = new ArrayList<>();
    private final HashSet<String> categoryNames = new HashSet<>();
    private final ArrayList<Category> categories = new ArrayList<>();

    private int nextId = 1;
    private String loadedStockSymbol = "NABIL";

    // TODO (Milestone 2): HashMap, Stack (undo), Queue (MA window & recent 5),
    // BST, binarySearchByTitle/Date, linearSearch, mergeSort/merge

    public BacktestController() {
        addCategory("Trend following");
        addCategory("Mean reversion");
        addCategory("Breakout");
        seedSampleBacktests();
    }

    private void seedSampleBacktests() {
        BacktestResult r1 = new BacktestResult(
                nextId++, "NABIL 5/20", "NABIL", "Trend following",
                "Moving average crossover", LocalDate.of(2026, 12, 13),
                100000, 5, 20, 10.0, 10000, 60.0, 8.0);
        r1.getTradePnls().add(6000.0);
        r1.getTradePnls().add(-2500.0);
        r1.getTradePnls().add(5000.0);
        r1.getTradePnls().add(-1500.0);
        r1.getTradePnls().add(3000.0);

        BacktestResult r2 = new BacktestResult(
                nextId++, "NABIL 10/50", "NABIL", "Trend following",
                "Slower crossover test", LocalDate.of(2026, 12, 12),
                100000, 10, 50, 4.5, 4500, 55.0, 6.5);
        r2.getTradePnls().add(3200.0);
        r2.getTradePnls().add(-1200.0);
        r2.getTradePnls().add(2500.0);

        BacktestResult r3 = new BacktestResult(
                nextId++, "Hydro test", "CHCL", "Trend following",
                "Hydropower swing check", LocalDate.of(2026, 12, 10),
                100000, 5, 20, -6.2, -6200, 40.0, 11.0);
        r3.getTradePnls().add(-3500.0);
        r3.getTradePnls().add(1800.0);
        r3.getTradePnls().add(-4500.0);

        BacktestResult r4 = new BacktestResult(
                nextId++, "Insurance trend", "NLIC", "Trend following",
                "Insurance momentum run", LocalDate.of(2026, 12, 2),
                200000, 5, 20, 14.2, 28400, 66.7, 5.2);
        r4.getTradePnls().add(14000.0);
        r4.getTradePnls().add(9000.0);
        r4.getTradePnls().add(5400.0);

        BacktestResult r5 = new BacktestResult(
                nextId++, "Slow average", "NLIC", "Trend following",
                "Long-window baseline", LocalDate.of(2026, 11, 25),
                150000, 10, 30, 2.1, 3150, 50.0, 4.8);
        r5.getTradePnls().add(4200.0);
        r5.getTradePnls().add(-1050.0);

        results.add(r1);
        results.add(r2);
        results.add(r3);
        results.add(r4);
        results.add(r5);
    }

    // --- Validation (returns error message, or null when valid) ---
    public boolean authenticate(String username, String password) {
        return username != null && !username.trim().isEmpty()
                && password != null && !password.trim().isEmpty();
    }

    public String validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            return "Title cannot be empty.";
        }
        return null;
    }

    public String validateCapital(String capitalText) {
        if (capitalText == null || capitalText.trim().isEmpty()) {
            return "Capital cannot be empty.";
        }
        try {
            double capital = Double.parseDouble(capitalText.trim().replace(",", ""));
            if (capital <= 0) {
                return "Capital must be a positive number.";
            }
            return null;
        } catch (NumberFormatException e) {
            return "Capital must be a numeric value.";
        }
    }

    public String validateDate(String dateText) {
        if (dateText == null || dateText.trim().isEmpty()) {
            return "Date cannot be empty. Use YYYY-MM-DD.";
        }
        try {
            LocalDate date = LocalDate.parse(dateText.trim());
            if (date.isAfter(LocalDate.now())) {
                return "Date cannot be in the future.";
            }
            return null;
        } catch (DateTimeParseException e) {
            return "Invalid date format. Use YYYY-MM-DD.";
        }
    }

    public String validateAverages(String shortText, String longText) {
        int s, l;
        try {
            s = Integer.parseInt(shortText.trim());
            l = Integer.parseInt(longText.trim());
        } catch (NumberFormatException | NullPointerException e) {
            return "Moving average periods must be whole numbers.";
        }
        if (s <= 0 || l <= 0) {
            return "Moving average periods must be positive.";
        }
        if (s >= l) {
            return "Short period must be smaller than long period.";
        }
        return null;
    }

    // --- CRUD on ArrayList<BacktestResult> ---
    public ArrayList<BacktestResult> getAll() {
        return new ArrayList<>(results);
    }

    public BacktestResult getById(int id) {
        for (BacktestResult r : results) {
            if (r.getId() == id) return r;
        }
        return null;
    }

    public BacktestResult addBacktest(String title, String stockSymbol, String category,
                                      String description, LocalDate date, double capital,
                                      int shortPeriod, int longPeriod, double returnPercent,
                                      double profit, double winRate, double maxDrawdown,
                                      List<Double> tradePnls) {
        BacktestResult result = new BacktestResult(
                nextId++, title.trim(), stockSymbol.trim().toUpperCase(), category,
                description == null ? "" : description.trim(), date, capital,
                shortPeriod, longPeriod, returnPercent, profit, winRate, maxDrawdown);
        result.setTradePnls(tradePnls);
        results.add(result);
        return result;
    }

    public boolean updateBacktest(int id, String title, String stockSymbol, String category,
                                  String description, LocalDate date, double capital,
                                  int shortPeriod, int longPeriod) {
        BacktestResult existing = getById(id);
        if (existing == null) return false;
        existing.setTitle(title.trim());
        existing.setStockSymbol(stockSymbol.trim().toUpperCase());
        existing.setCategory(category);
        existing.setDescription(description == null ? "" : description.trim());
        existing.setDate(date);
        existing.setInitialCapital(capital);
        existing.setShortPeriod(shortPeriod);
        existing.setLongPeriod(longPeriod);
        existing.setProfit(capital * (existing.getReturnPercent() / 100.0));
        return true;
    }

    public boolean deleteBacktest(int id) {
        for (int i = 0; i < results.size(); i++) {
            if (results.get(i).getId() == id) {
                results.remove(i);
                return true;
            }
        }
        return false;
    }

    // --- Categories using HashSet.add() duplicate check ---
    public String addCategory(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "Category name cannot be empty.";
        }
        String trimmed = name.trim();
        if (!categoryNames.add(trimmed.toLowerCase())) {
            return "Category \"" + trimmed + "\" already exists.";
        }
        categories.add(new Category(trimmed));
        return null;
    }

    public ArrayList<Category> getCategories() {
        return new ArrayList<>(categories);
    }

    public String[] getCategoryNameArray() {
        String[] names = new String[categories.size()];
        for (int i = 0; i < categories.size(); i++) {
            names[i] = categories.get(i).getName();
        }
        return names;
    }

    public int countBacktestsInCategory(String categoryName) {
        int count = 0;
        for (BacktestResult r : results) {
            if (r.getCategory() != null && r.getCategory().equalsIgnoreCase(categoryName)) {
                count++;
            }
        }
        return count;
    }

    // --- CSV File I/O (BufferedReader / BufferedWriter) ---
    public int loadPrices(File file) throws IOException {
        priceBars.clear();
        String fileName = file.getName();
        int dot = fileName.lastIndexOf('.');
        loadedStockSymbol = dot > 0 ? fileName.substring(0, dot).toUpperCase() : fileName.toUpperCase();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (firstLine && line.toLowerCase().startsWith("date")) {
                    firstLine = false;
                    continue;
                }
                firstLine = false;
                String[] parts = line.split(",");
                if (parts.length < 2) continue;
                try {
                    LocalDate date = LocalDate.parse(parts[0].trim());
                    double close = Double.parseDouble(parts[1].trim());
                    priceBars.add(new PriceBar(date, close));
                } catch (DateTimeParseException | NumberFormatException ignored) {
                }
            }
        }
        return priceBars.size();
    }

    public BacktestResult runPreviewBacktest(String title, String category, String description,
                                             double capital, int shortPeriod, int longPeriod) {
        double returnPct = 10.0;
        double winRate = 60.0;
        double maxDrawdown = 8.0;
        List<Double> tradePnls = new ArrayList<>();

        if (priceBars.size() >= longPeriod + 2) {
            double first = priceBars.get(0).getClosePrice();
            double last = priceBars.get(priceBars.size() - 1).getClosePrice();
            double rawReturn = ((last - first) / first) * 100.0;
            double factor = 1.0 - Math.min(0.4, (shortPeriod / (double) longPeriod) * 0.25);
            returnPct = Math.round(rawReturn * factor * 10.0) / 10.0;
        }
        double profit = Math.round((capital * (returnPct / 100.0)) * 100.0) / 100.0;
        tradePnls.add(Math.round(profit * 0.60 * 100.0) / 100.0);
        tradePnls.add(Math.round(profit * -0.25 * 100.0) / 100.0);
        tradePnls.add(Math.round(profit * 0.50 * 100.0) / 100.0);
        tradePnls.add(Math.round(profit * -0.15 * 100.0) / 100.0);
        tradePnls.add(Math.round(profit * 0.30 * 100.0) / 100.0);

        BacktestResult preview = new BacktestResult(
                0, title, loadedStockSymbol, category, description,
                LocalDate.now(), capital, shortPeriod, longPeriod,
                returnPct, profit, winRate, maxDrawdown);
        preview.setTradePnls(tradePnls);
        return preview;
    }

    public void saveResults(File file) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("id,title,stockSymbol,category,description,date,initialCapital,shortPeriod,longPeriod,returnPercent,profit,winRate,maxDrawdown");
            writer.newLine();
            for (BacktestResult r : results) {
                writer.write(r.toCsvRow());
                writer.newLine();
            }
        }
    }

    public int loadResults(File file) throws IOException {
        ArrayList<BacktestResult> loaded = new ArrayList<>();
        int maxId = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean header = true;
            while ((line = reader.readLine()) != null) {
                if (header && line.toLowerCase().startsWith("id,")) {
                    header = false;
                    continue;
                }
                header = false;
                if (line.trim().isEmpty()) continue;
                List<String> f = parseCsvLine(line);
                if (f.size() < 13) continue;
                int id = Integer.parseInt(f.get(0));
                BacktestResult r = new BacktestResult(
                        id, f.get(1), f.get(2), f.get(3), f.get(4),
                        LocalDate.parse(f.get(5)), Double.parseDouble(f.get(6)),
                        Integer.parseInt(f.get(7)), Integer.parseInt(f.get(8)),
                        Double.parseDouble(f.get(9)), Double.parseDouble(f.get(10)),
                        Double.parseDouble(f.get(11)), Double.parseDouble(f.get(12)));
                loaded.add(r);
                addCategory(f.get(3));
                if (id > maxId) maxId = id;
            }
        }
        results.clear();
        results.addAll(loaded);
        nextId = maxId + 1;
        return results.size();
    }

    private List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }

    // --- Summary helpers for Home & Dashboard ---
    public int getTotalRuns() { return results.size(); }

    public int getProfitableRunsCount() {
        int count = 0;
        for (BacktestResult r : results) if (r.getReturnPercent() > 0) count++;
        return count;
    }

    public double getBestReturn() {
        if (results.isEmpty()) return 0.0;
        double best = results.get(0).getReturnPercent();
        for (BacktestResult r : results) if (r.getReturnPercent() > best) best = r.getReturnPercent();
        return best;
    }

    public double getWorstReturn() {
        if (results.isEmpty()) return 0.0;
        double worst = results.get(0).getReturnPercent();
        for (BacktestResult r : results) if (r.getReturnPercent() < worst) worst = r.getReturnPercent();
        return worst;
    }

    public double getCapitalThisWeek() {
        LocalDate cutoff = LocalDate.now().minusDays(7);
        double sum = 0;
        for (BacktestResult r : results) if (!r.getDate().isBefore(cutoff)) sum += r.getInitialCapital();
        return sum;
    }

    public double getCapitalThisMonth() {
        LocalDate now = LocalDate.now();
        double sum = 0;
        for (BacktestResult r : results) {
            if (r.getDate().getYear() == now.getYear() && r.getDate().getMonth() == now.getMonth()) {
                sum += r.getInitialCapital();
            }
        }
        return sum;
    }

    public ArrayList<BacktestResult> getRecentResults(int limit) {
        ArrayList<BacktestResult> recent = new ArrayList<>();
        int start = Math.max(0, results.size() - limit);
        for (int i = results.size() - 1; i >= start; i--) {
            recent.add(results.get(i));
        }
        return recent;
    }

    public static String formatNepaliRupees(double amount) {
        long val = Math.round(Math.abs(amount));
        String sign = amount < 0 ? "-" : "";
        String s = Long.toString(val);
        if (s.length() <= 3) return sign + s;
        String lastThree = s.substring(s.length() - 3);
        String rest = s.substring(0, s.length() - 3);
        StringBuilder out = new StringBuilder();
        int count = 0;
        for (int i = rest.length() - 1; i >= 0; i--) {
            out.insert(0, rest.charAt(i));
            count++;
            if (count % 2 == 0 && i > 0) out.insert(0, ',');
        }
        return sign + out + "," + lastThree;
    }
}