package CoachingLog;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.FileNotFoundException;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Lead Author(s):
 *
 * @author David Barron
 *
 *         References: First draft by Claude (Anthropic) from my UML and
 *         mock-ups; reviewed and edited by me. Chat:
 *         https://claude.ai/code/session_01ATbFGjrkuy1LY5SG2FJRSd
 *
 *         Version/date: 1.1, December 12, 2026
 *
 *         Responsibilities of class: Builds the main window and its regions
 *         (client list, header, screen cards, status line), shows the open
 *         client on every screen, handles the Save, Load and screen buttons,
 *         and loads the save file when the program starts.
 */
// LO 4: A MainWindow is-a JFrame, and is-a ActionListener (it implements
// ActionListener)
public class MainWindow extends JFrame implements ActionListener {
    // LO 3: A MainWindow has-a ClientRoster
    private ClientRoster roster;

    // LO 3: A MainWindow has-a DataStore (to save and load the roster)
    private DataStore store;

    // LO 3: A MainWindow has-a ClientPanel, OverviewPanel, LogSessionPanel
    // and HistoryPanel
    private ClientPanel clientPanel;
    private OverviewPanel overviewPanel;
    private LogSessionPanel logSessionPanel;
    private HistoryPanel historyPanel;

    // LO 6: CardLayout shows one screen at a time in the CENTER region
    private CardLayout cards;
    private JPanel cardPanel;

    private JLabel nameLabel;
    private JLabel detailLabel;
    private JLabel statusLabel;

    private JButton saveButton;
    private JButton loadButton;
    private JButton overviewButton;
    private JButton newSessionButton;
    private JButton historyButton;

    /**
     * Builds the window: client list on the left, header on top, the three
     * screens in the middle, and the status line at the bottom. Then loads
     * the save file, or shows sample clients if there isn't one yet.
     */
    public MainWindow() {
        super("Coaching Log");
        roster = new ClientRoster();
        store = new DataStore();

        // LO 6: BorderLayout splits the window into regions
        setLayout(new BorderLayout());

        clientPanel = new ClientPanel(roster, this);
        add(clientPanel, BorderLayout.WEST);

        add(buildHeader(), BorderLayout.NORTH);

        overviewPanel = new OverviewPanel(this);
        logSessionPanel = new LogSessionPanel(this);
        historyPanel = new HistoryPanel();

        cards = new CardLayout();
        cardPanel = new JPanel(cards);
        cardPanel.add(overviewPanel, "Overview");
        cardPanel.add(logSessionPanel, "New Session");
        cardPanel.add(historyPanel, "History");
        add(cardPanel, BorderLayout.CENTER);

        statusLabel = new JLabel(" ");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        add(statusLabel, BorderLayout.SOUTH);

        // LO 6: The window listens to its own five header buttons
        saveButton.addActionListener(this);
        loadButton.addActionListener(this);
        overviewButton.addActionListener(this);
        newSessionButton.addActionListener(this);
        historyButton.addActionListener(this);

        // LO 8: Load the save file at startup. If it can't be loaded (for
        // example, the first time the program runs), show sample clients.
        if (!loadSaveFile()) {
            addSampleClients();
            clientPanel.refreshList();
            showFirstClient();
            statusLabel.setText("No save file loaded. Showing sample clients - press Save to keep them.");
        }

        setSize(1180, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    /**
     * Builds the header: the open client's name and details, the Save and
     * Load buttons, and the buttons that switch screens.
     *
     * @return the finished header panel
     */
    private JPanel buildHeader() {
        // LO 6: BorderLayout inside the header: details in the middle,
        // Save and Load on the right, screen buttons along the bottom
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 0, 16));

        // LO 6: GridLayout stacks the name above the details
        JPanel details = new JPanel(new GridLayout(2, 1));
        nameLabel = new JLabel("No client open");
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        detailLabel = new JLabel(" ");
        details.add(nameLabel);
        details.add(detailLabel);
        header.add(details, BorderLayout.CENTER);

        // LO 6: FlowLayout lines the buttons up in a row
        JPanel fileButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        saveButton = new JButton("Save");
        loadButton = new JButton("Load");
        fileButtons.add(saveButton);
        fileButtons.add(loadButton);
        header.add(fileButtons, BorderLayout.EAST);

        JPanel screenButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        overviewButton = new JButton("Overview");
        newSessionButton = new JButton("New Session");
        historyButton = new JButton("History");
        screenButtons.add(overviewButton);
        screenButtons.add(newSessionButton);
        screenButtons.add(historyButton);
        header.add(screenButtons, BorderLayout.SOUTH);

        return header;
    }

