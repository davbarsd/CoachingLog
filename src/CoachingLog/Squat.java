package CoachingLog;

/**
 * Squat.java
 * 
 * Subclass of Lift representing Back Squat. Inherits calculate1RM, getName, and
 * percentage table from Lift. Sets its own display name.
 * 
 * @author David Barron
 */
// LO 9: Inheritance — extends Lift parent class.
public class Squat extends Lift {

	/**
	 * Constructs a Back Squat instance.
	 */
	public Squat() {
		super("Back Squat");
	}

	/**
	 * Returns the Squat level by comparing the one-rep max with bodyweight.
	 * Men: Intermediate at 1.4x, Elite at 2.5x.
	 * Women: Intermediate at 1.25x, Elite at 2.25x.
	 * 
	 * @param oneRM      the projected one-rep max in pounds
	 * @param bodyWeight the athlete's bodyweight in pounds
	 * @param table      "M" for the men's table or "W" for the women's table
	 * @return "Novice", "Intermediate", or "Elite"
	 */
	// LO 4: Overrides Lift's abstract getLevel with Squat's own cutoffs
	@Override
	public String getLevel(double oneRM, double bodyWeight, String table) {
		double ratio = oneRM / bodyWeight;
		double intermediate;
		double elite;
		if (table.equals("M")) {
			intermediate = 1.4;
			elite = 2.5;
		} else {
			intermediate = 1.25;
			elite = 2.25;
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
