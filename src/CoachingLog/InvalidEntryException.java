package CoachingLog;

/**
 * Lead Author(s):
 *
 * @author David Barron
 *
 *         References: Java, Java, Java (Morelli and Walde), Section 10.6,
 *         "Creating and Throwing Your Own Exceptions," p. 487. The
 *         super(message) call follows my own Bench class.
 *
 *         Version/date: 1.1, December 14, 2026
 *
 *         Responsibilities of class: Reports a bad entry, such as negative reps
 *         or weight, with a message the user can read.
 */
// LO 4: An InvalidEntryException is-a Exception (it extends Exception).
// LO 7: My custom exception. The model classes, DataStore and the New Session
// screen throw it when an entry is bad.
public class InvalidEntryException extends Exception {
	// Exception can be saved as an object, so Java asks for a version number.
	// This program never does that; the line just clears Eclipse's warning.
	private static final long serialVersionUID = 1L;

	/**
	 * Creates the exception with a message that says what was wrong.
	 *
	 * @param message the reason the entry was rejected
	 */
	public InvalidEntryException(String message) {
		super(message);
	}
}
