package restaurant.ui;

import restaurant.common.Inspection;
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
                + "\n4: Get restaurants in neighborhood by price level\n5: Get restaurants by cuisine\n0: Exit");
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
            } else if (option.equals("0")){
                break;
            } else {
                System.out.println("Invalid selection");
            }
        }

    }
}
