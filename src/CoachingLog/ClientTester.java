package CoachingLog;

/**
 * Lead Author(s):
 *
 * @author David Barron
 *
 *         References: First draft by Claude (Anthropic) from my UML; reviewed
 *         and edited by me. Follows the pattern of my LoggedSetTester and
 *         LiftSessionTester classes.
 *         https://claude.ai/share/6ec6572d-2c8f-4366-8e0a-c1eefae6c0cc
 *
 *         Version/date: 1.1, December 14, 2026
 *
 *         Responsibilities of class: Tests Client with invalid entries and
 *         with a client who has two bench sessions and one squat session,
 *         printing the session count, best 1RM, level, and previous session.
 */

public class ClientTester {
    /**
     * Tries three bad clients, then builds a good one with three sessions and
     * prints what Client reports about them.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        // LO 7: each bad entry is in its own try/catch, so it prints a
        // message instead of crashing the program.

        // Bad name: blank
        try {
            Client client1 = new Client("", 200, "M");
            System.out.println("Created: " + client1.getName());
        } catch (InvalidEntryException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // Bad bodyweight: 0 lb
        try {
            Client client2 = new Client("Marcus", 0, "M");
            System.out.println("Created: " + client2.getName());
        } catch (InvalidEntryException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // Bad table: lowercase "m"
        try {
            Client client3 = new Client("Marcus", 200, "m");
            System.out.println("Created: " + client3.getName());
        } catch (InvalidEntryException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // Good client with two bench sessions and one squat session
        try {
            Client marcus = new Client("Marcus", 200, "M");

            // LO 4: a Bench is-a Lift
            LiftSession bench1 = new LiftSession(new Bench(), "2026-12-01");
            bench1.addSet(new LoggedSet(5, 5, 185.0));
            bench1.addSet(new LoggedSet(3, 3, 195.0));
            marcus.addSession(bench1);

            // LO 4: a Squat is-a Lift
            LiftSession squat1 = new LiftSession(new Squat(), "2026-12-02");
            squat1.addSet(new LoggedSet(5, 5, 270.0));
            marcus.addSession(squat1);

            LiftSession bench2 = new LiftSession(new Bench(), "2026-12-04");
            bench2.addSet(new LoggedSet(5, 5, 195.0));
            bench2.addSet(new LoggedSet(4, 4, 210.0));
            marcus.addSession(bench2);

            // A new Bench object each time, like the GUI will pass in
            System.out.println("Bench sessions: " + marcus.getSessionsFor(new Bench()).size());
            System.out.println("Best bench 1RM: " + marcus.getBest1RM(new Bench()));
            System.out.println("Bench level: " + marcus.getLevel(new Bench()));
            System.out.println("Best squat 1RM: " + marcus.getBest1RM(new Squat()));
            System.out.println("Previous bench: " + marcus.getPreviousSession(new Bench()).getDate());

            // No deadlift sessions yet, so getPreviousSession returns null
            LiftSession lastDeadlift = marcus.getPreviousSession(new Deadlift());
            if (lastDeadlift == null) {
                System.out.println("Previous deadlift: none yet");
            }
        } catch (InvalidEntryException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}