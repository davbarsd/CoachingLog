package CoachingLog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

/**
 * Lead Author(s):
 *
 * @author David Barron
 *
 *         References: First draft by Claude (Anthropic) from my UML and
 *         mock-ups; reviewed and edited by me. Chat:
 *         https://claude.ai/code/session_01ATbFGjrkuy1LY5SG2FJRSd
 *
 *         Version/date: 1.0, December 9, 2026
 *
 *         Responsibilities of class: Shows the list of client names with the
 *         Open Client, Add and Remove buttons, and rebuilds the list from the
 *         roster.
 */
// LO 4: A ClientPanel is-a JPanel
public class ClientPanel extends JPanel {
    // LO 3: A ClientPanel has-a ClientRoster
    private ClientRoster roster;

    // LO 5: Strongly typed list model and list of client names
    private DefaultListModel<String> listModel;
    private JList<String> clientList;

    // Buttons the ActionListeners will use later
    private JButton openButton;
    private JButton addButton;
    private JButton removeButton;

    /**
     * Builds the client list panel.
     *
     * @param roster the roster whose clients are listed
     */
    public ClientPanel(ClientRoster roster) {
        this.roster = roster;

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
