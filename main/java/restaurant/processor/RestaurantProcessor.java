package restaurant.processor;

import restaurant.common.Inspection;
import restaurant.common.NeighborhoodReport;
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

    /**
    helps parse numbers
     */
    static double parseNumber(String v) {
        try {
            double d = Double.parseDouble(v.trim());
            return d >= 0 ? d : -1;
        } catch (NullPointerException | NumberFormatException e) {
            return -1;
        }
    }

    //ranks by normalizedGrade
    static int gradeRank(String grade) {
        if (grade == null) {
            return 0;
        }
        String normalizedGrade = grade.trim().toUpperCase();
        if (normalizedGrade.equals("A")) {
            return 3;
        } else if (normalizedGrade.equals("B")) {
            return 2;
        } else if (normalizedGrade.equals("C")) {
            return 1;
        }
        return 0;
    }


    /**
     * Joins a rating with its inspection. Prefers an inspection with the same
     * name and zip code (chains share names); falls back to name only.
     */
    RestaurantSummary buildSummary(Rating r) {
        Optional<Inspection> inspection = Optional.empty();
        for (Inspection in : inspections) {
            if (sameText(in.restaurant, r.restaurant)) {
                if (sameText(in.zip, r.zip)) {
                    inspection = Optional.of(in);
                    break;
                }
                if (inspection.isEmpty()) {
                    inspection = Optional.of(in);
                }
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

    //Feature 1:

    public List<RestaurantSummary> getRestaurantsByNeighborhoodAndCuisine(String neighborhood, String cuisine){
        requireNonBlank(neighborhood, "Neighborhood");
        requireNonBlank(cuisine, "Cuisine");
        List<RestaurantSummary> results = new ArrayList<>();
        for (RestaurantSummary s : getRestaurantsInNeighborhood(neighborhood)){
            if (sameText(s.cuisine, cuisine)){
                results.add(s);
            }
        }
        return results;
    }


    //Feature 2
    public SortedMap<String, List<RestaurantSummary>> getBestRestaurantsByCuisine(String neighborhood){
        requireNonBlank(neighborhood, "Neighborhood");
        SortedMap<String, List<RestaurantSummary>> byCuisine = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (RestaurantSummary s : getRestaurantsInNeighborhood(neighborhood)) {
            if (s.cuisine != null && !s.cuisine.isBlank()) {
                byCuisine.computeIfAbsent(s.cuisine.trim(), k -> new ArrayList<>()).add(s);
            }
        }
        SortedMap<String, List<RestaurantSummary>> best = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Map.Entry<String, List<RestaurantSummary>> e : byCuisine.entrySet()) {
            double max = -1;
            for (RestaurantSummary s : e.getValue()) {
                max = Math.max(max, parseNumber(s.rating));
            }
            if (max < 0) {
                continue; // no numeric rating for this cuisine
            }
            List<RestaurantSummary> top = new ArrayList<>();
            for (RestaurantSummary s : e.getValue()) {
                if (parseNumber(s.rating) == max) {
                    top.add(s);
                }
            }
            best.put(e.getKey(), top);
        }
        return best;
    }

    // Feature 3
    public Optional<NeighborhoodReport> getNeighborhoodReport(String neighborhood) {
        requireNonBlank(neighborhood, "Neighborhood");
        List<RestaurantSummary> list = getRestaurantsInNeighborhood(neighborhood);
        if (list.isEmpty()) {
            return Optional.empty();
        }
        double ratingTotal = 0;
        double inspectionScoreTotal = 0;
        double priceLevelTotal = 0;
        int ratingCount = 0;
        int inspectionScoreCount = 0;
        int priceLevelCount = 0;
        Map<String, Integer> cuisineCounts = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        for (RestaurantSummary restaurant : list) {
            double rating = parseNumber(restaurant.rating);
            if (rating >= 0) {
                ratingTotal += rating;
                ratingCount++;
            }
            double inspectionScore = parseNumber(restaurant.inspectionScore);
            if (inspectionScore >= 0) {
                inspectionScoreTotal += inspectionScore;
                inspectionScoreCount++;
            }
            int priceLevel = parsePriceLevel(restaurant.priceLevel);
            if (priceLevel >= 1) {
                priceLevelTotal += priceLevel;
                priceLevelCount++;
            }
            if (restaurant.cuisine != null && !restaurant.cuisine.isBlank()) {
                cuisineCounts.merge(restaurant.cuisine.trim(), 1, Integer::sum);
            }
        }

        double averageRating = ratingCount == 0 ? Double.NaN : ratingTotal / ratingCount;
        double averageInspectionScore = inspectionScoreCount == 0 ? Double.NaN : inspectionScoreTotal / inspectionScoreCount;
        double averagePriceLevel = priceLevelCount == 0 ? Double.NaN : priceLevelTotal / priceLevelCount;

        int highestCuisineCount = 0;
        for (int count : cuisineCounts.values()) {
            if (count > highestCuisineCount) {
                highestCuisineCount = count;
            }
        }
        List<String> mostCommonCuisines = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : cuisineCounts.entrySet()) {
            if (entry.getValue() == highestCuisineCount) {
                mostCommonCuisines.add(entry.getKey());
            }
        }
        return Optional.of(new NeighborhoodReport(list.size(), averageRating, averageInspectionScore, averagePriceLevel, mostCommonCuisines));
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

    // Feature 5
    public List<RestaurantSummary> getTopRestaurants(String neighborhood, double minRating, String minGrade, int count) {
        requireNonBlank(neighborhood, "Neighborhood");
        if (!(minRating >= 0 && minRating <= 5.0)) {
            throw new IllegalArgumentException("Rating must be between 0 and 5.0.");
        }
        int minRank = gradeRank(minGrade);
        if (minRank == 0) {
            throw new IllegalArgumentException("Grade must be A, B, or C.");
        }
        if (count < 1) {
            throw new IllegalArgumentException("Count must be positive.");
        }
        List<RestaurantSummary> matches = new ArrayList<>();
        for (RestaurantSummary s : getRestaurantsInNeighborhood(neighborhood)) {
            if (parseNumber(s.rating) >= minRating && gradeRank(s.inspectionGrade) >= minRank) {
                matches.add(s);
            }
        }
        matches.sort((a, b) -> {
            int c = Double.compare(parseNumber(b.rating), parseNumber(a.rating));
            return c != 0 ? c : a.restaurant.compareToIgnoreCase(b.restaurant);
        });
        return new ArrayList<>(matches.subList(0, Math.min(count, matches.size())));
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
