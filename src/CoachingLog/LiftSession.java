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
 *         Version/date: 1.1, December 11, 2026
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
    // LO 3: A LiftSession has-many loggedSets
    // LO 5: Strongly typed collection of LoggedSet objects
    private ArrayList<LoggedSet> sets;

    public LiftSession(Lift lift, String date) throws InvalidEntryException {
        if (lift == null || date == null || date.isBlank()) {
            throw new InvalidEntryException("Lift and date cannot be null or empty.");
        }
        this.lift = lift;
        this.date = date;
        this.sets = new ArrayList<LoggedSet>();
    }

    public void addSet(LoggedSet set) {
        this.sets.add(set);
    }

    public ArrayList<LoggedSet> getSets() {
        return sets;
    }

    public Lift getLift() {
        return lift;
    }

    public String getDate() {
        return date;
    }

    public double getTotalVolume() {
        double total = 0.0;
        for (int i = 0; i < sets.size(); i++) {
            total += sets.get(i).getVolume();
        }
        return total;
    }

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