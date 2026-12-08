import org.junit.jupiter.api.Test;
import restaurant.common.Inspection;
import restaurant.common.Rating;
import restaurant.common.RestaurantSummary;
import restaurant.common.ZipCode;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GetRestaurantsByNeighborhoodAndCuisineTest {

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
            createRating("ZED", "10027", "Thai", "4.0", "2"),
            createRating("ALPHA", "10027", "Thai", "3.0", "2"),
            createRating("PIZZA", "10027", "Pizza", "4.0", "2"),
            createRating("FAR", "10001", "Thai", "4.0", "2")), List.of());

    @Test
    void filtersByNeighborhoodAndCuisine_sortedByName() {
        assertEquals(List.of("ALPHA", "ZED"),
                namesOf(restaurantProcessor.getRestaurantsByNeighborhoodAndCuisine("Harlem", "Thai")));
    }

    @Test
    void inputsAreCaseInsensitive() {
        assertEquals(List.of("ALPHA", "ZED"),
                namesOf(restaurantProcessor.getRestaurantsByNeighborhoodAndCuisine(" hARLEM ", "tHAI")));
    }

    @Test
    void noMatches_returnsEmptyList() {
        assertTrue(restaurantProcessor.getRestaurantsByNeighborhoodAndCuisine("Harlem", "French").isEmpty());
    }

    @Test
    void blankNeighborhood_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> restaurantProcessor.getRestaurantsByNeighborhoodAndCuisine(" ", "Thai"));
    }

    @Test
    void nullNeighborhood_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> restaurantProcessor.getRestaurantsByNeighborhoodAndCuisine(null, "Thai"));
    }

    @Test
    void emptyCuisine_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> restaurantProcessor.getRestaurantsByNeighborhoodAndCuisine("Harlem", ""));
    }

    @Test
    void nullCuisine_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> restaurantProcessor.getRestaurantsByNeighborhoodAndCuisine("Harlem", null));
    }
}