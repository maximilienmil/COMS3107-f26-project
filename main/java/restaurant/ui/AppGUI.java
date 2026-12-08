package restaurant.ui;

import restaurant.common.Inspection;
import restaurant.common.NeighborhoodReport;
import restaurant.common.RestaurantSummary;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Swing GUI for the NYC restaurant app. Each feature has its own tab with input
 * fields and a Search button; results appear in the text area at the bottom.
 * All work is delegated to RestaurantProcessor, so no other class needs changing.
 */
public class AppGUI extends JFrame {
    private static final String NO_DATA = "No data found";
    private static final String NO_RESTAURANTS = "No restaurants found";
    private static final String INVALID = "Invalid selection";

    private final RestaurantProcessor processor;
    private final JTextArea output = new JTextArea();

    public AppGUI(RestaurantProcessor processor) {
        super("NYC Restaurants");
        this.processor = processor;

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Inspection", inspectionTab());
        tabs.addTab("Restaurant Info", restaurantInfoTab());
        tabs.addTab("Neighborhood", neighborhoodTab());
        tabs.addTab("Neighborhood + Cuisine", neighborhoodAndCuisineTab());
        tabs.addTab("Best by Cuisine", bestByCuisineTab());
        tabs.addTab("Neighborhood Report", neighborhoodReportTab());
        tabs.addTab("By Price Level", priceLevelTab());
        tabs.addTab("Top N", topRestaurantsTab());
        tabs.addTab("By Cuisine", cuisineTab());

        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(output);
        scroll.setBorder(BorderFactory.createTitledBorder("Results"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tabs, scroll);
        split.setResizeWeight(0.25);
        setContentPane(split);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------
    // Tabs for the original features
    // ------------------------------------------------------------------

    private JPanel inspectionTab() {
        JTextField name = new JTextField(25);
        return form(new String[]{"Restaurant name:"}, new JComponent[]{name}, () -> {
            String n = name.getText().trim();
            Optional<Inspection> result = n.isEmpty() ? Optional.empty() : processor.getInspectionForRestaurant(n);
            return result.map(Object::toString).orElse(NO_DATA);
        });
    }

    private JPanel restaurantInfoTab() {
        JTextField name = new JTextField(25);
        return form(new String[]{"Restaurant name:"}, new JComponent[]{name}, () -> {
            String n = name.getText().trim();
            Optional<RestaurantSummary> result = n.isEmpty() ? Optional.empty() : processor.getRestaurantInfo(n);
            return result.map(Object::toString).orElse(NO_DATA);
        });
    }

    private JPanel neighborhoodTab() {
        JTextField hood = new JTextField(25);
        return form(new String[]{"Neighborhood:"}, new JComponent[]{hood}, () -> {
            String n = hood.getText().trim();
            List<RestaurantSummary> list = n.isEmpty() ? List.of() : processor.getRestaurantsInNeighborhood(n);
            return list.isEmpty() ? NO_DATA : lines(list);
        });
    }

    // ------------------------------------------------------------------
    // Tabs for the Phase 2 features
    // ------------------------------------------------------------------

    /** Feature 1 */
    private JPanel neighborhoodAndCuisineTab() {
        JTextField hood = new JTextField(25);
        JTextField cuisine = new JTextField(25);
        return form(new String[]{"Neighborhood:", "Cuisine:"}, new JComponent[]{hood, cuisine}, () -> {
            String n = hood.getText().trim();
            String c = cuisine.getText().trim();
            List<RestaurantSummary> list = (n.isEmpty() || c.isEmpty())
                    ? List.of() : processor.getRestaurantsByNeighborhoodAndCuisine(n, c);
            return list.isEmpty() ? NO_RESTAURANTS : lines(list);
        });
    }

    /** Feature 2 */
    private JPanel bestByCuisineTab() {
        JTextField hood = new JTextField(25);
        return form(new String[]{"Neighborhood:"}, new JComponent[]{hood}, () -> {
            String n = hood.getText().trim();
            Map<String, List<RestaurantSummary>> best = n.isEmpty() ? Map.of() : processor.getBestRestaurantsByCuisine(n);
            return best.isEmpty() ? NO_RESTAURANTS : grouped(best);
        });
    }

    /** Feature 3 */
    private JPanel neighborhoodReportTab() {
        JTextField hood = new JTextField(25);
        return form(new String[]{"Neighborhood:"}, new JComponent[]{hood}, () -> {
            String n = hood.getText().trim();
            Optional<NeighborhoodReport> report = n.isEmpty() ? Optional.empty() : processor.getNeighborhoodReport(n);
            if (report.isEmpty()) {
                return NO_RESTAURANTS;
            }
            NeighborhoodReport r = report.get();
            return "Number of restaurants: " + r.restaurantCount()
                    + "\nAverage review rating: " + average(r.averageRating())
                    + "\nAverage inspection score: " + average(r.averageInspectionScore())
                    + "\nAverage price level: " + average(r.averagePriceLevel())
                    + "\nMost common cuisine(s): " + String.join(", ", r.mostCommonCuisines());
        });
    }

    /** Feature 4 */
    private JPanel priceLevelTab() {
        JTextField hood = new JTextField(25);
        JTextField level = new JTextField(5);
        return form(new String[]{"Neighborhood:", "Max price level (1-4):"}, new JComponent[]{hood, level}, () -> {
            Integer max = parseInt(level.getText(), 1, 4);
            if (max == null) {
                return invalid(level, "Price level");
            }
            String n = hood.getText().trim();
            List<RestaurantSummary> list = n.isEmpty() ? List.of() : processor.getRestaurantsByPriceLevel(n, max);
            return list.isEmpty() ? NO_RESTAURANTS : lines(list);
        });
    }

    /** Feature 5 */
    private JPanel topRestaurantsTab() {
        JTextField hood = new JTextField(25);
        JTextField rating = new JTextField(5);
        JTextField grade = new JTextField(5);
        JTextField count = new JTextField(5);
        return form(new String[]{"Neighborhood:", "Min review rating (0-5.0):", "Min inspection grade (A, B, C):",
                        "Number of restaurants:"},
                new JComponent[]{hood, rating, grade, count}, () -> {
                    Double minRating = parseDouble(rating.getText(), 0, 5.0);
                    if (minRating == null) {
                        return invalid(rating, "Review rating");
                    }
                    String g = grade.getText().trim().toUpperCase();
                    if (!(g.equals("A") || g.equals("B") || g.equals("C"))) {
                        return invalid(grade, "Inspection grade");
                    }
                    Integer n = parseInt(count.getText(), 1, Integer.MAX_VALUE);
                    if (n == null) {
                        return invalid(count, "Number of restaurants");
                    }
                    String h = hood.getText().trim();
                    List<RestaurantSummary> list = h.isEmpty() ? List.of() : processor.getTopRestaurants(h, minRating, g, n);
                    return list.isEmpty() ? NO_RESTAURANTS : lines(list);
                });
    }

    /** Feature 6 */
    private JPanel cuisineTab() {
        JTextField cuisine = new JTextField(25);
        return form(new String[]{"Cuisine:"}, new JComponent[]{cuisine}, () -> {
            String c = cuisine.getText().trim();
            Map<String, List<RestaurantSummary>> byHood = c.isEmpty() ? Map.of() : processor.getRestaurantsByCuisine(c);
            return byHood.isEmpty() ? NO_RESTAURANTS : grouped(byHood);
        });
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /** Builds a form with one labelled field per row and a Search button that shows the action's result. */
    private JPanel form(String[] labels, JComponent[] fields, Supplier<String> action) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 6, 4, 6);
        gc.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < labels.length; i++) {
            gc.gridx = 0;
            gc.gridy = i;
            panel.add(new JLabel(labels[i]), gc);
            gc.gridx = 1;
            panel.add(fields[i], gc);
        }
        JButton search = new JButton("Search");
        search.addActionListener(e -> run(action));
        for (JComponent f : fields) {
            if (f instanceof JTextField tf) {
                tf.addActionListener(e -> run(action)); // Enter key also searches
            }
        }
        gc.gridx = 1;
        gc.gridy = labels.length;
        panel.add(search, gc);
        return panel;
    }

