package CoachingLog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

/**
 * Lead Author(s):
 *
 * @author David Barron
 *
 *         References: First draft by Claude (Anthropic) from my UML and
 *         mock-ups; reviewed and edited by me. Chats:
 *         https://claude.ai/share/defc9127-9baa-4499-b352-63ced2b9c4a1 (view)
 *         https://claude.ai/share/97f121dd-ef36-4501-b505-05089a81ba85
 *         (listeners). December 14, 2026 code audit (drafted by Claude,
 *         reviewed by me): showError() replaces three copies of the same
 *         error dialog.
 *
 *         Version/date: 1.2, December 14, 2026
 *
 *         Responsibilities of class: Shows the list of client names with the
 *         Open Client, Add and Remove buttons, handles those three buttons,
 *         and rebuilds the list from the roster.
 */
// LO 4: A ClientPanel is-a JPanel, and is-a ActionListener (it implements
// ActionListener)
public class ClientPanel extends JPanel implements ActionListener {
    // JPanel can be saved as an object, so Java asks for a version number.
    // This program never does that; the line just clears Eclipse's warning.
    private static final long serialVersionUID = 1L;

    // LO 3: A ClientPanel has-a ClientRoster
    private ClientRoster roster;

    // LO 3: A ClientPanel has-a MainWindow (so it can open a client)
    private MainWindow window;

    // LO 5: Strongly typed list model and list of client names
    private DefaultListModel<String> listModel;
    private JList<String> clientList;

    private JButton openButton;
    private JButton addButton;
    private JButton removeButton;

    /**
     * Builds the client list panel.
     *
     * @param roster the roster whose clients are listed
     * @param window the main window, used to open a client
     */
    public ClientPanel(ClientRoster roster, MainWindow window) {
        this.roster = roster;
        this.window = window;

        // LO 6: BorderLayout: title on top, list in the middle, buttons at
        // the bottom
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 12, 12, 12));
        setPreferredSize(new Dimension(240, 0));
        setBackground(new Color(20, 32, 43));

        JLabel title = new JLabel("CLIENTS");
        title.setFont(new Font("SansSerif", Font.BOLD, 12));
        title.setForeground(new Color(159, 176, 192));
        add(title, BorderLayout.NORTH);

        listModel = new DefaultListModel<String>();
        clientList = new JList<String>(listModel);
        clientList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        clientList.setFont(new Font("SansSerif", Font.PLAIN, 15));
        add(new JScrollPane(clientList), BorderLayout.CENTER);

        // LO 6: GridLayout makes the buttons the same size
        JPanel buttons = new JPanel(new GridLayout(2, 1, 0, 8));
        buttons.setOpaque(false);
        openButton = new JButton("Open Client");
        buttons.add(openButton);

        JPanel addRemove = new JPanel(new GridLayout(1, 2, 8, 0));
        addRemove.setOpaque(false);
        addButton = new JButton("+ Add");
        removeButton = new JButton("Remove");
        addRemove.add(addButton);
        addRemove.add(removeButton);
        buttons.add(addRemove);
        add(buttons, BorderLayout.SOUTH);

        // LO 6: This panel listens to its own three buttons
        openButton.addActionListener(this);
        addButton.addActionListener(this);
        removeButton.addActionListener(this);

        refreshList();
    }

    /**
     * Runs when any of the three buttons is clicked, and checks which one it
     * was.
     *
     * @param e the click, which knows which button it came from
     */
    // LO 6: One actionPerformed for all three buttons; getSource() tells them
    // apart (no action commands, no instanceof)
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == openButton) {
            openSelectedClient();
        } else if (e.getSource() == addButton) {
            addClient();
        } else if (e.getSource() == removeButton) {
            removeSelectedClient();
        }
    }

    /**
     * Opens the client picked in the list on every screen.
     */
    private void openSelectedClient() {
        String name = clientList.getSelectedValue();
        if (name == null) {
            JOptionPane.showMessageDialog(this, "Pick a client from the list first.");
            return;
        }
        window.showClient(roster.findClient(name));
    }

    /**
     * Asks for a new client's name, bodyweight and table, adds them to the
     * roster, and opens them.
     */
    // LO 7: Bad input shows a message instead of crashing the program
    private void addClient() {
        try {
            String name = JOptionPane.showInputDialog(this, "Client name:");
            if (name == null) {
                return; // Cancel was pressed
            }
            // The save file splits on commas, so a comma in a name would
            // break loading
            if (name.contains(",")) {
                showError("Names can't contain commas.");
                return;
            }

            String weightText = JOptionPane.showInputDialog(this, "Bodyweight (lb):");
            if (weightText == null) {
                return;
            }
            double bodyweight = Double.parseDouble(weightText.trim());

            String table = JOptionPane.showInputDialog(this, "Standards table (M or W):");
            if (table == null) {
                return;
            }

            // trim() drops extra spaces; toUpperCase() lets the coach type m
            // or w
            Client newClient = new Client(name.trim(), bodyweight, table.trim().toUpperCase());
            roster.addClient(newClient);
            refreshList();
            clientList.setSelectedValue(newClient.getName(), true);
            window.showClient(newClient);
        } catch (NumberFormatException e) {
            showError("Bodyweight must be a number, like 165.");
        } catch (InvalidEntryException e) {
            showError(e.getMessage());
        }
    }

    /**
     * Shows an error message in a pop-up window. Add uses it when a new
     * client can't be added.
     *
     * @param message what went wrong
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Can't add client", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Removes the client picked in the list, after asking to make sure.
     */
    private void removeSelectedClient() {
        String name = clientList.getSelectedValue();
        if (name == null) {
            JOptionPane.showMessageDialog(this, "Pick a client from the list first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Remove " + name + " and all of their sessions?",
                "Remove client", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            roster.removeClient(name);
            refreshList();
            window.showFirstClient();
        }
    }

    /**
     * Switches to a different roster (after Load) and rebuilds the list.
     *
     * @param roster the roster to list from now on
     */
    public void setRoster(ClientRoster roster) {
        this.roster = roster;
        refreshList();
    }

    /**
     * Rebuilds the list of names from the roster and selects the first one.
     */
    public void refreshList() {
        listModel.clear();
        for (Client client : roster.getClients()) {
            listModel.addElement(client.getName());
        }
        if (!listModel.isEmpty()) {
            clientList.setSelectedIndex(0);
        }
    }
}