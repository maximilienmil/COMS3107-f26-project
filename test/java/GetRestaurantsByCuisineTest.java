import restaurant.common.Inspection;
import restaurant.common.Rating;
import restaurant.common.RestaurantSummary;
import restaurant.common.ZipCode;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.SortedMap;

import static org.junit.jupiter.api.Assertions.*;

/** Tests for RestaurantProcessor.getRestaurantsByCuisine (Feature 6). */
class GetRestaurantsByCuisineTest {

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

    private static Rating rating(String name, String zip, String cuisine) {
        return new Rating(name, zip, cuisine, "4.0", "2");
    }

    private static RestaurantProcessor processor(Rating... ratings) {
        return new RestaurantProcessor(
                mockRatings(ratings),
                mockInspections(new Inspection("ZED", "MANHATTAN", "BROADWAY", "10027", "v", "N", "9", "A", "2025-01-01")),
                mockZipCodes(
                        new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Chelsea", "10001"),
                        new ZipCode("Bronx", "Central Bronx", "10453"),
                        new ZipCode("Bronx", null, "10454"),
                        new ZipCode("Bronx", "No Zip", null)));
    }

    private static List<String> names(List<RestaurantSummary> list) {
        List<String> out = new ArrayList<>();
        for (RestaurantSummary s : list) {
            out.add(s.restaurant);
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Test cases
    // ------------------------------------------------------------------

    @Test
    void groupsByNeighborhood_sortedAlphabetically() {
        RestaurantProcessor p = processor(
                rating("ZED", "10027", "Thai"),
                rating("ALPHA", "10027", "Thai"),
                rating("MID", "10001", "Thai"),
                rating("BRONX THAI", "10453", "Thai"));

        SortedMap<String, List<RestaurantSummary>> results = p.getRestaurantsByCuisine("Thai");

        assertEquals(List.of("Central Bronx", "Chelsea", "Harlem"), new ArrayList<>(results.keySet()));
        assertEquals(List.of("BRONX THAI"), names(results.get("Central Bronx")));
        assertEquals(List.of("MID"), names(results.get("Chelsea")));
        assertEquals(List.of("ALPHA", "ZED"), names(results.get("Harlem")));
        assertEquals("BROADWAY", results.get("Harlem").get(1).street);
    }

    @Test
    void excludesOtherCuisines() {
        RestaurantProcessor p = processor(
                rating("THAI PLACE", "10027", "Thai"),
                rating("PIZZA PLACE", "10027", "Pizza"));

        SortedMap<String, List<RestaurantSummary>> results = p.getRestaurantsByCuisine("Thai");

        assertEquals(1, results.size());
        assertEquals(List.of("THAI PLACE"), names(results.get("Harlem")));
    }

    @Test
    void cuisineIsCaseInsensitive() {
        RestaurantProcessor p = processor(rating("THAI PLACE", "10027", "Thai"));

        SortedMap<String, List<RestaurantSummary>> results = p.getRestaurantsByCuisine("  tHAI ");

        assertEquals(List.of("THAI PLACE"), names(results.get("Harlem")));
    }

    @Test
    void skipsRestaurantsWithMissingOrUnknownZip() {
        RestaurantProcessor p = processor(
                rating("NO ZIP", null, "Thai"),
                rating("UNKNOWN ZIP", "99999", "Thai"),
                rating("NULL HOOD ZIP", "10454", "Thai"),
                rating("KNOWN", "10027", "Thai"));

        SortedMap<String, List<RestaurantSummary>> results = p.getRestaurantsByCuisine("Thai");

        assertEquals(1, results.size());
        assertEquals(List.of("KNOWN"), names(results.get("Harlem")));
    }

    @Test
    void noMatches_returnsEmptyMap() {
        RestaurantProcessor p = processor(rating("PIZZA PLACE", "10027", "Pizza"));

        assertTrue(p.getRestaurantsByCuisine("Thai").isEmpty());
    }

    @Test
    void nullCuisine_throwsIllegalArgumentException() {
        RestaurantProcessor p = processor();

        assertThrows(IllegalArgumentException.class, () -> p.getRestaurantsByCuisine(null));
    }

    @Test
    void emptyCuisine_throwsIllegalArgumentException() {
        RestaurantProcessor p = processor();

        assertThrows(IllegalArgumentException.class, () -> p.getRestaurantsByCuisine(""));
    }

    @Test
    void blankCuisine_throwsIllegalArgumentException() {
        RestaurantProcessor p = processor();

        assertThrows(IllegalArgumentException.class, () -> p.getRestaurantsByCuisine("   "));
    }
}
