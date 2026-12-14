package CoachingLog;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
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
 *         Responsibilities of class: Shows one client's sessions for the
 *         chosen lift, the sets of one session, and working weights from the
 *         best estimated 1RM. Switching the lift filter or pressing Show sets
 *         updates the tables.
 */
// LO 4: A HistoryPanel is-a JPanel, and is-a ActionListener (it implements
// ActionListener)
public class HistoryPanel extends JPanel implements ActionListener {
    // JPanel can be saved as an object, so Java asks for a version number.
    // This program never does that; the line just clears Eclipse's warning.
    private static final long serialVersionUID = 1L;

    // LO 3: A HistoryPanel has-a Client (the one being shown)
    private Client client;

    // LO 3: A HistoryPanel has-many Lifts (one per choice in the filter)
    // LO 5: Strongly typed list of lifts, in the same order as liftFilter
    private ArrayList<Lift> lifts;
    private JComboBox<String> liftFilter;

    private JLabel summaryLabel;
    private DefaultTableModel sessionsModel;
    private JTable sessionsTable;
    private DefaultTableModel setsModel;
    private JTable setsTable;
    private JTextArea workingWeights;

    private JButton showSetsButton;

    /**
     * Builds the History screen: lift filter on top, sessions and sets tables
     * in the middle, working weights on the right.
     */
    public HistoryPanel() {
        // LO 6: BorderLayout: filter on top, tables in the middle, working
        // weights on the right
        setLayout(new BorderLayout(16, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        lifts = Lift.allLifts();

        add(buildFilter(), BorderLayout.NORTH);

        // LO 6: GridLayout stacks the two tables, one above the other
        JPanel tables = new JPanel(new GridLayout(2, 1, 0, 12));

        String[] sessionColumns = { "Date", "Sets", "Volume (lb)", "Best est. 1RM (lb)" };
        sessionsModel = new DefaultTableModel(sessionColumns, 0);
        sessionsTable = new JTable(sessionsModel);
        sessionsTable.setDefaultEditor(Object.class, null); // read-only
        JScrollPane sessionsScroll = new JScrollPane(sessionsTable);
        sessionsScroll.setBorder(BorderFactory.createTitledBorder("Sessions"));
        tables.add(sessionsScroll);

        String[] setColumns = { "Set", "Target", "Actual", "Weight (lb)", "Volume (lb)", "Est. 1RM (lb)" };
        setsModel = new DefaultTableModel(setColumns, 0);
        setsTable = new JTable(setsModel);
        setsTable.setDefaultEditor(Object.class, null); // read-only
        JScrollPane setsScroll = new JScrollPane(setsTable);
        setsScroll.setBorder(BorderFactory.createTitledBorder("Sets"));
        tables.add(setsScroll);

        add(tables, BorderLayout.CENTER);

        workingWeights = new JTextArea();
        workingWeights.setEditable(false);
        workingWeights.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane weightsScroll = new JScrollPane(workingWeights);
        weightsScroll.setBorder(BorderFactory.createTitledBorder("Working weights"));
        weightsScroll.setPreferredSize(new Dimension(210, 0));
        add(weightsScroll, BorderLayout.EAST);
    }

    /**
     * Builds the top area: the lift filter and Show sets button, with a
     * summary line underneath.
     *
     * @return the finished filter panel
     */
    private JPanel buildFilter() {
        // LO 6: GridLayout stacks the filter row above the summary line
        JPanel top = new JPanel(new GridLayout(2, 1));

        // LO 6: FlowLayout lines up the label, filter and button
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        liftFilter = new JComboBox<String>();
        for (Lift lift : lifts) {
            liftFilter.addItem(lift.getName());
        }
        showSetsButton = new JButton("Show sets");

        // LO 6: This panel listens to its lift filter and its button. A
        // JComboBox sends an ActionEvent when a new lift is picked.
        liftFilter.addActionListener(this);
        showSetsButton.addActionListener(this);

        filterRow.add(new JLabel("Lift"));
        filterRow.add(liftFilter);
        filterRow.add(showSetsButton);
        top.add(filterRow);

        summaryLabel = new JLabel(" ");
        summaryLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        top.add(summaryLabel);
        return top;
    }

    /**
     * Runs when a new lift is picked in the filter or Show sets is clicked,
     * and checks which one it was.
     *
     * @param e the event, which knows which component it came from
     */
    // LO 6: getSource() tells the filter and the button apart (no action
    // commands, no instanceof)
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == liftFilter) {
            showLift(lifts.get(liftFilter.getSelectedIndex()));
        } else if (e.getSource() == showSetsButton) {
            showSelectedSets();
        }
    }

    /**
     * Shows the sets of the session picked in the Sessions table.
     */
    private void showSelectedSets() {
        int row = sessionsTable.getSelectedRow();
        if (client == null || row == -1) {
            JOptionPane.showMessageDialog(this, "Click a session in the Sessions table first.");
            return;
        }
        // The table lists the newest session first, so row 0 is the last
        // session in the list
        ArrayList<LiftSession> sessions = client.getSessionsFor(lifts.get(liftFilter.getSelectedIndex()));
        showSets(sessions.get(sessions.size() - 1 - row));
    }

    /**
     * Shows one client's history for the lift chosen in the filter.
     *
     * @param client the client to show
     */
    public void showClient(Client client) {
        this.client = client;
        showLift(lifts.get(liftFilter.getSelectedIndex()));
    }

    /**
     * Fills the summary, the sessions table and the working weights for one
     * lift, then shows the sets of the most recent session.
     *
     * @param lift the lift to show
     */
    public void showLift(Lift lift) {
        sessionsModel.setRowCount(0);
        setsModel.setRowCount(0);
        workingWeights.setText("");
        if (client == null) {
            summaryLabel.setText(" ");
            return;
        }

        ArrayList<LiftSession> sessions = client.getSessionsFor(lift);
        if (sessions.isEmpty()) {
            summaryLabel.setText("No " + lift.getName() + " sessions yet.");
            return;
        }

        double best = client.getBest1RM(lift);
        summaryLabel.setText(String.format("Best est. 1RM %.1f lb (%s) - %d sessions", best,
                client.getLevel(lift), sessions.size()));

        // Newest session first
        for (int i = sessions.size() - 1; i >= 0; i--) {
            LiftSession session = sessions.get(i);
            sessionsModel.addRow(new Object[] { session.getDate(), session.getSets().size(),
                    String.format("%.0f", session.getTotalVolume()),
                    String.format("%.1f", session.getBestEstimated1RM()) });
        }

        // Reuses my CISC 190 percentage table
        workingWeights.setText(lift.getPercentageTable(best));

        showSets(client.getPreviousSession(lift));
    }

    /**
     * Fills the sets table for one session. Show sets calls this too.
     *
     * @param session the session whose sets to show
     */
    public void showSets(LiftSession session) {
        setsModel.setRowCount(0);
        ArrayList<LoggedSet> sets = session.getSets();
        for (int i = 0; i < sets.size(); i++) {
            LoggedSet set = sets.get(i);
            double estimate = session.getLift().calculate1RM(set.getWeight(), set.getActualReps());
            setsModel.addRow(new Object[] { i + 1, set.getTargetReps(), set.getActualReps(), set.getWeight(),
                    String.format("%.0f", set.getVolume()), String.format("%.1f", estimate) });
        }
    }
}