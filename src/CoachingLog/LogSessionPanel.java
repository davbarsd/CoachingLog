package CoachingLog;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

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
 *         reviewed by me): the lift list now comes from Lift.allLifts(), and
 *         buildSessionFromRows() turns bad numbers and dates into my
 *         InvalidEntryException.
 *
 *         Version/date: 1.2, December 14, 2026
 *
 *         Responsibilities of class: Shows the New Session screen: the setup
 *         form (lift, date, sets, target reps), one row per set with the
 *         previous session's numbers, and the session totals. Handles Start
 *         Session, Check totals and Log Session.
 */
// LO 4: A LogSessionPanel is-a JPanel, and is-a ActionListener (it implements
// ActionListener)
public class LogSessionPanel extends JPanel implements ActionListener {
    // JPanel can be saved as an object, so Java asks for a version number.
    // This program never does that; the line just clears Eclipse's warning.
    private static final long serialVersionUID = 1L;

    // LO 3: A LogSessionPanel has-a Client (the one being logged)
    private Client client;

    // LO 3: A LogSessionPanel has-a MainWindow (to refresh the other screens
    // after a session is logged)
    private MainWindow window;

    // LO 3: A LogSessionPanel has-a Lift (sessionLift, the lift picked when
    // Start Session was pressed), along with that session's target reps
    private Lift sessionLift;
    private int sessionTargetReps;

    // LO 3: A LogSessionPanel has-many Lifts (one per choice in liftBox)
    // LO 5: Strongly typed list of lifts, in the same order as liftBox
    private ArrayList<Lift> lifts;
    private JComboBox<String> liftBox;
    private JTextField dateField;
    private JTextField setsField;
    private JTextField repsField;

    // LO 5: Strongly typed lists of the text fields in the set rows
    private ArrayList<JTextField> repsFields;
    private ArrayList<JTextField> weightFields;
    private JPanel setRows;

    private JLabel volumeLabel;
    private JLabel oneRMLabel;
    private JLabel levelLabel;

    private JButton startButton;
    private JButton checkTotalsButton;
    private JButton logSessionButton;

    /**
     * Builds the New Session screen: setup form on top, set rows in the
     * middle, totals and buttons at the bottom.
     *
     * @param window the main window, refreshed after a session is logged
     */
    public LogSessionPanel(MainWindow window) {
        this.window = window;

        // LO 6: BorderLayout: setup on top, set rows in the middle, totals at
        // the bottom
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        lifts = Lift.allLifts();

        repsFields = new ArrayList<JTextField>();
        weightFields = new ArrayList<JTextField>();

        add(buildSetupForm(), BorderLayout.NORTH);

        // LO 6: GridLayout with 5 columns: one row per set. The rows sit in
        // the NORTH of a holder panel so they keep their normal height.
        setRows = new JPanel(new GridLayout(0, 5, 12, 6));
        JPanel rowsHolder = new JPanel(new BorderLayout());
        rowsHolder.add(setRows, BorderLayout.NORTH);
        add(new JScrollPane(rowsHolder), BorderLayout.CENTER);

        add(buildTotals(), BorderLayout.SOUTH);

        clearSetRows();
    }

    /**
     * Builds the setup form: labels on the first row, fields and the Start
     * Session button on the second.
     *
     * @return the finished form
     */
    private JPanel buildSetupForm() {
        // LO 6: GridLayout with 2 rows and 5 columns lines each label up
        // above its field
        JPanel form = new JPanel(new GridLayout(2, 5, 12, 4));
        form.setBorder(BorderFactory.createTitledBorder("Set up today's session"));

        liftBox = new JComboBox<String>();
        for (Lift lift : lifts) {
            liftBox.addItem(lift.getName());
        }
        dateField = new JTextField(LocalDate.now().toString());
        setsField = new JTextField("3");
        repsField = new JTextField("8");
        startButton = new JButton("Start Session");
        // LO 6: This panel listens to its own three buttons
        startButton.addActionListener(this);

        form.add(new JLabel("Lift"));
        form.add(new JLabel("Date (YYYY-MM-DD)"));
        form.add(new JLabel("Number of sets"));
        form.add(new JLabel("Target reps per set"));
        form.add(new JLabel(""));
        form.add(liftBox);
        form.add(dateField);
        form.add(setsField);
        form.add(repsField);
        form.add(startButton);
        return form;
    }

