package CoachingLog;

import java.util.ArrayList;

/**
 * Lead Author(s):
 *
 * @author David Barron
 *
 *         References: Follows the pattern of my Client class.
 *
 *         Version/date: 1.0, December 9, 2026
 *
 *         Responsibilities of class: Keeps the coach's list of clients, adds
 *         a client only if the name is not already taken, and finds or
 *         removes a client by name.
 */
public class ClientRoster {
    // LO 3: A ClientRoster has-many Clients
    // LO 5: Strongly typed collection of Client objects
    private ArrayList<Client> clients;

    /**
     * Creates an empty roster with no clients.
     */
    public ClientRoster() {
        this.clients = new ArrayList<Client>();
    }

    /**
     * Finds a client by name. Capital letters don't matter, so "maria"
     * finds "Maria".
     *
     * @param clientName the name to look for
     * @return the matching client, or null if no client has that name
     */
    public Client findClient(String clientName) {
        for (Client client : clients) {
            if (client.getName().equalsIgnoreCase(clientName)) {
                return client;
            }
        }
        return null;
    }

    /**
     * Adds a client to the roster if no other client already has that name.
     *
     * @param newClient the client to add
     * @throws InvalidEntryException if a client with that name is already on
     *                               the roster
     */
    // LO 7: throws my custom exception instead of adding a duplicate name.
    public void addClient(Client newClient) throws InvalidEntryException {
        if (findClient(newClient.getName()) != null) {
            throw new InvalidEntryException("Client with name " + newClient.getName() + " already exists.");
        }
        clients.add(newClient);
    }

    /**
     * Returns every client on the roster, in the order they were added.
     *
     * @return the list of all clients
     */
    public ArrayList<Client> getClients() {
        return clients;
    }

    /**
     * Removes the client with this name. Does nothing if no client has that
     * name.
     *
     * @param clientName the name of the client to remove
     */
    public void removeClient(String clientName) {
        Client clientToRemove = findClient(clientName);
        if (clientToRemove != null) {
            clients.remove(clientToRemove);
        }
    }
}