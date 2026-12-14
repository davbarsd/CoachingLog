package CoachingLog;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

/**
 * Lead Author(s):
 *
 * @author David Barron
 *
 *         References: First draft by Claude (Anthropic) from my UML; reviewed
 *         and edited by me.
 *         https://claude.ai/share/97f121dd-ef36-4501-b505-05089a81ba85
 *
 *         Version/date: 1.1, December 14, 2026
 *
 *         Responsibilities of class: Tests DataStore by loading a missing
 *         file, loading a file with an unknown lift, and saving a roster then
 *         loading it back to check that nothing changed.
 */

public class DataStoreTester {
    // Same file name DataStore uses. Running this tester overwrites it.
    private static final String FILE_NAME = "coachinglog.txt";

    /**
     * Runs the three DataStore tests and prints each result. Overwrites
     * coachinglog.txt, so don't run it after saving real clients.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        DataStore store = new DataStore();

        // LO 7: No save file yet (first time the app runs). load throws an
        // IOException, and we print a message instead of crashing.
        new File(FILE_NAME).delete();
        try {
            store.load();
            System.out.println("Missing file: loaded (should not happen)");
        } catch (IOException e) {
            System.out.println("Missing file: " + e.getMessage());
        } catch (InvalidEntryException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // LO 7: A save file with a lift name load doesn't know. load throws
        // my InvalidEntryException.
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME))) {
            out.println("CLIENT,Maya Torres,138.0,W");
            out.println("SESSION,Front Squat,2026-12-01");
        } catch (IOException e) {
            System.out.println("Couldn't write the test file: " + e.getMessage());
        }
        try {
            store.load();
            System.out.println("Unknown lift: loaded (should not happen)");
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (InvalidEntryException e) {
            System.out.println("Unknown lift: " + e.getMessage());
        }

        // LO 8: Save a roster, load it back, and compare the two summaries
        try {
            ClientRoster before = buildSampleRoster();
            store.save(before);
            ClientRoster after = store.load();

            System.out.println();
            System.out.println("Before save:");
            System.out.print(describe(before));
            System.out.println("After load:");
            System.out.print(describe(after));

            if (describe(before).equals(describe(after))) {
                System.out.println("Round trip: MATCH");
            } else {
                System.out.println("Round trip: DIFFERENT");
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (InvalidEntryException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Builds three clients: Maya with a bench and a squat session, Dev with a
     * deadlift session, and Priya with no sessions yet.
     *
     * @return the sample roster
     * @throws InvalidEntryException if any sample value is rejected
     */
    private static ClientRoster buildSampleRoster() throws InvalidEntryException {
        ClientRoster roster = new ClientRoster();

        Client maya = new Client("Maya Torres", 138.0, "W");
        LiftSession bench = new LiftSession(new Bench(), "2026-12-01");
        bench.addSet(new LoggedSet(8, 8, 85.0));
        bench.addSet(new LoggedSet(8, 7, 85.0));
        maya.addSession(bench);
        LiftSession squat = new LiftSession(new Squat(), "2026-12-03");
        squat.addSet(new LoggedSet(5, 5, 155.0));
        squat.addSet(new LoggedSet(5, 5, 155.0));
        maya.addSession(squat);
        roster.addClient(maya);

        Client dev = new Client("Dev Okafor", 182.0, "M");
        LiftSession deadlift = new LiftSession(new Deadlift(), "2026-12-02");
        deadlift.addSet(new LoggedSet(5, 5, 275.0));
        deadlift.addSet(new LoggedSet(3, 3, 315.0));
        dev.addSession(deadlift);
        roster.addClient(dev);

        // A client with no sessions should still save and load
        roster.addClient(new Client("Priya Shah", 125.0, "W"));

        return roster;
    }

    /**
     * Turns a roster into text: each client, each of their sessions, and
     * their level on each lift. Two rosters that hold the same data give the
     * same text.
     *
     * @param roster the roster to describe
     * @return the summary, one item per line
     */
    private static String describe(ClientRoster roster) {
        // LO 5: Strongly typed list of the three lifts, from Lift.allLifts()
        ArrayList<Lift> lifts = Lift.allLifts();

        String summary = "";
        for (Client client : roster.getClients()) {
            summary += client.getName() + ", " + client.getBodyweight()
                    + " lb, table " + client.getTable() + "\n";

            for (LiftSession session : client.getSessions()) {
                // %.1f rounds to one decimal place
                summary += "  " + session.getDate() + " "
                        + session.getLift().getName() + ": "
                        + session.getSets().size() + " sets, volume "
                        + String.format("%.1f", session.getTotalVolume())
                        + ", best est. 1RM "
                        + String.format("%.1f", session.getBestEstimated1RM())
                        + "\n";
            }

            for (Lift lift : lifts) {
                summary += "  " + lift.getName() + " level: "
                        + client.getLevel(lift) + "\n";
            }
        }
        return summary;
    }
}