    /**
     * Runs when any of the five header buttons is clicked, and checks which
     * one it was.
     *
     * @param e the click, which knows which button it came from
     */
    // LO 6: One actionPerformed for all five buttons; getSource() tells them
    // apart (no action commands, no instanceof)
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == saveButton) {
            saveToFile();
        } else if (e.getSource() == loadButton) {
            loadSaveFile();
        } else if (e.getSource() == overviewButton) {
            showScreen("Overview");
        } else if (e.getSource() == newSessionButton) {
            showScreen("New Session");
        } else if (e.getSource() == historyButton) {
            showScreen("History");
        }
    }

    /**
     * Saves every client, session and set to the save file.
     */
    // LO 7: A failed save shows a message instead of crashing the program
    private void saveToFile() {
        try {
            store.save(roster);
            statusLabel.setText("Saved " + roster.getClients().size() + " clients.");
        } catch (IOException e) {
            showError("Couldn't save: " + e.getMessage());
        }
    }

    /**
     * Loads the roster from the save file and opens its first client. If the
     * file can't be loaded, keeps the clients already on screen and says why.
     *
     * @return true if the file loaded, false if it didn't
     */
    // LO 7: Every way loading can fail is caught, so the program tells the
    // user instead of crashing
    private boolean loadSaveFile() {
        try {
            roster = store.load();
            clientPanel.setRoster(roster);
            showFirstClient();
            statusLabel.setText("Loaded " + roster.getClients().size() + " clients from the save file.");
            return true;
        } catch (FileNotFoundException e) {
            // No save file yet: normal the first time the program runs
            statusLabel.setText("No save file yet. Press Save to create one.");
        } catch (IOException e) {
            showError("Couldn't read the save file: " + e.getMessage());
        } catch (InvalidEntryException e) {
            showError("The save file has a bad entry: " + e.getMessage());
        } catch (NumberFormatException e) {
            showError("The save file has a number that can't be read.");
        } catch (ArrayIndexOutOfBoundsException e) {
            showError("The save file has a line with a missing value.");
        }
        return false;
    }

    /**
     * Shows one of the three screens.
     *
     * @param screenName "Overview", "New Session" or "History"
     */
    public void showScreen(String screenName) {
        cards.show(cardPanel, screenName);
    }

    /**
     * Shows a message in the status line at the bottom of the window.
     *
     * @param message the message to show
     */
    public void setStatus(String message) {
        statusLabel.setText(message);
    }

    /**
     * Shows an error message in a pop-up window.
     *
     * @param message what went wrong
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Coaching Log", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Shows one client in the header and on every screen.
     *
     * @param client the client to show
     */
    public void showClient(Client client) {
        nameLabel.setText(client.getName());
        String tableName = "Men's";
        if (client.getTable().equals("W")) {
            tableName = "Women's";
        }
        detailLabel.setText("Bodyweight " + client.getBodyweight() + " lb - " + tableName + " standards table");
        overviewPanel.showClient(client);
        logSessionPanel.showClient(client);
        historyPanel.showClient(client);
    }

    /**
     * Opens the first client on the roster, or clears the header if the
     * roster is empty (for example, after the last client is removed).
     */
    public void showFirstClient() {
        if (roster.getClients().isEmpty()) {
            nameLabel.setText("No client open");
            detailLabel.setText(" ");
            overviewPanel.showClient(null);
            logSessionPanel.showClient(null);
            historyPanel.showClient(null);
        } else {
            showClient(roster.getClients().get(0));
        }
    }

    /**
     * Adds sample clients so the window has something to show when there is
     * no save file yet.
     */
    // LO 7: a bad sample entry shows a message instead of crashing the program
    private void addSampleClients() {
        try {
            Client maya = new Client("Maya Torres", 138, "W");

            // LO 4: a Bench is-a Lift
            LiftSession bench1 = new LiftSession(new Bench(), "2026-12-01");
            bench1.addSet(new LoggedSet(8, 8, 85));
            bench1.addSet(new LoggedSet(8, 8, 85));
            bench1.addSet(new LoggedSet(8, 7, 85));
            maya.addSession(bench1);

            // LO 4: a Squat is-a Lift
            LiftSession squat1 = new LiftSession(new Squat(), "2026-12-03");
            squat1.addSet(new LoggedSet(5, 5, 135));
            squat1.addSet(new LoggedSet(5, 5, 135));
            squat1.addSet(new LoggedSet(5, 5, 135));
            maya.addSession(squat1);

            // LO 4: a Deadlift is-a Lift
            LiftSession deadlift1 = new LiftSession(new Deadlift(), "2026-12-05");
            deadlift1.addSet(new LoggedSet(5, 5, 185));
            deadlift1.addSet(new LoggedSet(5, 5, 185));
            deadlift1.addSet(new LoggedSet(5, 4, 185));
            maya.addSession(deadlift1);

            LiftSession bench2 = new LiftSession(new Bench(), "2026-12-08");
            bench2.addSet(new LoggedSet(8, 8, 90));
            bench2.addSet(new LoggedSet(8, 8, 90));
            bench2.addSet(new LoggedSet(8, 6, 90));
            maya.addSession(bench2);

            roster.addClient(maya);
            roster.addClient(new Client("Dev Okafor", 205, "M"));
            roster.addClient(new Client("Priya Shah", 124, "W"));
        } catch (InvalidEntryException e) {
            showError("Sample data error: " + e.getMessage());
        }
    }

    /**
     * Starts the program.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        MainWindow window = new MainWindow();
        window.setVisible(true);
    }
}