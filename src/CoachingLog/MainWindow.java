package CoachingLog;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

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
 *         Version/date: 1.0, December 9, 2026
 *
 *         Responsibilities of class: Builds the main window and its regions
 *         (client list, header, screen cards, status line) and shows the
 *         open client on every screen.
 */
// LO 4: A MainWindow is-a JFrame
public class MainWindow extends JFrame {
    // LO 3: A MainWindow has-a ClientRoster
    private ClientRoster roster;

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

    // Buttons the ActionListeners will use later
    private JButton saveButton;
    private JButton loadButton;
    private JButton overviewButton;
    private JButton newSessionButton;
    private JButton historyButton;

    /**
     * Builds the window: client list on the left, header on top, the three
     * screens in the middle, and the status line at the bottom.
     */
    public MainWindow() {
        super("Coaching Log");
        roster = new ClientRoster();
        addSampleClients();

        // LO 6: BorderLayout splits the window into regions
        setLayout(new BorderLayout());

        clientPanel = new ClientPanel(roster);
        add(clientPanel, BorderLayout.WEST);

        add(buildHeader(), BorderLayout.NORTH);

        overviewPanel = new OverviewPanel();
        logSessionPanel = new LogSessionPanel();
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

        // Open the first client so the screens are not empty
        if (!roster.getClients().isEmpty()) {
            showClient(roster.getClients().get(0));
        }
        statusLabel.setText("Loaded " + roster.getClients().size() + " sample clients.");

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
     * Adds sample clients so the window has something to show. Temporary:
     * DataStore's load replaces this once save and load work.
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
            JOptionPane.showMessageDialog(this, e.getMessage(), "Sample data error", JOptionPane.ERROR_MESSAGE);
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
