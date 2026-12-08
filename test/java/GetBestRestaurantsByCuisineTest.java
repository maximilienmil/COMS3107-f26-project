import org.junit.jupiter.api.Test;
import restaurant.common.Inspection;
import restaurant.common.Rating;
import restaurant.common.RestaurantSummary;
import restaurant.common.ZipCode;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

import java.util.ArrayList;
import java.util.List;
import java.util.SortedMap;

import static org.junit.jupiter.api.Assertions.*;

class GetBestRestaurantsByCuisineTest {

    private static Rating createRating(String name, String zip, String cuisine, String rating, String priceLevel) {
        return new Rating(name, zip, cuisine, rating, priceLevel);
    }

    private static RestaurantProcessor createProcessor(List<Rating> ratings, List<Inspection> inspections) {
        return new RestaurantProcessor(
                new RatingReader("unused.csv") {
                    @Override
                    public List<Rating> readRatings() { return ratings; }
                },
                new InspectionReader("unused.csv") {
                    @Override
                    public List<Inspection> readInspections() { return inspections; }
                },
                new ZipCodeReader("unused.csv") {
                    @Override
                    public List<ZipCode> readZipCodes() {
                        return List.of(new ZipCode("Manhattan", "Harlem", "10027"),
                                new ZipCode("Manhattan", "Chelsea", "10001"));
                    }
                });
    }

    private static List<String> namesOf(List<RestaurantSummary> summaries) {
        return summaries.stream().map(summary -> summary.restaurant).toList();
    }

    private final RestaurantProcessor restaurantProcessor = createProcessor(List.of(
            createRating("P1", "10027", "Pizza", "4.0", "2"),
            createRating("P2", "10027", "Pizza", "4.5", "2"),
            createRating("P3", "10027", "Pizza", "4.5", "2"),
            createRating("T1", "10027", "Thai", "3.0", "2"),
            createRating("UNRATED", "10027", "Cafe", "n/a", "2"),
            createRating("NULLRATE", "10027", "Cafe", null, "2"),
            createRating("NOCUISINE", "10027", null, "5.0", "2"),
            createRating("OTHER", "10001", "Pizza", "5.0", "2")), List.of());

    @Test
    void returnsHighestRatedPerCuisine_includingTies() {
        SortedMap<String, List<RestaurantSummary>> result = restaurantProcessor.getBestRestaurantsByCuisine("Harlem");
        assertEquals(List.of("Pizza", "Thai"), new ArrayList<>(result.keySet()));
        assertEquals(List.of("P2", "P3"), namesOf(result.get("Pizza")));
        assertEquals(List.of("T1"), namesOf(result.get("Thai")));
    }

    @Test
    void skipsCuisinesWithoutNumericRating_andMissingCuisine() {
        SortedMap<String, List<RestaurantSummary>> result = restaurantProcessor.getBestRestaurantsByCuisine("harlem");
        assertFalse(result.containsKey("Cafe"));
        assertEquals(2, result.size());
    }

    @Test
    void unknownNeighborhood_returnsEmptyMap() {
        assertTrue(restaurantProcessor.getBestRestaurantsByCuisine("Nowhere").isEmpty());
    }

    @Test
    void nullNeighborhood_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> restaurantProcessor.getBestRestaurantsByCuisine(null));
    }

    @Test
    void blankNeighborhood_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> restaurantProcessor.getBestRestaurantsByCuisine("  "));
    }
}