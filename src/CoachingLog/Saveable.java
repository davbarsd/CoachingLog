package CoachingLog;

/**
 * Lead Author(s):
 *
 * @author David Barron
 *
 *         References: Java, Java, Java (Morelli and Walde), Section 8.3.2,
 *         "Implementing a Java Interface," pp. 351-352 (the Speakable
 *         interface). Section 11.6, p. 530: an object that is saved to a
 *         file should define its own I/O methods.
 *
 *         Version/date: 1.0, December 11, 2026
 *
 *         Responsibilities of class: Requires every class that implements it
 *         to turn itself into one line of text for the save file.
 */

// LO 4: Saveable is an interface. Every class that implements it is-a Saveable.
public interface Saveable {
    /**
     * Turns this object into one line of text for the save file. The line
     * has no line breaks, and its fields are separated by commas.
     * 
     * @return this object's fields as one comma-separated line
     */
    String toFileLine();
}
