package CoachingLog;

/**
 * Bench.java
 * 
 * Subclass of Lift representing Bench Press. Inherits calculate1RM, getName,
 * and percentage table from Lift. Sets its own display name.
 * 
 * @author David Barron
 */
// LO 9; Inheritance — extends Lift parent class.
public class Bench extends Lift {

	/**
	 * Constructs a Bench instance.
	 */
	public Bench() {
		super("Bench Press");
	}

	/**
	 * Returns the Bench Press level by comparing the one-rep max with bodyweight.
	 * Men: Intermediate at 1.1x, Elite at 2.0x.
	 * Women: Intermediate at 0.75x, Elite at 1.5x.
	 * 
	 * @param oneRM      the projected one-rep max in pounds
	 * @param bodyWeight the athlete's bodyweight in pounds
	 * @param table      "M" for the men's table or "W" for the women's table
	 * @return "Novice", "Intermediate", or "Elite"
	 */
	// LO 4: Overrides Lift's abstract getLevel with Bench's own cutoffs
	@Override
	public String getLevel(double oneRM, double bodyWeight, String table) {
		double ratio = oneRM / bodyWeight;
		double intermediate;
		double elite;
		if (table.equals("M")) {
			intermediate = 1.1;
			elite = 2.0;
		} else {
			intermediate = 0.75;
			elite = 1.5;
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
