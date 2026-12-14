package CoachingLog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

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
 *         reviewed by me): the lift list now comes from Lift.allLifts().
 *
 *         Version/date: 1.2, December 14, 2026
 *
 *         Responsibilities of class: Shows one client's best estimated 1RM,
 *         bodyweight ratio and strength level for each lift, and a table of
 *         their recent sessions. Its Start New Session button opens the New
 *         Session screen.
 */
// LO 4: An OverviewPanel is-a JPanel, and is-a ActionListener (it implements
// ActionListener)
public class OverviewPanel extends JPanel implements ActionListener {
    // JPanel can be saved as an object, so Java asks for a version number.
    // This program never does that; the line just clears Eclipse's warning.
    private static final long serialVersionUID = 1L;

    // LO 3: An OverviewPanel has-a MainWindow (so its button can switch
    // screens)
    private MainWindow window;

    // LO 3: An OverviewPanel has-many Lifts (one per lift card)
    // LO 5: Strongly typed lists: one Lift and one of each label per lift,
    // in the same order
    private ArrayList<Lift> lifts;
    private ArrayList<JLabel> oneRMLabels;
    private ArrayList<JLabel> ratioLabels;
    private ArrayList<JLabel> levelLabels;

    private DefaultTableModel sessionsModel;
    private JTable sessionsTable;

    private JButton startSessionButton;

    /**
     * Builds the Overview screen: three lift cards on top and the recent
     * sessions table below.
     *
     * @param window the main window, used to switch screens
     */
    public OverviewPanel(MainWindow window) {
        this.window = window;

        // LO 6: BorderLayout: lift cards on top, sessions table in the middle
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        lifts = Lift.allLifts();

        oneRMLabels = new ArrayList<JLabel>();
        ratioLabels = new ArrayList<JLabel>();
        levelLabels = new ArrayList<JLabel>();

        // LO 6: GridLayout puts the three lift cards side by side
        JPanel liftCards = new JPanel(new GridLayout(1, 3, 16, 0));
        for (Lift lift : lifts) {
            liftCards.add(buildLiftCard(lift));
        }
        add(liftCards, BorderLayout.NORTH);

        JPanel recent = new JPanel(new BorderLayout(0, 8));
        JPanel recentTop = new JPanel(new BorderLayout());
        JLabel recentTitle = new JLabel("Recent sessions");
        recentTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        recentTop.add(recentTitle, BorderLayout.WEST);
        startSessionButton = new JButton("Start New Session");
        // LO 6: This panel listens to its own button
        startSessionButton.addActionListener(this);
        recentTop.add(startSessionButton, BorderLayout.EAST);
        recent.add(recentTop, BorderLayout.NORTH);

        String[] columns = { "Date", "Lift", "Sets", "Volume (lb)", "Best est. 1RM (lb)" };
        sessionsModel = new DefaultTableModel(columns, 0);
        sessionsTable = new JTable(sessionsModel);
        sessionsTable.setDefaultEditor(Object.class, null); // read-only
        recent.add(new JScrollPane(sessionsTable), BorderLayout.CENTER);
        add(recent, BorderLayout.CENTER);
    }

    /**
     * Builds one lift's card and saves its labels so showClient can fill
     * them in.
     *
     * @param lift the lift this card shows
     * @return the finished card
     */
    private JPanel buildLiftCard(Lift lift) {
        // LO 6: GridLayout stacks the card's four lines
        JPanel card = new JPanel(new GridLayout(4, 1));
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(221, 226, 232)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        JLabel nameLabel = new JLabel(lift.getName().toUpperCase());
        JLabel oneRMLabel = new JLabel("-");
        oneRMLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        JLabel ratioLabel = new JLabel(" ");
        JLabel levelLabel = new JLabel(" ");
        levelLabel.setFont(new Font("SansSerif", Font.BOLD, 13));

        card.add(nameLabel);
        card.add(oneRMLabel);
        card.add(ratioLabel);
        card.add(levelLabel);

        oneRMLabels.add(oneRMLabel);
        ratioLabels.add(ratioLabel);
        levelLabels.add(levelLabel);
        return card;
    }

    /**
     * Runs when Start New Session is clicked, and opens the New Session
     * screen.
     *
     * @param e the click, which knows which button it came from
     */
    // LO 6: getSource() checks which button was clicked (no action commands,
    // no instanceof)
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == startSessionButton) {
            window.showScreen("New Session");
        }
    }

    /**
     * Fills the lift cards and the sessions table for one client, or clears
     * them if there is no client.
     *
     * @param client the client to show, or null to clear the screen
     */
    public void showClient(Client client) {
        if (client == null) {
            for (int i = 0; i < lifts.size(); i++) {
                oneRMLabels.get(i).setText("-");
                ratioLabels.get(i).setText(" ");
                levelLabels.get(i).setText(" ");
            }
            sessionsModel.setRowCount(0);
            return;
        }

        for (int i = 0; i < lifts.size(); i++) {
            Lift lift = lifts.get(i);
            double best = client.getBest1RM(lift);
            if (best == 0.0) {
                oneRMLabels.get(i).setText("No sessions yet");
                ratioLabels.get(i).setText(" ");
                levelLabels.get(i).setText(" ");
            } else {
                oneRMLabels.get(i).setText(String.format("%.1f lb est. 1RM", best));
                ratioLabels.get(i).setText(String.format("%.2fx bodyweight", best / client.getBodyweight()));
                // LO 4: Polymorphism: each lift uses its own cutoffs
                levelLabels.get(i).setText(client.getLevel(lift));
            }
        }

        // Newest session first
        sessionsModel.setRowCount(0);
        ArrayList<LiftSession> sessions = client.getSessions();
        for (int i = sessions.size() - 1; i >= 0; i--) {
            LiftSession session = sessions.get(i);
            sessionsModel.addRow(new Object[] { session.getDate(), session.getLift().getName(),
                    session.getSets().size(), String.format("%.0f", session.getTotalVolume()),
                    String.format("%.1f", session.getBestEstimated1RM()) });
        }
    }
}