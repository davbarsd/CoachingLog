package CoachingLog;

/**
 * Lead Author(s):
 *
 * @author David Barron
 *
 *         References: Follows the pattern of my Client class.
 *         https://claude.ai/share/defc9127-9baa-4499-b352-63ced2b9c4a1
 *
 *         Version/date: 1.1, December 14, 2026
 *
 *         Responsibilities of class: Tests ClientRoster by adding two
 *         clients, rejecting a duplicate name, finding and logging a session
 *         for a client, and removing clients.
 */

public class ClientRosterTester {
    /**
     * Adds, finds and removes clients, and prints the roster size after each
     * step.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        ClientRoster roster = new ClientRoster();

        // Two good clients
        try {
            roster.addClient(new Client("Maria", 150, "W"));
            roster.addClient(new Client("Marcus", 200, "M"));
            System.out.println("Clients: " + roster.getClients().size());
        } catch (InvalidEntryException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // LO 7: a duplicate name (different capitals) prints a message
        // instead of crashing the program.
        try {
            roster.addClient(new Client("maria", 155, "W"));
            System.out.println("Added: maria");
        } catch (InvalidEntryException e) {
            System.out.println("Error: " + e.getMessage());
        }
        System.out.println("Clients: " + roster.getClients().size());

        // findClient hands back the client herself, so a session can be
        // logged straight onto her
        try {
            LiftSession bench1 = new LiftSession(new Bench(), "2026-12-09");
            bench1.addSet(new LoggedSet(5, 5, 95.0));
            roster.findClient("MARIA").addSession(bench1);
            System.out.println("Maria's bench sessions: "
                    + roster.findClient("Maria").getSessionsFor(new Bench()).size());
        } catch (InvalidEntryException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // No client named Alex, so findClient returns null
        if (roster.findClient("Alex") == null) {
            System.out.println("Find Alex: not on the roster");
        }

        // Remove Marcus, then try to remove a name that isn't there
        roster.removeClient("Marcus");
        System.out.println("After removing Marcus: " + roster.getClients().size());
        roster.removeClient("Alex");
        System.out.println("After removing Alex: " + roster.getClients().size());
    }
}