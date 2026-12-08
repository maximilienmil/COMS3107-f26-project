package restaurant.processor;

import restaurant.common.Inspection;
import restaurant.common.Rating;
import restaurant.common.RestaurantSummary;
import restaurant.common.ZipCode;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;

import java.util.*;


public class RestaurantProcessor {

    protected final List<Rating> ratings;
    protected final List<Inspection> inspections;
    protected final List<ZipCode> zipCodes;

    public RestaurantProcessor(RatingReader ratingReader,
                               InspectionReader inspectionReader,
                               ZipCodeReader zipCodeReader) {
        Objects.requireNonNull(ratingReader, "ratingReader must not be null");
        Objects.requireNonNull(inspectionReader, "inspectionReader must not be null");
        Objects.requireNonNull(zipCodeReader, "zipCodeReader must not be null");

        // Load each file once; unmodifiable so callers can't change our data.
        this.ratings = Collections.unmodifiableList(ratingReader.readRatings());
        this.inspections = Collections.unmodifiableList(inspectionReader.readInspections());
        this.zipCodes = Collections.unmodifiableList(zipCodeReader.readZipCodes());
    }



    public Optional<Inspection> getInspectionForRestaurant(String dba) {
        requireNonBlank(dba, "Restaurant name");
        for (Inspection inspection : inspections) {
            if (sameText(inspection.restaurant, dba)) {
                return Optional.of(inspection);
            }
        }
        return Optional.empty();
    }


    public List<RestaurantSummary> getRestaurantsInNeighborhood(String neighborhood) {
        requireNonBlank(neighborhood, "Neighborhood");

        Set<String> zipsInNeighborhood = new HashSet<>();
        for (ZipCode z : zipCodes) {
            // System.out.println(z.neighborhood);
            if (sameText(z.neighborhood, neighborhood)) {
                zipsInNeighborhood.add(z.zip.trim());
            }
        }

        List<RestaurantSummary> results = new ArrayList<>();
        for (Rating r : ratings) {
            if (r.zip != null && zipsInNeighborhood.contains(r.zip.trim())) {
                results.add(buildSummary(r));
            }
        }

        results.sort((a, b) -> a.restaurant.compareToIgnoreCase(b.restaurant));

//        results.sort(new Comparator<RestaurantSummary>() {
//            @Override
//            public int compare(RestaurantSummary a, RestaurantSummary b) {
//                return a.restaurant.compareToIgnoreCase(b.restaurant);
//            }
//        });
        return results;
    }

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    /** Joins a rating with its inspection (matched by restaurant name). */
    RestaurantSummary buildSummary(Rating r) {
        Optional<Inspection> inspection = Optional.empty();//findInspection(r.restaurant);
        for (Inspection in : inspections) {
            if (sameText(in.restaurant, r.restaurant)) {
                inspection = Optional.of(in);
                break;
            }
        }

        // A restaurant in ratings.csv might still be missing from inspections.csv.
        String street = inspection.map(i -> i.street).orElse("N/A");
        String grade = inspection.map(i -> i.grade).orElse("N/A");
        String score = inspection.map(i -> i.score).orElse("N/A");

        return new RestaurantSummary(
                r.restaurant, street, r.zip, r.cuisine, r.rating, r.priceLevel, grade, score);
    }

    static boolean sameText(String a, String b) {
        return a != null && b != null && a.trim().equalsIgnoreCase(b.trim());
    }

    private static void requireNonBlank(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " must not be empty.");
        }
    }

    /**
     * Feature 4: restaurants in a neighborhood whose price level is at most maxPriceLevel,
     * sorted by price level (highest first), then by name.
     */
    public List<RestaurantSummary> getRestaurantsByPriceLevel(String neighborhood, int maxPriceLevel) {
        requireNonBlank(neighborhood, "Neighborhood");
        if (maxPriceLevel < 1 || maxPriceLevel > 4) {
            throw new IllegalArgumentException("Price level must be between 1 and 4.");
        }

        List<RestaurantSummary> results = new ArrayList<>();
        for (RestaurantSummary s : getRestaurantsInNeighborhood(neighborhood)) {
            int level = parsePriceLevel(s.priceLevel);
            if (level >= 1 && level <= maxPriceLevel) {
                results.add(s);
            }
        }

        results.sort((a, b) -> {
            int byLevel = Integer.compare(parsePriceLevel(b.priceLevel), parsePriceLevel(a.priceLevel));
            return byLevel != 0 ? byLevel : a.restaurant.compareToIgnoreCase(b.restaurant);
        });
        return results;
    }

    /**
     * Feature 6: all restaurants with the given cuisine, grouped by neighborhood.
     * Neighborhoods are in alphabetical order and so are the restaurants inside each one.
     * Restaurants whose zip code is not in any known neighborhood are left out.
     */
    public SortedMap<String, List<RestaurantSummary>> getRestaurantsByCuisine(String cuisine) {
        requireNonBlank(cuisine, "Cuisine");

        Map<String, String> neighborhoodByZip = new HashMap<>();
        for (ZipCode z : zipCodes) {
            if (z.zip != null && z.neighborhood != null) {
                neighborhoodByZip.put(z.zip.trim(), z.neighborhood.trim());
            }
        }

        SortedMap<String, List<RestaurantSummary>> results = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Rating r : ratings) {
            if (sameText(r.cuisine, cuisine) && r.zip != null) {
                String neighborhood = neighborhoodByZip.get(r.zip.trim());
                if (neighborhood != null) {
                    results.computeIfAbsent(neighborhood, k -> new ArrayList<>()).add(buildSummary(r));
                }
            }
        }

        for (List<RestaurantSummary> list : results.values()) {
            list.sort((a, b) -> a.restaurant.compareToIgnoreCase(b.restaurant));
        }
        return results;
    }

    /** Returns the price level as an int, or -1 if it is missing or not a number. */
    static int parsePriceLevel(String priceLevel) {
        if (priceLevel == null) {
            return -1;
        }
        try {
            return Integer.parseInt(priceLevel.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public Optional<RestaurantSummary> getRestaurantInfo(String name) {
        requireNonBlank(name, "Restaurant name");
        for (Rating r : ratings) {
            if (sameText(r.restaurant, name)) {
                return Optional.of(buildSummary(r));
            }
        }
        return Optional.empty();
    }

}
