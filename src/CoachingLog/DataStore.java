package CoachingLog;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Lead Author(s):
 *
 * @author David Barron
 *
 *         References: Java, Java, Java (Morelli and Walde), Section 11.3.2,
 *         "Writing to a Text File," pp. 506-508. Starting shape (imports,
 *         try-with-resources, outer loop) from Claude (Anthropic); the inner
 *         loops and the lines they write are mine.
 *
 *         Version/date: 1.0, December 11, 2026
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
                out.println(client.toFileLine());

                // Each of this client's sessions goes right after its line
                for (LiftSession session : client.getSessions()) {
                    out.println(session.toFileLine());

                    // Each of this session's sets goes right after its line
                    for (LoggedSet set : session.getSets()) {
                        out.println(set.toFileLine());
                    }
                }
            }
        }
    }
}