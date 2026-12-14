package CoachingLog;

import java.util.ArrayList;

/**
 * Lead Author(s):
 *
 * @author David Barron
 *
 *         References: Follows the pattern of my LiftSession class.
 *         December 14, 2026 code audit (suggested by Claude (Anthropic)):
 *         getBest1RM stores each session's best in a variable instead of
 *         calculating it twice.
 *
 *         Version/date: 1.2, December 14, 2026
 *
 *         Responsibilities of class: Represents one client (name, bodyweight,
 *         and standards table) and their lift sessions, reports each lift's
 *         sessions, best 1RM, strength level, and most recent session, and
 *         turns itself into one line for the save file.
 */
// LO 4: A Client is-a Saveable (it implements Saveable).
public class Client implements Saveable {
    private String name;
    private double bodyweight;
    private String table;
    // LO 3: A Client has-many LiftSessions
    // LO 5: Strongly typed collection of LiftSession objects
    private ArrayList<LiftSession> sessions;

    /**
     * Creates a client after checking that each entry is valid.
     *
     * @param name       the client's name (cannot be blank)
     * @param bodyweight the client's bodyweight in pounds (more than 0)
     * @param table      the strength standards table: "M" for men's or "W" for
     *                   women's
     * @throws InvalidEntryException if any entry is invalid
     */
    // LO 7: throws my custom exception instead of storing a bad entry.
    public Client(String name, double bodyweight, String table) throws InvalidEntryException {
        if (name == null || name.isBlank() || bodyweight <= 0 || table == null
                || (!table.equals("M") && !table.equals("W"))) {
            throw new InvalidEntryException(
                    "Name cannot be blank, bodyweight must be more than 0, and table must be M or W.");
        }
        this.name = name;
        this.bodyweight = bodyweight;
        this.table = table;
        this.sessions = new ArrayList<LiftSession>();
    }

    /**
     * Adds a lift session to this client's history.
     *
     * @param session the session to add
     */
    public void addSession(LiftSession session) {
        this.sessions.add(session);
    }

    /**
     * Returns every session this client has logged, in the order they were
     * added.
     *
     * @return the list of all sessions
     */
    public ArrayList<LiftSession> getSessions() {
        return sessions;
    }

    /**
     * Returns the client's name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the client's bodyweight.
     *
     * @return the bodyweight in pounds
     */
    public double getBodyweight() {
        return bodyweight;
    }

    /**
     * Returns the strength standards table the coach picked for this client.
     *
     * @return "M" for men's or "W" for women's
     */
    public String getTable() {
        return table;
    }

    /**
     * Returns only the sessions for one lift. Lifts are matched by name, so a
     * new Bench object still finds the Bench sessions already stored.
     *
     * @param lift the lift to look for
     * @return the matching sessions, in the order they were added
     */
    // LO 5: Builds a strongly typed list of only the matching sessions
    public ArrayList<LiftSession> getSessionsFor(Lift lift) {
        ArrayList<LiftSession> matches = new ArrayList<LiftSession>();
        for (LiftSession session : sessions) {
            if (session.getLift().getName().equals(lift.getName())) {
                matches.add(session);
            }
        }
        return matches;
    }

    /**
     * Returns the client's best estimated 1RM for one lift, across all of
     * that lift's sessions.
     *
     * @param lift the lift to check
     * @return the best estimated 1RM in pounds, or 0.0 if there are no sessions
     */
    public double getBest1RM(Lift lift) {
        double best = 0.0;
        for (LiftSession session : getSessionsFor(lift)) {
            // Work out this session's best once, then compare and keep it
            double sessionBest = session.getBestEstimated1RM();
            if (sessionBest > best) {
                best = sessionBest;
            }
        }
        return best;
    }

    /**
     * Returns the client's strength level for one lift, using their best 1RM,
     * bodyweight, and standards table.
     *
     * @param lift the lift to check
     * @return "Novice", "Intermediate", or "Elite"
     */
    // LO 4: Polymorphism: the same getLevel call runs the passed lift's own
    // cutoffs
    public String getLevel(Lift lift) {
        return lift.getLevel(getBest1RM(lift), bodyweight, table);
    }

    /**
     * Returns the client's most recent session for one lift.
     *
     * @param lift the lift to check
     * @return the last session added for that lift, or null if there are none
     */
    public LiftSession getPreviousSession(Lift lift) {
        ArrayList<LiftSession> matches = getSessionsFor(lift);
        if (matches.isEmpty()) {
            return null;
        }
        return matches.get(matches.size() - 1);

    }

    /**
     * Turns this client into one line for the save file, in the form
     * CLIENT,name,bodyweight,table (for example, CLIENT,Maya Torres,138.0,W).
     * Their sessions are saved on their own SESSION lines.
     *
     * @return this client as one comma-separated line
     */
    @Override
    public String toFileLine() {
        return "CLIENT" + "," + name + "," + bodyweight + "," + table;
    }
}