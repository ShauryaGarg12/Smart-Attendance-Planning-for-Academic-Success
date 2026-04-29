package model;

public class AttendanceCalculator {

    private static final double TARGET_PERCENTAGE = 75.0;

    public static double calculatePercentage(int totalClasses, int attendedClasses) {
        if (totalClasses == 0) return 0.0;
        return ((double) attendedClasses / totalClasses) * 100;
    }

    public static int getRequiredClasses(int totalClasses, int attendedClasses) {
        if (calculatePercentage(totalClasses, attendedClasses) >= TARGET_PERCENTAGE) {
            return 0;
        }

        int required = (3 * totalClasses) - (4 * attendedClasses);
        return Math.max(required, 0);
    }

    public static int getClassesCanSkip(int totalClasses, int attendedClasses) {
        if (calculatePercentage(totalClasses, attendedClasses) <= TARGET_PERCENTAGE) {
            return 0;
        }

        int skippable = (int) Math.floor((4 * attendedClasses - 3 * totalClasses) / 3.0);
        return Math.max(skippable, 0);
    }

    public static int getShortfall(int totalClasses, int attendedClasses) {
        int requiredForSeventyFive = (int) Math.ceil(0.75 * totalClasses);
        int shortfall = requiredForSeventyFive - attendedClasses;

        return Math.max(shortfall, 0);
    }
}
