package CoachingLog;

/**
 * Lead Author(s):
 *
 * @author David Barron
 *
 *         References: From my CISC 190 1RM Calculator (OneRepMax package).
 *         getLevel was added in December 2026. In the December 14, 2026 code
 *         audit (drafted by Claude (Anthropic), reviewed by me), its shared
 *         if-else moved up to Lift's levelFromCutoffs.
 *         Men's cutoffs: suggested by Claude (Anthropic) from StrengthLog's
 *         lifting-app data, reviewed by me.
 *         https://www.strengthlog.com/bench-press-strength-standards-lb/
 *         Women's cutoffs: Arvo strength standards chart.
 *         https://arvo.guru/resources/strength-standards
 *
 *         Version/date: 2.1, December 15, 2026
 *
 *         Responsibilities of class: Represents the Bench Press and supplies
 *         its own strength level cutoffs.
 */
// LO 4: A Bench is-a Lift (it extends Lift).
public class Bench extends Lift {

	/**
	 * Creates a Bench Press. Passes its name up to Lift with super.
	 */
	public Bench() {
		super("Bench Press");
	}

	/**
	 * Returns the Bench Press level by comparing the one-rep max with bodyweight.
	 * Men: Intermediate at 1.1x, Elite at 2.0x. Women: Intermediate at 0.75x, Elite
	 * at 1.5x.
	 *
	 * @param oneRM      the estimated one-rep max in pounds
	 * @param bodyWeight the athlete's bodyweight in pounds
	 * @param table      "M" for the men's table or "W" for the women's table
	 * @return "Novice", "Intermediate", or "Elite"
	 */
	// LO 4: Overrides Lift's abstract getLevel with Bench's own cutoffs, then
	// uses the check it inherits from Lift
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
		return levelFromCutoffs(ratio, intermediate, elite);
	}
}
