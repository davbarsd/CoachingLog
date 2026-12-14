package CoachingLog;

/**
 * Lead Author(s):
 *
 * @author David Barron
 *
 *         References: Follows the pattern of my LiftSessionTester class.
 *         https://claude.ai/share/68997890-cf72-4637-ab0a-2d406e39ec5c
 *
 *         Version/date: 1.1, December 14, 2026
 *
 *         Responsibilities of class: Tests getLevel by printing the strength
 *         level for cutoff cases on Bench, Squat, and Deadlift.
 */

public class LevelTester {
    /**
     * Prints the strength level for six cutoff cases.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        // LO 4: a Bench is-a Lift
        Lift bench = new Bench();
        System.out.println("Bench, M, 220 / 200: " + bench.getLevel(220, 200, "M"));
        System.out.println("Bench, W, 149 / 200: " + bench.getLevel(149, 200, "W"));
        // LO 4: a Squat is-a Lift & a Deadlift is-a Lift
        Lift squat = new Squat();
        Lift deadlift = new Deadlift();
        // LO 4: Polymorphism: the same getLevel call runs each lift's own cutoffs
        System.out.println("Bench, M, 300 / 200: " + bench.getLevel(300, 200, "M"));
        System.out.println("Squat, M, 300 / 200: " + squat.getLevel(300, 200, "M"));
        System.out.println("Deadlift, M, 300 / 200: " + deadlift.getLevel(300, 200, "M"));
        System.out.println("Bench, M, 400 / 200: " + bench.getLevel(400, 200, "M"));
    }
}
