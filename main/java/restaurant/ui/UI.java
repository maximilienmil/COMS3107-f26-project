package restaurant.ui;

import restaurant.common.Inspection;
import restaurant.common.NeighborhoodReport;
import restaurant.processor.RestaurantProcessor;
import restaurant.common.RestaurantSummary;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

public class UI {
    private static final String NO_DATA = "No data found";
    private static final String NO_RESTAURANTS = "No restaurants found";

    private RestaurantProcessor processor;

    public UI(RestaurantProcessor rp){
        this.processor = rp;
    }


    public void doInspectionForRestaurant(Scanner scanner){
        System.out.println("Enter a restaurant name: ");
        String name = scanner.nextLine().trim();
        Optional<Inspection> inspection = Optional.empty();
        if (!name.isEmpty()) {
            inspection = processor.getInspectionForRestaurant(name);
        }
        if (inspection.isPresent()) {
            System.out.println(inspection.get());
        } else {
            System.out.println(NO_DATA);
        }
    }

    public void doRestaurantInfo(Scanner scanner){
        System.out.println("Enter a restaurant name: ");
        String name = scanner.nextLine().trim();
        Optional<RestaurantSummary> summary = Optional.empty();
        if (!name.isEmpty()) {
            summary = processor.getRestaurantInfo(name);
        }
        if (summary.isPresent()) {
            System.out.println(summary.get());
        } else {
            System.out.println(NO_DATA);
        }
    }

    public void doRestaurantsInNeighborhood(Scanner scanner){
        System.out.println("Enter a neighborhood name: ");
        String name = scanner.nextLine().trim();
        List<RestaurantSummary> list = List.of();
        if (!name.isEmpty()) {
            list = processor.getRestaurantsInNeighborhood(name);
        }
        if (list.isEmpty()) {
            System.out.println(NO_DATA);
        } else {
            list.forEach(r -> System.out.println(r));
        }
    }

    //for feature 1
    public void doNeighborhoodAndCuisine(Scanner scanner) {
        System.out.println("Enter a neighborhood name: ");
        String n = scanner.nextLine().trim();
        System.out.println("Enter a cuisine type: ");
        String c = scanner.nextLine().trim();
        List<RestaurantSummary> list = List.of();
        if (!n.isEmpty() && !c.isEmpty()) {
            list = processor.getRestaurantsByNeighborhoodAndCuisine(n, c);
        }
        if (list.isEmpty()) {
            System.out.println(NO_RESTAURANTS);
        } else {
            for (RestaurantSummary restaurant : list) {
                System.out.println(restaurant);
            }
        }
    }


    public void doRestaurantsByPriceLevel(Scanner scanner){
        System.out.println("Enter a neighborhood name: ");
        String neighborhood = scanner.nextLine().trim();

        int level = -1;
        while (level == -1) {
            System.out.println("Enter a price level (1-4): ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= 1 && value <= 4) {
                    level = value;
                } else {
                    System.out.println("Invalid selection");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid selection");
            }
        }

        List<RestaurantSummary> list = List.of();
        if (!neighborhood.isEmpty()) {
            list = processor.getRestaurantsByPriceLevel(neighborhood, level);
        }
        if (list.isEmpty()) {
            System.out.println(NO_RESTAURANTS);
        } else {
            list.forEach(r -> System.out.println(r));
        }
    }

    //for feature 2
    public void doBestByCuisine(Scanner scanner) {
        System.out.println("Enter a neighborhood name: ");
        String n = scanner.nextLine().trim();
        Map<String, List<RestaurantSummary>> best = n.isEmpty() ? Map.of() : processor.getBestRestaurantsByCuisine(n);
        if (best.isEmpty()) {
            System.out.println(NO_RESTAURANTS);
            return;
        }
        for (Map.Entry<String, List<RestaurantSummary>> e : best.entrySet()) {
            System.out.println(e.getKey() + ":");
            e.getValue().forEach(r -> System.out.println("  " + r));
        }
    }

    //for feature 3
    public void doNeighborhoodReport(Scanner scanner) {
        System.out.println("Enter a neighborhood name: ");
        String neighborhood = scanner.nextLine().trim();

        Optional<NeighborhoodReport> report = Optional.empty();
        if (!neighborhood.isEmpty()) {
            report = processor.getNeighborhoodReport(neighborhood);
        }
        if (report.isEmpty()) {
            System.out.println(NO_RESTAURANTS);
            return;
        }

        NeighborhoodReport result = report.get();
        System.out.println("Number of restaurants: " + result.restaurantCount());
        System.out.println("Average review rating: " + formatAverage(result.averageRating()));
        System.out.println("Average inspection score: " + formatAverage(result.averageInspectionScore()));
        System.out.println("Average price level: " + formatAverage(result.averagePriceLevel()));
        System.out.println("Most common cuisine(s): " + String.join(", ", result.mostCommonCuisines()));
    }

