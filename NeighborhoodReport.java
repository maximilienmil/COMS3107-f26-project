package restaurant.common;

import java.util.List;

public class NeighborhoodReport{
    private final int restaurantCount;
    private final double averageRating;
    private final double averageInspectionScore;
    private final double averagePriceLevel;
    private final List<String> mostCommonCuisines;

    public NeighborhoodReport(int restaurantCount, double averageRating, double averageInspectionScore, double averagePriceLevel, List<String> mostCommonCuisines) {
        this.restaurantCount = restaurantCount;
        this.averageRating = averageRating;
        this.averageInspectionScore = averageInspectionScore;
        this.averagePriceLevel = averagePriceLevel;
        this.mostCommonCuisines = mostCommonCuisines;
    }

    public int restaurantCount() {
        return restaurantCount;
    }
    public double averageRating() {
        return averageRating;
    }
    public double averageInspectionScore() {
        return averageInspectionScore;
    }
    public double averagePriceLevel() {
        return averagePriceLevel;
    }
    public List<String> mostCommonCuisines() {
        return mostCommonCuisines;
    }
}
