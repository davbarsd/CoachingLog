package CoachingLog;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Lead Author(s):
 *
 * @author David Barron
 *
 *         References: Java, Java, Java (Morelli and Walde), Section 11.3.2,
 *         "Writing to a Text File," pp. 506-508, and Section 11.3, pp.
 *         512-514 (Figure 11.11, reading a text file). Starting shape for
 *         save() (imports, try-with-resources, outer loop) from Claude
 *         (Anthropic); the inner loops are mine. For load() and
 *         liftFromName(), Claude gave placeholder shapes and pointed out
 *         fixes; I typed them.
 *         https://claude.ai/share/97f121dd-ef36-4501-b505-05089a81ba85
 *         December 14, 2026 code audit (drafted by Claude, reviewed by me):
 *         writeLine(), and the loop over Lift.allLifts() in liftFromName().
 *
 *         Version/date: 1.2, December 14, 2026
 *
 *         Responsibilities of class: Saves the roster to a text file and loads
 *         it back.
 */
// LO 8: Saves and loads the roster with a text file.
public class DataStore {
    private static final String FILE_NAME = "coachinglog.txt";

    /**
     * Writes every client, session, and set to the save file, one line each.
     * Each client's sessions come right after its line, and each session's
     * sets come right after the session's line.
     *
     * @param roster the roster to save
     * @throws IOException if the file can't be written
     */
    // LO 7: try-with-resources closes the file, even if writing fails.
    public void save(ClientRoster roster) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Client client : roster.getClients()) {
                writeLine(out, client);

                // Each of this client's sessions goes right after its line
                for (LiftSession session : client.getSessions()) {
                    writeLine(out, session);

                    // Each of this session's sets goes right after its line
                    for (LoggedSet set : session.getSets()) {
                        writeLine(out, set);
                    }
                }
            }
        }
    }

    /**
     * Writes one object's line to the save file. Clients, sessions and sets
     * all come through here, because each one is-a Saveable.
     *
     * @param out  the open save file
     * @param item the client, session or set to write
     */
    // LO 4: The parameter's type is the Saveable interface, so this one
    // method takes a Client, a LiftSession or a LoggedSet, and each one's own
    // toFileLine runs (polymorphism through an interface).
    private void writeLine(PrintWriter out, Saveable item) {
        out.println(item.toFileLine());
    }

    /**
     * Reads the save file and rebuilds the roster from it. Each SESSION line
     * is added to the client read just before it, and each SET line to the
     * session read just before it.
     *
     * @return a new roster holding every client, session, and set in the file
     * @throws IOException           if the file can't be found or read
     * @throws InvalidEntryException if a line holds a bad value or an unknown
     *                               lift
     */
    // LO 7: try-with-resources closes the file, even if reading fails.
    public ClientRoster load() throws IOException, InvalidEntryException {
        ClientRoster roster = new ClientRoster();

        try (BufferedReader in = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            Client currentClient = null;
            LiftSession currentSession = null;

            while ((line = in.readLine()) != null) {
                String[] parts = line.split(",");

                if (parts[0].equals("CLIENT")) {
                    currentClient = new Client(parts[1], Double.parseDouble(parts[2]), parts[3]);
                    roster.addClient(currentClient);
                } else if (parts[0].equals("SESSION")) {
                    if (currentClient != null) {
                        currentSession = new LiftSession(liftFromName(parts[1]), parts[2]);
                        currentClient.addSession(currentSession);
                    }
                } else if (parts[0].equals("SET")) {
                    if (currentSession != null) {
                        LoggedSet set = new LoggedSet(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
                                Double.parseDouble(parts[3]));
                        currentSession.addSet(set);
                    }
                }
            }
        }
        return roster;
    }

    /**
     * Turns a lift name from the save file back into the matching Lift
     * subclass.
     *
     * @param name the lift's name, as written by getName()
     * @return a new Bench, Squat, or Deadlift
     * @throws InvalidEntryException if the name doesn't match any lift
     */
    // LO 4: Declared type is Lift, but the object returned is a Bench, Squat,
    // or Deadlift, so each one's own getLevel runs (polymorphism).
    private Lift liftFromName(String name) throws InvalidEntryException {
        // Lift.allLifts() is the one place the three lifts are listed, so a
        // name saved with getName() always finds its match here
        for (Lift lift : Lift.allLifts()) {
            if (lift.getName().equals(name)) {
                return lift;
            }
        }
        throw new InvalidEntryException("Unknown lift name: " + name);
    }
}