    /**
     * Builds the bottom row: volume, best estimated 1RM and level on the
     * left, Check totals and Log Session on the right.
     *
     * @return the finished totals panel
     */
    private JPanel buildTotals() {
        // LO 6: BorderLayout: totals on the left, buttons on the right
        JPanel totals = new JPanel(new BorderLayout());

        // LO 6: FlowLayout lines up the three totals
        JPanel numbers = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 0));
        volumeLabel = new JLabel();
        oneRMLabel = new JLabel();
        levelLabel = new JLabel();
        numbers.add(volumeLabel);
        numbers.add(oneRMLabel);
        numbers.add(levelLabel);
        totals.add(numbers, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        checkTotalsButton = new JButton("Check totals");
        logSessionButton = new JButton("Log Session");
        checkTotalsButton.addActionListener(this);
        logSessionButton.addActionListener(this);
        buttons.add(checkTotalsButton);
        buttons.add(logSessionButton);
        totals.add(buttons, BorderLayout.EAST);
        return totals;
    }

    /**
     * Sets which client is being logged and clears any rows from before.
     *
     * @param client the client to log a session for
     */
    public void showClient(Client client) {
        this.client = client;
        sessionLift = null;
        clearSetRows();
    }

    /**
     * Runs when Start Session, Check totals or Log Session is clicked, and
     * checks which one it was.
     *
     * @param e the click, which knows which button it came from
     */
    // LO 6: One actionPerformed for all three buttons; getSource() tells them
    // apart (no action commands, no instanceof)
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == startButton) {
            startSession();
        } else if (e.getSource() == checkTotalsButton) {
            checkTotals();
        } else if (e.getSource() == logSessionButton) {
            logSession();
        }
    }

    /**
     * Reads the setup form and builds one row per set.
     */
    // LO 7: Bad input shows a message instead of crashing the program
    private void startSession() {
        if (client == null) {
            showError("Open or add a client first.");
            return;
        }
        try {
            int numberOfSets = Integer.parseInt(setsField.getText().trim());
            int targetReps = Integer.parseInt(repsField.getText().trim());
            if (numberOfSets < 1 || numberOfSets > 10 || targetReps < 1) {
                showError("Sets must be from 1 to 10, and target reps must be at least 1.");
                return;
            }
            sessionLift = lifts.get(liftBox.getSelectedIndex());
            sessionTargetReps = targetReps;
            buildSetRows(sessionLift, numberOfSets, targetReps);
            clearTotals();
        } catch (NumberFormatException e) {
            showError("Number of sets and target reps must be whole numbers.");
        }
    }

    /**
     * Shows the volume, best estimated 1RM and level of the sets typed in so
     * far, without logging them.
     */
    // LO 7: Bad input shows a message instead of crashing the program
    private void checkTotals() {
        try {
            LiftSession session = buildSessionFromRows();
            double best = session.getBestEstimated1RM();
            volumeLabel.setText(String.format("Volume: %.0f lb", session.getTotalVolume()));
            oneRMLabel.setText(String.format("Best est. 1RM: %.1f lb", best));
            // LO 4: Polymorphism: the session's lift uses its own cutoffs
            levelLabel.setText("Level: " + session.getLift().getLevel(best, client.getBodyweight(), client.getTable()));
        } catch (InvalidEntryException e) {
            showError(e.getMessage());
        }
    }

    /**
     * Adds the session on screen to the client, then shows the Overview with
     * the new numbers.
     */
    // LO 7: Bad input shows a message instead of crashing the program
    private void logSession() {
        try {
            LiftSession session = buildSessionFromRows();
            client.addSession(session);
            window.showClient(client);
            window.showScreen("Overview");
            window.setStatus("Logged " + session.getLift().getName() + " for " + client.getName()
                    + ". Press Save to keep it.");
        } catch (InvalidEntryException e) {
            showError(e.getMessage());
        }
    }

    /**
     * Builds a LiftSession from the date field and the set rows on screen.
     *
     * @return the session, with one LoggedSet per row
     * @throws InvalidEntryException if Start Session wasn't pressed, the date
     *                               or a number can't be read, or a set or
     *                               the session is rejected
     */
    // LO 7: My custom exception wraps the two library exceptions, so Check
    // totals and Log Session only need to catch InvalidEntryException
    private LiftSession buildSessionFromRows() throws InvalidEntryException {
        if (client == null || sessionLift == null || repsFields.isEmpty()) {
            throw new InvalidEntryException("Press Start Session first.");
        }
        String date = dateField.getText().trim();
        try {
            // Throws DateTimeParseException unless the date looks like
            // 2026-12-12 (which also keeps commas out of the save file)
            LocalDate.parse(date);

            LiftSession session = new LiftSession(sessionLift, date);
            for (int i = 0; i < repsFields.size(); i++) {
                int actualReps = Integer.parseInt(repsFields.get(i).getText().trim());
                double weight = Double.parseDouble(weightFields.get(i).getText().trim());
                session.addSet(new LoggedSet(sessionTargetReps, actualReps, weight));
            }
            return session;
        } catch (NumberFormatException e) {
            throw new InvalidEntryException("Fill in every row's actual reps and weight with numbers.");
        } catch (DateTimeParseException e) {
            throw new InvalidEntryException("The date must look like 2026-12-12.");
        }
    }

    /**
     * Shows an error message in a pop-up window.
     *
     * @param message what went wrong
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Can't log session", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Empties the set rows and totals and shows a hint instead.
     */
    public void clearSetRows() {
        setRows.removeAll();
        repsFields.clear();
        weightFields.clear();
        setRows.add(new JLabel("Pick the lift, date, sets and target reps, then press Start Session."));
        clearTotals();
        setRows.revalidate();
        setRows.repaint();
    }

    /**
     * Resets the three totals to dashes.
     */
    private void clearTotals() {
        volumeLabel.setText("Volume: -");
        oneRMLabel.setText("Best est. 1RM: -");
        levelLabel.setText("Level: -");
    }

    /**
     * Builds one row per set, with the previous session's weight and reps
     * for that set. Start Session calls this.
     *
     * @param lift         the lift being logged
     * @param numberOfSets how many rows to build
     * @param targetReps   the target reps shown on every row
     */
    public void buildSetRows(Lift lift, int numberOfSets, int targetReps) {
        setRows.removeAll();
        repsFields.clear();
        weightFields.clear();

        setRows.add(boldLabel("Set"));
        setRows.add(boldLabel("Previous"));
        setRows.add(boldLabel("Target"));
        setRows.add(boldLabel("Actual reps"));
        setRows.add(boldLabel("Weight (lb)"));

        LiftSession previous = null;
        if (client != null) {
            previous = client.getPreviousSession(lift);
        }

        for (int i = 0; i < numberOfSets; i++) {
            setRows.add(new JLabel(String.valueOf(i + 1)));
            setRows.add(new JLabel(previousText(previous, i)));
            setRows.add(new JLabel(String.valueOf(targetReps)));

            JTextField reps = new JTextField();
            JTextField weight = new JTextField();
            repsFields.add(reps);
            weightFields.add(weight);
            setRows.add(reps);
            setRows.add(weight);
        }
        setRows.revalidate();
        setRows.repaint();
    }

    /**
     * Returns the previous session's numbers for one set, like "85.0 x 8".
     *
     * @param previous the previous session, or null if there is none
     * @param index    which set (0 is the first set)
     * @return the weight and reps, or "-" if there is no matching set
     */
    private String previousText(LiftSession previous, int index) {
        if (previous == null || index >= previous.getSets().size()) {
            return "-";
        }
        LoggedSet set = previous.getSets().get(index);
        return set.getWeight() + " x " + set.getActualReps();
    }

    /**
     * Makes a bold label for a column heading.
     *
     * @param text the heading text
     * @return the label
     */
    private JLabel boldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        return label;
    }
}