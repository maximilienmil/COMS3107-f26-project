import restaurant.common.Inspection;
import restaurant.common.Rating;
import restaurant.common.RestaurantSummary;
import restaurant.common.ZipCode;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests for RestaurantProcessor.getRestaurantsByPriceLevel (Feature 4). */
class GetRestaurantsByPriceLevelTest {

    // ------------------------------------------------------------------
    // Mock readers for the Data Management tier
    // ------------------------------------------------------------------

    private static RatingReader mockRatings(Rating... ratings) {
        return new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(ratings);
            }
        };
    }

    private static InspectionReader mockInspections(Inspection... inspections) {
        return new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Arrays.asList(inspections);
            }
        };
    }

    private static ZipCodeReader mockZipCodes(ZipCode... zipCodes) {
        return new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Arrays.asList(zipCodes);
            }
        };
    }

    private static Rating rating(String name, String zip, String price) {
        return new Rating(name, zip, "Pizza", "4.0", price);
    }

    private static RestaurantProcessor processor(Rating... ratings) {
        return new RestaurantProcessor(
                mockRatings(ratings),
                mockInspections(new Inspection("A", "MANHATTAN", "BROADWAY", "10027", "v", "N", "9", "A", "2025-01-01")),
                mockZipCodes(new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Chelsea", "10001")));
    }

    private static List<String> names(List<RestaurantSummary> list) {
        return list.stream().map(s -> s.restaurant).toList();
    }

    // ------------------------------------------------------------------
    // Test cases
    // ------------------------------------------------------------------

    @Test
    void sortedByPriceLevelDescending_thenByName() {
        RestaurantProcessor p = processor(
                rating("B", "10027", "1"),
                rating("C", "10027", "3"),
                rating("A", "10027", "3"),
                rating("D", "10027", "2"));

        List<RestaurantSummary> results = p.getRestaurantsByPriceLevel("Harlem", 4);

        assertEquals(List.of("A", "C", "D", "B"), names(results));
    }

    @Test
    void resultIncludesStreetFromInspection() {
        RestaurantProcessor p = processor(rating("A", "10027", "3"));

        List<RestaurantSummary> results = p.getRestaurantsByPriceLevel("Harlem", 4);

        assertEquals("BROADWAY", results.get(0).street);
    }

    @Test
    void excludesRestaurantsAboveMaxLevel() {
        RestaurantProcessor p = processor(
                rating("CHEAP", "10027", "1"),
                rating("MID", "10027", "2"),
                rating("PRICEY", "10027", "4"));

        assertEquals(List.of("MID", "CHEAP"), names(p.getRestaurantsByPriceLevel("Harlem", 2)));
    }

    @Test
    void excludesRestaurantsInOtherNeighborhoods() {
        RestaurantProcessor p = processor(
                rating("HERE", "10027", "1"),
                rating("THERE", "10001", "1"));

        assertEquals(List.of("HERE"), names(p.getRestaurantsByPriceLevel("Harlem", 1)));
    }

    @Test
    void neighborhoodIsCaseInsensitive() {
        RestaurantProcessor p = processor(rating("HERE", "10027", "2"));

        assertEquals(List.of("HERE"), names(p.getRestaurantsByPriceLevel("hARLEM", 3)));
    }

    @Test
    void skipsMissingOrNonNumericPriceLevels() {
        RestaurantProcessor p = processor(
                rating("NULL PRICE", "10027", null),
                rating("BAD PRICE", "10027", "$$"),
                rating("GOOD", "10027", " 2 "));

        assertEquals(List.of("GOOD"), names(p.getRestaurantsByPriceLevel("Harlem", 4)));
    }

    @Test
    void allAboveMaxLevel_returnsEmptyList() {
        RestaurantProcessor p = processor(rating("PRICEY", "10027", "4"));

        assertTrue(p.getRestaurantsByPriceLevel("Harlem", 1).isEmpty());
    }

    @Test
    void unknownNeighborhood_returnsEmptyList() {
        RestaurantProcessor p = processor(rating("PRICEY", "10027", "4"));

        assertTrue(p.getRestaurantsByPriceLevel("Nowhere", 4).isEmpty());
    }

    @Test
    void nullNeighborhood_throwsIllegalArgumentException() {
        RestaurantProcessor p = processor();

        assertThrows(IllegalArgumentException.class, () -> p.getRestaurantsByPriceLevel(null, 2));
    }

    @Test
    void emptyNeighborhood_throwsIllegalArgumentException() {
        RestaurantProcessor p = processor();

        assertThrows(IllegalArgumentException.class, () -> p.getRestaurantsByPriceLevel("", 2));
    }

    @Test
    void blankNeighborhood_throwsIllegalArgumentException() {
        RestaurantProcessor p = processor();

        assertThrows(IllegalArgumentException.class, () -> p.getRestaurantsByPriceLevel("   ", 2));
    }

    @Test
    void priceLevelZero_throwsIllegalArgumentException() {
        RestaurantProcessor p = processor();

        assertThrows(IllegalArgumentException.class, () -> p.getRestaurantsByPriceLevel("Harlem", 0));
    }

    @Test
    void priceLevelFive_throwsIllegalArgumentException() {
        RestaurantProcessor p = processor();

        assertThrows(IllegalArgumentException.class, () -> p.getRestaurantsByPriceLevel("Harlem", 5));
    }

    @Test
    void negativePriceLevel_throwsIllegalArgumentException() {
        RestaurantProcessor p = processor();

        assertThrows(IllegalArgumentException.class, () -> p.getRestaurantsByPriceLevel("Harlem", -1));
    }
}
