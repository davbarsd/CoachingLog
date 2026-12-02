package CoachingLog;

/**
 * Deadlift.java
 * 
 * Subclass of Lift representing Deadlift. Inherits calculate1RM, getName, and
 * percentage table from Lift. Sets its own display name.
 * 
 * @author David Barron
 */
// LO 9: Inheritance — extends Lift parent class.
public class Deadlift extends Lift {
	/**
	 * Constructs a Deadlift instance.
	 */
	public Deadlift() {
		super("Deadlift");
	}

	/**
	 * Returns the Deadlift level by comparing the one-rep max with bodyweight.
	 * Men: Intermediate at 1.7x, Elite at 2.9x.
	 * Women: Intermediate at 1.5x, Elite at 2.5x.
	 * 
	 * @param oneRM      the projected one-rep max in pounds
	 * @param bodyWeight the athlete's bodyweight in pounds
	 * @param table      "M" for the men's table or "W" for the women's table
	 * @return "Novice", "Intermediate", or "Elite"
	 */
	// LO 4: Overrides Lift's abstract getLevel with Deadlift's own cutoffs
	@Override
	public String getLevel(double oneRM, double bodyWeight, String table) {
		double ratio = oneRM / bodyWeight;
		double intermediate;
		double elite;
		if (table.equals("M")) {
			intermediate = 1.7;
			elite = 2.9;
		} else {
			intermediate = 1.5;
			elite = 2.5;
		}
		if (ratio >= elite) {
			return "Elite";
		} else if (ratio >= intermediate) {
			return "Intermediate";
		} else {
			return "Novice";
		}
	}

}