    private void run(Supplier<String> action) {
        try {
            output.setText(action.get());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            output.setText(INVALID + ": " + ex.getMessage());
        }
        output.setCaretPosition(0);
    }

    /** Shows "Invalid selection", focuses the bad field so the user can enter it again. */
    private String invalid(JTextField field, String what) {
        field.requestFocusInWindow();
        field.selectAll();
        return INVALID + " (" + what + "). Please enter it again.";
    }

    private static Integer parseInt(String text, int min, int max) {
        try {
            int v = Integer.parseInt(text.trim());
            return (v >= min && v <= max) ? v : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Double parseDouble(String text, double min, double max) {
        try {
            String t = text.trim();
            if (!t.matches("\\d+(\\.\\d+)?|\\.\\d+")) {
                return null;
            }
            double v = Double.parseDouble(t);
            return (v >= min && v <= max) ? v : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String average(double value) {
        return Double.isNaN(value) ? "N/A" : String.format("%.2f", value);
    }

    private static String lines(List<RestaurantSummary> list) {
        StringBuilder sb = new StringBuilder();
        for (RestaurantSummary r : list) {
            sb.append(r).append('\n');
        }
        return sb.toString();
    }

    private static String grouped(Map<String, List<RestaurantSummary>> map) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, List<RestaurantSummary>> e : map.entrySet()) {
            sb.append(e.getKey()).append(":\n");
            for (RestaurantSummary r : e.getValue()) {
                sb.append("  ").append(r).append('\n');
            }
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        RestaurantProcessor processor = new RestaurantProcessor(
                new RatingReader("ratings.csv"),
                new InspectionReader("inspections.csv"),
                new ZipCodeReader("nyc-zip-codes.csv"));
        SwingUtilities.invokeLater(() -> new AppGUI(processor).setVisible(true));
    }
}
