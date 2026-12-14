package CoachingLog;

import java.util.ArrayList;

/**
 * Lead Author(s):
 *
 * @author David Barron
 *
 *         References: Constructor validation follows my LoggedSet class. The
 *         loops follow the getPercentageTable loop in my Lift class.
 *         https://claude.ai/share/e9a430a2-380f-49f4-93da-53a4368d72c2
 * 
 *         Version/date: 1.2, December 14, 2026
 *
 *         Responsibilities of class: Represents a session of a specific lift on
 *         a specific date.
 *         Contains a list of LoggedSet objects, and methods to calculate total
 *         volume and best estimated 1RM for the session. Turns itself into
 *         one line for the save file.
 */
// LO 4: A LiftSession is-a Saveable (it implements Saveable).
public class LiftSession implements Saveable {
    // LO 3: A LiftSession has-a Lift
    private Lift lift;
    private String date;
    // LO 3: A LiftSession has-many LoggedSets
    // LO 5: Strongly typed collection of LoggedSet objects
    private ArrayList<LoggedSet> sets;

    /**
     * Creates a session with no sets yet, after checking the lift and date.
     *
     * @param lift the lift done in this session
     * @param date the session's date, like 2026-12-01
     * @throws InvalidEntryException if the lift is missing or the date is
     *                               blank
     */
    // LO 7: throws my custom exception instead of storing a bad entry.
    public LiftSession(Lift lift, String date) throws InvalidEntryException {
        if (lift == null || date == null || date.isBlank()) {
            throw new InvalidEntryException("Lift and date cannot be null or empty.");
        }
        this.lift = lift;
        this.date = date;
        this.sets = new ArrayList<LoggedSet>();
    }

    /**
     * Adds one set to the end of this session.
     *
     * @param set the set to add
     */
    public void addSet(LoggedSet set) {
        this.sets.add(set);
    }

    /**
     * Returns every set in this session, in the order they were added.
     *
     * @return the list of sets
     */
    public ArrayList<LoggedSet> getSets() {
        return sets;
    }

    /**
     * Returns the lift done in this session.
     *
     * @return the lift (a Bench, Squat or Deadlift)
     */
    public Lift getLift() {
        return lift;
    }

    /**
     * Returns the session's date.
     *
     * @return the date, like 2026-12-01
     */
    public String getDate() {
        return date;
    }

    /**
     * Adds up the volume (actual reps times weight) of every set.
     *
     * @return the session's total volume in pounds
     */
    public double getTotalVolume() {
        double total = 0.0;
        for (int i = 0; i < sets.size(); i++) {
            total += sets.get(i).getVolume();
        }
        return total;
    }

    /**
     * Finds the highest estimated 1RM among this session's sets. Failed sets
     * (0 actual reps) are skipped.
     *
     * @return the best estimated 1RM in pounds, or 0.0 if no set counts
     */
    public double getBestEstimated1RM() {
        double best1RM = 0.0;
        for (int i = 0; i < sets.size(); i++) {
            double estimate = lift.calculate1RM(sets.get(i).getWeight(), sets.get(i).getActualReps());
            if (estimate > best1RM && sets.get(i).getActualReps() > 0) {
                best1RM = estimate;
            }
        }
        return best1RM;
    }

    /**
     * Turns this session into one line for the save file, in the form
     * SESSION,liftName,date (for example, SESSION,Bench Press,2026-12-01).
     * Its sets are saved on their own SET lines.
     *
     * @return this session as one comma-separated line
     */
    @Override
    public String toFileLine() {
        return "SESSION" + "," + lift.getName() + "," + date;
    }
}