    private static String formatAverage(double value) {
        return Double.isNaN(value) ? "N/A" : String.format("%.2f", value);
    }

    //for feature 5
    public void doTopRestaurants(Scanner scanner) {
        System.out.println("Enter a neighborhood name: ");
        String neighborhood = scanner.nextLine().trim();

        Double minRating = null;
        while (minRating == null) {
            System.out.println("Enter minimum review rating (0-5.0): ");
            if (!scanner.hasNextLine()) {
                return;
            }
            try {
                String text = scanner.nextLine().trim();
                if (!text.matches("\\d+(\\.\\d+)?|\\.\\d+")) {
                    throw new NumberFormatException(text);
                }
                double value = Double.parseDouble(text);
                if (value >= 0 && value <= 5.0) {
                    minRating = value;
                } else {
                    System.out.println("Invalid selection");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid selection");
            }
        }
        String minGrade = null;
        while (minGrade == null) {
            System.out.println("Enter minimum inspection grade (A, B, or C): ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("A") || input.equals("B") || input.equals("C")) {
                minGrade = input;
            }
            else {
                System.out.println("Invalid selection");
            }
        }
        int count = 0;
        while (count < 1) {
            System.out.println("Enter number of restaurants to show: ");
            if (!scanner.hasNextLine()) {
                return;
            }
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (value >= 1) {
                    count = value;
                }
                else {
                    System.out.println("Invalid selection");
                }
            }
            catch (NumberFormatException e) {
                System.out.println("Invalid selection");
            }
        }
        List<RestaurantSummary> list = List.of();
        if (!neighborhood.isEmpty()) {
            list = processor.getTopRestaurants(neighborhood, minRating, minGrade, count);
        }
        if (list.isEmpty()) {
            System.out.println(NO_RESTAURANTS);
        }
        else {
            for (RestaurantSummary restaurant : list) {
                System.out.println(restaurant);
            }
        }
    }


    public void doRestaurantsByCuisine(Scanner scanner){
        System.out.println("Enter a cuisine type: ");
        String cuisine = scanner.nextLine().trim();
        Map<String, List<RestaurantSummary>> byNeighborhood = Map.of();
        if (!cuisine.isEmpty()) {
            byNeighborhood = processor.getRestaurantsByCuisine(cuisine);
        }
        if (byNeighborhood.isEmpty()) {
            System.out.println(NO_RESTAURANTS);
        } else {
            for (Map.Entry<String, List<RestaurantSummary>> entry : byNeighborhood.entrySet()) {
                System.out.println(entry.getKey() + ":");
                entry.getValue().forEach(r -> System.out.println("  " + r));
            }
        }
    }

    public void showMenu(){
        System.out.println("1: Show inspection for restaurant\n2: Show restaurant info\n3: Get restaurants in neighborhood"
                + "\n4: Get restaurants in neighborhood by price level\n5: Get restaurants by cuisine"
                + "\n6: Get restaurants by neighborhood and cuisine\n7: Get best restaurants by cuisine in neighborhood"
                + "\n8: Get neighborhood report\n9: Get top restaurants by inspection grade and rating\n0: Exit");
    }

    public void start() {

        Scanner scanner = new Scanner(System.in);
        while (true){
            showMenu();
            System.out.println("Hello! Please select an option: ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String option = scanner.nextLine().trim();
            if (option.equals("1")){
                doInspectionForRestaurant(scanner);
            } else if (option.equals("2")){
                doRestaurantInfo(scanner);
            } else if (option.equals("3")){
                doRestaurantsInNeighborhood(scanner);
            } else if (option.equals("4")){
                doRestaurantsByPriceLevel(scanner);
            } else if (option.equals("5")){
                doRestaurantsByCuisine(scanner);
            } else if (option.equals("6")){
                doNeighborhoodAndCuisine(scanner);
            } else if (option.equals("7")){
                doBestByCuisine(scanner);
            } else if (option.equals("8")){
                doNeighborhoodReport(scanner);
            } else if (option.equals("9")){
                doTopRestaurants(scanner);
            } else if (option.equals("0")){
                break;
            } else {
                System.out.println("Invalid selection");
            }
        }

    }
}
