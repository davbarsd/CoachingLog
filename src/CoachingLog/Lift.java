package CoachingLog;

import java.util.ArrayList;

/**
 * Lead Author(s):
 *
 * @author David Barron
 *
 *         References: From my CISC 190 1RM Calculator (OneRepMax package).
 *         getLevel was added in December 2026 for the Coaching Log.
 *         levelFromCutoffs and allLifts were added in the December 14, 2026
 *         code audit, drafted by Claude (Anthropic) and reviewed by me.
 *
 *         Version/date: 2.0, December 14, 2026
 *
 *         Responsibilities of class: Represents one barbell lift: its name,
 *         its estimated one-rep max (Epley formula), its working-weight table,
 *         and its strength level. Each subclass supplies its own level cutoffs.
 */
// LO 4: Lift is an abstract class. A Bench, Squat and Deadlift each is-a Lift.
public abstract class Lift {

	/**
	 * Percentages of the one-rep max used for the working-weight table, from
	 * 50% up to 100%.
	 */
	// LO 2: One-dimensional array. static and final, so every lift shares one
	// copy that can't change.
	public static final double[] PERCENTAGES = { 50.0, 55.0, 60.0, 65.0, 70.0, 75.0, 80.0, 85.0, 90.0, 95.0, 100.0 };

	// LO 1: Encapsulation: each lift's name ("Bench Press", "Back Squat" or
	// "Deadlift") is private, and other classes read it with getName()
	private String name;

	/**
	 * Sets the lift's name. Each subclass calls this with super(name).
	 *
	 * @param name the name of the lift
	 */
	public Lift(String name) {
		this.name = name;
	}

	/**
	 * Calculates the estimated one-rep max with the Epley formula:
	 * 1RM = weight * (1 + reps / 30).
	 *
	 * @param weight the weight lifted in pounds
	 * @param reps   the number of reps performed
	 * @return the estimated one-rep max in pounds
	 */
	public double calculate1RM(double weight, int reps) {
		// return the formula result
		return weight * (1 + reps / 30.0);
	}

	/**
	 * Compares a one-rep max to the client's bodyweight and returns a string
	 * indicating the strength level.
	 *
	 * @param oneRM      the estimated one-rep max in pounds
	 * @param bodyWeight the athlete's bodyweight in pounds
	 * @param table      "M" for Men, "W" for Women
	 * @return "Novice", "Intermediate", or "Elite" based on the comparison
	 */
	// LO 4: Abstract method: every Lift subclass must override it with its own
	// cutoffs
	public abstract String getLevel(double oneRM, double bodyWeight, String table);

	/**
	 * Turns a bodyweight ratio into a strength level, using the two cutoffs a
	 * subclass passes in. Bench, Squat and Deadlift each call this from their
	 * own getLevel.
	 *
	 * @param ratio        the one-rep max divided by bodyweight
	 * @param intermediate the lowest ratio that counts as Intermediate
	 * @param elite        the lowest ratio that counts as Elite
	 * @return "Novice", "Intermediate", or "Elite"
	 */
	// LO 4: protected: the subclasses use it, but it isn't one of Lift's public
	// methods. The shared check lives once in the parent instead of three
	// times in the children.
	protected String levelFromCutoffs(double ratio, double intermediate, double elite) {
		if (ratio >= elite) {
			return "Elite";
		} else if (ratio >= intermediate) {
			return "Intermediate";
		} else {
			return "Novice";
		}
	}

	/**
	 * Returns the name of the lift.
	 *
	 * @return name of the lift
	 */
	public String getName() {
		// return the name field
		return name;
	}

	/**
	 * Builds the working-weight table for the GUI: one line per percentage,
	 * from 95% down to 50% of the one-rep max (100% is skipped).
	 *
	 * @param oneRM the estimated one-rep max in pounds
	 * @return the table as text, one percentage per line
	 */
	// LO 2: Loops through the array backward, from 95% down to 50%
	public String getPercentageTable(double oneRM) {
		String result = "";
		for (int i = PERCENTAGES.length - 2; i >= 0; i--) {
			double weight = oneRM * (PERCENTAGES[i] / 100.0);
			// got help from Claude to restrict output to two decimal places
			result += PERCENTAGES[i] + "% - " + String.format("%.2f", weight) + " lbs\n";
		}
		return result;
	}

	/**
	 * Builds a new list holding one of each lift, in the order the screens
	 * show them: Bench Press, Back Squat, Deadlift. Every list of the three
	 * lifts in the program comes from here, so the list is built in only one
	 * place.
	 *
	 * @return a new list with one Bench, one Squat and one Deadlift
	 */
	// LO 5: Strongly typed list of Lift objects
	// LO 4: The list's type is Lift, but each object in it is a Bench, Squat
	// or Deadlift
	public static ArrayList<Lift> allLifts() {
		ArrayList<Lift> lifts = new ArrayList<Lift>();
		lifts.add(new Bench());
		lifts.add(new Squat());
		lifts.add(new Deadlift());
		return lifts;
	}
}
