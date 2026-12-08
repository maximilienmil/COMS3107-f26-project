import org.junit.jupiter.api.Test;
import restaurant.common.Inspection;
import restaurant.common.NeighborhoodReport;
import restaurant.common.Rating;
import restaurant.common.ZipCode;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GetNeighborhoodReportTest{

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

    @Test
    void computesAveragesAndMostCommonCuisine() {
        RestaurantProcessor restaurantProcessor = createProcessor(List.of(
                        createRating("P1", "10027", "Pizza", "4.0", "2"),
                        createRating("P2", "10027", "Pizza", "5.0", "4"),
                        createRating("T1", "10027", "Thai", "3.0", "1")),
                List.of(createInspection("P1", "10", "A"),
                        createInspection("P2", "20", "A"),
                        createInspection("T1", "30", "B")));

        NeighborhoodReport report = restaurantProcessor.getNeighborhoodReport("Harlem").get();

        assertEquals(3, report.restaurantCount());
        assertEquals(4.0, report.averageRating(), 1e-9);
        assertEquals(20.0, report.averageInspectionScore(), 1e-9);
        assertEquals(7.0 / 3, report.averagePriceLevel(), 1e-9);
        assertEquals(List.of("Pizza"), report.mostCommonCuisines());
    }

    @Test
    void tiedCuisines_allReturned() {
        RestaurantProcessor restaurantProcessor = createProcessor(List.of(
                createRating("T1", "10027", "Thai", "3.0", "1"),
                createRating("P1", "10027", "Pizza", "4.0", "2")), List.of());

        assertEquals(List.of("Pizza", "Thai"),
                restaurantProcessor.getNeighborhoodReport("harlem").get().mostCommonCuisines());
    }

    @Test
    void missingData_givesNaNAverages_andNoCuisine() {
        RestaurantProcessor restaurantProcessor = createProcessor(
                List.of(createRating("X", "10027", " ", "bad", null)), List.of());

        NeighborhoodReport report = restaurantProcessor.getNeighborhoodReport("Harlem").get();

        assertEquals(1, report.restaurantCount());
        assertTrue(Double.isNaN(report.averageRating()));
        assertTrue(Double.isNaN(report.averageInspectionScore()));
        assertTrue(Double.isNaN(report.averagePriceLevel()));
        assertTrue(report.mostCommonCuisines().isEmpty());
    }

    @Test
    void noRestaurants_returnsEmptyOptional() {
        RestaurantProcessor restaurantProcessor = createProcessor(List.of(), List.of());

        assertTrue(restaurantProcessor.getNeighborhoodReport("Harlem").isEmpty());
    }

    @Test
    void mixedValidAndInvalidData_averagesUseOnlyValidValues() {
        RestaurantProcessor restaurantProcessor = createProcessor(List.of(
                        createRating("P1", "10027", "Pizza", "4.0", "2"),
                        createRating("P2", "10027", "Pizza", "5.0", "4"),
                        createRating("T1", "10027", "Thai", "n/a", "1")),
                List.of(createInspection("P1", "10", "A"),
                        createInspection("P2", "abc", "A"),
                        createInspection("T1", "30", "B")));

        NeighborhoodReport report = restaurantProcessor.getNeighborhoodReport("Harlem").get();

        assertEquals(3, report.restaurantCount());
        assertEquals(9.0 / 2, report.averageRating(), 1e-9);
        assertEquals(40.0 / 2, report.averageInspectionScore(), 1e-9);
        assertEquals(7.0 / 3, report.averagePriceLevel(), 1e-9);
    }

    @Test
    void emptyNeighborhood_throwsIllegalArgumentException() {
        RestaurantProcessor restaurantProcessor = createProcessor(List.of(), List.of());

        assertThrows(IllegalArgumentException.class, () -> restaurantProcessor.getNeighborhoodReport(""));
    }

    @Test
    void nullNeighborhood_throwsIllegalArgumentException() {
        RestaurantProcessor restaurantProcessor = createProcessor(List.of(), List.of());

        assertThrows(IllegalArgumentException.class, () -> restaurantProcessor.getNeighborhoodReport(null));
    }
}