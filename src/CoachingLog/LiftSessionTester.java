package CoachingLog;

/**
 * Lead Author(s):
 *
 * @author David Barron
 *
 *         References: Follows the pattern of my LoggedSetTester class.
 *         try/catch from Java, Java, Java, Section 10.4.
 *         https://claude.ai/share/4c0500f2-4dd0-4d38-b66d-fcdd5a1c8a91
 *
 *         Version/date: 1.1, December 14, 2026
 *
 *         Responsibilities of class: Tests LiftSession by logging three Squat
 *         sets (one failed) and printing the total volume and best estimated
 *         1RM.
 */

public class LiftSessionTester {
	/**
	 * Logs three Squat sets and prints the session's total volume and best
	 * estimated 1RM.
	 *
	 * @param args not used
	 */
	public static void main(String[] args) {
		try {
			// LO 4: a Squat is-a Lift
			Lift lift = new Squat();
			LiftSession session = new LiftSession(lift, "2026-11-30");
			LoggedSet set1 = new LoggedSet(5, 5, 225.0);
			session.addSet(set1);
			LoggedSet set2 = new LoggedSet(5, 3, 245.0);
			session.addSet(set2);
			LoggedSet set3 = new LoggedSet(5, 0, 285.0); // Failed set
			session.addSet(set3);
			System.out.println("Total Volume: " + session.getTotalVolume());
			System.out.println("Best Est. 1RM: " + session.getBestEstimated1RM());
		} catch (InvalidEntryException e) {
			System.out.println("Error: " + e.getMessage());
		}
	}
}
