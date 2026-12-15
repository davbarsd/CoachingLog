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
 *         https://www.strengthlog.com/deadlift-strength-standards-lb/
 *         Women's cutoffs: Arvo strength standards chart.
 *         https://arvo.guru/resources/strength-standards
 *
 *         Version/date: 2.1, December 15, 2026
 *
 *         Responsibilities of class: Represents the Deadlift and supplies its
 *         own strength level cutoffs.
 */
// LO 4: A Deadlift is-a Lift (it extends Lift).
public class Deadlift extends Lift {

	/**
	 * Creates a Deadlift. Passes its name up to Lift with super.
	 */
	public Deadlift() {
		super("Deadlift");
	}

	/**
	 * Returns the Deadlift level by comparing the one-rep max with bodyweight. Men:
	 * Intermediate at 1.7x, Elite at 2.9x. Women: Intermediate at 1.5x, Elite at
	 * 2.5x.
	 *
	 * @param oneRM      the estimated one-rep max in pounds
	 * @param bodyWeight the athlete's bodyweight in pounds
	 * @param table      "M" for the men's table or "W" for the women's table
	 * @return "Novice", "Intermediate", or "Elite"
	 */
	// LO 4: Overrides Lift's abstract getLevel with Deadlift's own cutoffs,
	// then uses the check it inherits from Lift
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
		return levelFromCutoffs(ratio, intermediate, elite);
	}
}
