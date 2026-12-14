package CoachingLog;

/**
 * Lead Author(s):
 *
 * @author David Barron
 *
 *         References: The constructor and getters follow the pattern of my own
 *         Lift class.
 *         Validation follows Java, Java, Java, Section 10.6.
 *
 *         Version/date: 1.3, December 14, 2026
 *
 *         Responsibilities of class: Represents one performed set (target reps,
 *         actual reps, and weight), rejects invalid entries, and reports its
 *         volume (actual reps * weight) and its line for the save file.
 */
// LO 4: A LoggedSet is-a Saveable (it implements Saveable).
public class LoggedSet implements Saveable {
	private int targetReps;
	private int actualReps;
	private double weight;

	/**
	 * Creates one set after checking that each entry is valid.
	 *
	 * @param targetReps the reps planned for the set (at least 1)
	 * @param actualReps the reps the client completed (0 or more; 0 means a
	 *                   failed set)
	 * @param weight     the weight used, in pounds (cannot be negative)
	 * @throws InvalidEntryException if any entry is out of range
	 */
	// LO 7: throws my custom exception instead of storing a bad entry.
	public LoggedSet(int targetReps, int actualReps, double weight) throws InvalidEntryException {
		if (targetReps <= 0) {
			throw new InvalidEntryException("Target reps cannot be 0 or less.");
		}
		if (actualReps < 0) {
			throw new InvalidEntryException("Actual reps cannot be negative.");
		}
		if (weight < 0) {
			throw new InvalidEntryException("Weight cannot be negative.");
		}
		this.targetReps = targetReps;
		this.actualReps = actualReps;
		this.weight = weight;
	}

	/**
	 * Returns the reps planned for this set.
	 *
	 * @return the target reps
	 */
	public int getTargetReps() {
		return targetReps;
	}

	/**
	 * Returns the reps the client completed.
	 *
	 * @return the actual reps (0 means a failed set)
	 */
	public int getActualReps() {
		return actualReps;
	}

	/**
	 * Returns the weight used for this set.
	 *
	 * @return the weight in pounds
	 */
	public double getWeight() {
		return weight;
	}

	/**
	 * Returns this set's volume: actual reps times weight.
	 *
	 * @return the volume in pounds
	 */
	public double getVolume() {
		return weight * actualReps;
	}

	/**
	 * Turns this set into one line for the save file, in the form
	 * SET,targetReps,actualReps,weight (for example, SET,8,8,85.0).
	 *
	 * @return this set as one comma-separated line
	 */
	@Override
	public String toFileLine() {
		return "SET" + "," + targetReps + "," + actualReps + "," + weight;
	}
}