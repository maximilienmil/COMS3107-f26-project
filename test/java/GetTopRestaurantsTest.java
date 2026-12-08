// GetTopRestaurantsTest.java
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

class GetTopRestaurantsTest {

    private static Rating createRating(String name, String zip, String cuisine, String rating, String priceLevel) {
        return new Rating(name, zip, cuisine, rating, priceLevel);
    }

    private static Inspection createInspection(String name, String score, String grade) {
        return new Inspection(name, "MANHATTAN", "BROADWAY", "10027", "v", "N", score, grade, "2025-01-01");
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
                    createRating("A1", "10027", "Pizza", "4.5", "2"),
                    createRating("B1", "10027", "Pizza", "4.0", "2"),
                    createRating("C1", "10027", "Pizza", "5.0", "2"),
                    createRating("Z1", "10027", "Pizza", "5.0", "2"),
                    createRating("LOW", "10027", "Pizza", "2.0", "2"),
                    createRating("NOINSP", "10027", "Pizza", "5.0", "2"),
                    createRating("BAD", "10027", "Pizza", "n/a", "2")),
            List.of(createInspection("A1", "5", "A"),
                    createInspection("B1", "15", "B"),
                    createInspection("C1", "30", "C"),
                    createInspection("Z1", "", "Z"),
                    createInspection("LOW", "5", "A"),
                    createInspection("BAD", "5", "A")));

    @Test
    void gradeAtLeastB_excludesCZAndMissing() {
        assertEquals(List.of("A1", "B1"),
                namesOf(restaurantProcessor.getTopRestaurants("Harlem", 4.0, "B", 10)));
    }

    @Test
    void gradeAtLeastC_lowercaseInput_sortedByRatingDescending() {
        assertEquals(List.of("C1", "A1", "B1"),
                namesOf(restaurantProcessor.getTopRestaurants("harlem", 4.0, "c", 10)));
    }

    @Test
    void limitsResultsToCount() {
        assertEquals(List.of("C1", "A1"),
                namesOf(restaurantProcessor.getTopRestaurants("Harlem", 4.0, "C", 2)));
    }

    @Test
    void gradeA_onlyReturnsGradeA() {
        assertEquals(List.of("A1"),
                namesOf(restaurantProcessor.getTopRestaurants("Harlem", 4.0, "A", 5)));
    }

    @Test
    void noMatches_returnsEmptyList() {
        assertTrue(restaurantProcessor.getTopRestaurants("Harlem", 5.0, "A", 5).isEmpty());
    }

    @Test
    void negativeRating_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> restaurantProcessor.getTopRestaurants("Harlem", -0.1, "A", 1));
    }

    @Test
    void ratingAboveFive_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> restaurantProcessor.getTopRestaurants("Harlem", 5.1, "A", 1));
    }

    @Test
    void nanRating_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> restaurantProcessor.getTopRestaurants("Harlem", Double.NaN, "A", 1));
    }

    @Test
    void nullGrade_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> restaurantProcessor.getTopRestaurants("Harlem", 1, null, 1));
    }

    @Test
    void unknownGrade_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> restaurantProcessor.getTopRestaurants("Harlem", 1, "D", 1));
    }

    @Test
    void nonPositiveCount_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> restaurantProcessor.getTopRestaurants("Harlem", 1, "A", 0));
    }

    @Test
    void blankNeighborhood_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> restaurantProcessor.getTopRestaurants(" ", 1, "A", 1));
    }

    @Test
    void sameRating_sortedByName() {
        RestaurantProcessor processor = createProcessor(List.of(
                        createRating("ZETA", "10027", "Pizza", "4.0", "2"),
                        createRating("ALPHA", "10027", "Pizza", "4.0", "2")),
                List.of(createInspection("ZETA", "5", "A"),
                        createInspection("ALPHA", "5", "A")));
        assertEquals(List.of("ALPHA", "ZETA"),
                namesOf(processor.getTopRestaurants("Harlem", 4.0, "A", 10)));
    }
}
