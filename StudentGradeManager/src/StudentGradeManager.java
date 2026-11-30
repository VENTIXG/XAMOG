import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Κύρια κλάση του γραφικού περιβάλλοντος της εφαρμογής.
 * Δημιουργεί το παράθυρο, διαχειρίζεται τα γεγονότα των κουμπιών
 * και κρατά τους σπουδαστές σε μια συλλογή ArrayList<Student>.
 */
public class StudentGradeManager extends JFrame {

    // ---------- Χρωματική παλέτα ----------
    private static final Color PRIMARY_BLUE = new Color(0x20354B);
    private static final Color SECONDARY_BLUE = new Color(0x356A9A);
    private static final Color BACKGROUND_GREY = new Color(0xF3F5F7);
    private static final Color SURFACE_WHITE = new Color(0xFFFFFF);
    private static final Color TEXT_PRIMARY = new Color(0x263238);
    private static final Color TEXT_SECONDARY = new Color(0x667580);
    private static final Color BORDER_COLOR = new Color(0xDCE2E7);
    private static final Color SUCCESS_GREEN = new Color(0x26734D);
    private static final Color FAILURE_RED = new Color(0xB34040);
    private static final Color NEUTRAL_GREY = new Color(0x5F6B75);
    private static final Color HEADER_SUBTITLE = new Color(0xC9D6E3);
    private static final Color ROW_STRIPE = new Color(0xF8FAFB);
    private static final Color ROW_SELECTED = new Color(0xD6E4F0);

    // ---------- Γραμματοσειρές (SansSerif υποστηρίζει ελληνικούς χαρακτήρες) ----------
    private static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 23);
    private static final Font SUBTITLE_FONT = new Font("SansSerif", Font.PLAIN, 14);
    private static final Font SECTION_FONT = new Font("SansSerif", Font.BOLD, 15);
    private static final Font LABEL_FONT = new Font("SansSerif", Font.PLAIN, 14);
    private static final Font FIELD_FONT = new Font("SansSerif", Font.PLAIN, 14);
    private static final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 14);
    private static final Font TABLE_FONT = new Font("SansSerif", Font.PLAIN, 14);
    private static final Font HINT_FONT = new Font("SansSerif", Font.ITALIC, 13);

    // Τίτλοι των στηλών του πίνακα
    private static final String[] COLUMN_NAMES = {
        "Ονοματεπώνυμο", "Βαθμός 1", "Βαθμός 2", "Μ.Ο.", "Επίδοση"
    };

    // Η κύρια (και μοναδική) πηγή δεδομένων της εφαρμογής
    private ArrayList<Student> students = new ArrayList<Student>();

    // Μορφοποίηση αριθμών με ελληνικό δεκαδικό διαχωριστή (κόμμα)
    private DecimalFormat averageFormat;
    private DecimalFormat gradeFormat;

    // Στοιχεία της φόρμας εισαγωγής
    private JTextField nameField;
    private JTextField grade1Field;
    private JTextField grade2Field;

    // Κουμπιά ενεργειών
    private JButton registerButton;
    private JButton searchButton;
    private JButton deleteButton;
    private JButton clearButton;

    // Πίνακας σπουδαστών
    private DefaultTableModel tableModel;
    private JTable studentTable;

    // Ετικέτες στατιστικών
    private JLabel totalStudentsLabel;
    private JLabel classAverageLabel;
    private JLabel statusLabel;

    /**
     * Κατασκευαστής: προετοιμάζει τη μορφοποίηση αριθμών
     * και δημιουργεί το γραφικό περιβάλλον.
     */
    public StudentGradeManager() {
        DecimalFormatSymbols greekSymbols = new DecimalFormatSymbols(Locale.forLanguageTag("el-GR"));
        greekSymbols.setDecimalSeparator(',');
        averageFormat = new DecimalFormat("0.00", greekSymbols);
        gradeFormat = new DecimalFormat("0.###", greekSymbols);

        initializeGUI();
        refreshTable();
        updateStatistics();
    }

    // =====================================================================
    //  Δημιουργία γραφικού περιβάλλοντος
    // =====================================================================

    /**
     * Ρυθμίζει το παράθυρο και τοποθετεί τις επιμέρους περιοχές
     * με τη βοήθεια του BorderLayout.
     */
    private void initializeGUI() {
        setTitle("Σύστημα Διαχείρισης Βαθμολογίας Σπουδαστών");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 550));

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_GREY);

        // Κεντρική περιοχή: φόρμα επάνω, πίνακας στη μέση, στατιστικά κάτω
        JPanel contentPanel = new JPanel(new BorderLayout(0, 12));
        contentPanel.setBackground(BACKGROUND_GREY);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        contentPanel.add(createInputPanel(), BorderLayout.NORTH);
        contentPanel.add(createTablePanel(), BorderLayout.CENTER);
        contentPanel.add(createStatisticsPanel(), BorderLayout.SOUTH);

        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);

        // Το παράθυρο ανοίγει στο κέντρο της οθόνης
        setLocationRelativeTo(null);
    }

    /**
     * Δημιουργεί τη μπλε επικεφαλίδα με τον τίτλο και τον υπότιτλο.
     */
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        headerPanel.setBackground(PRIMARY_BLUE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel titleLabel = new JLabel("Σύστημα Διαχείρισης Βαθμολογίας");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Καταχώριση, αναζήτηση και παρακολούθηση βαθμολογίας σπουδαστών");
        subtitleLabel.setFont(SUBTITLE_FONT);
        subtitleLabel.setForeground(HEADER_SUBTITLE);

        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);
        return headerPanel;
    }

    /**
     * Δημιουργεί την ενότητα «Στοιχεία σπουδαστή» με τα πεδία εισαγωγής
     * (GridBagLayout) και τα κουμπιά ενεργειών.
     */
    private JPanel createInputPanel() {
        JPanel card = createCard("Στοιχεία σπουδαστή");

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);

        nameField = createTextField(20);
        nameField.setName("nameField");
        grade1Field = createTextField(6);
        grade1Field.setName("grade1Field");
        grade2Field = createTextField(6);
        grade2Field.setName("grade2Field");

        // Τα πεδία δεν συρρικνώνονται όταν μικραίνει το παράθυρο
        nameField.setMinimumSize(nameField.getPreferredSize());
        grade1Field.setMinimumSize(grade1Field.getPreferredSize());
        grade2Field.setMinimumSize(grade2Field.getPreferredSize());

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 0, 5, 10);
        c.anchor = GridBagConstraints.WEST;

        // Γραμμή 1: ονοματεπώνυμο (καταλαμβάνει όλο το πλάτος)
        c.gridx = 0;
        c.gridy = 0;
        formPanel.add(createLabel("Ονοματεπώνυμο:"), c);

        c.gridx = 1;
        c.gridwidth = 4;
        c.weightx = 1.0;
        c.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(nameField, c);

        // Γραμμή 2: οι δύο βαθμοί στην ίδια σειρά
        c.gridy = 1;
        c.gridwidth = 1;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;

        c.gridx = 0;
        formPanel.add(createLabel("Βαθμός 1:"), c);
        c.gridx = 1;
        formPanel.add(grade1Field, c);
        c.gridx = 2;
        c.insets = new Insets(5, 20, 5, 10);
        formPanel.add(createLabel("Βαθμός 2:"), c);
        c.gridx = 3;
        c.insets = new Insets(5, 0, 5, 10);
        formPanel.add(grade2Field, c);

        // Κενή στήλη που απορροφά τον επιπλέον οριζόντιο χώρο
        c.gridx = 4;
        c.weightx = 1.0;
        formPanel.add(new JLabel(), c);

        // Γραμμή 3: βοηθητική ένδειξη για τα επιτρεπόμενα όρια
        JLabel hintLabel = new JLabel("Επιτρεπόμενη βαθμολογία: 0 έως 10");
        hintLabel.setFont(HINT_FONT);
        hintLabel.setForeground(TEXT_SECONDARY);
        c.gridx = 1;
        c.gridy = 2;
        c.gridwidth = 4;
        c.weightx = 0;
        c.insets = new Insets(0, 0, 0, 0);
        formPanel.add(hintLabel, c);

        // Τα κουμπιά τοποθετούνται δεξιά από τα πεδία
        JPanel inputArea = new JPanel(new BorderLayout(20, 0));
        inputArea.setOpaque(false);
        inputArea.add(formPanel, BorderLayout.CENTER);
        inputArea.add(createButtonPanel(), BorderLayout.EAST);

        card.add(inputArea, BorderLayout.CENTER);
        return card;
    }

    /**
     * Δημιουργεί τα τέσσερα κουμπιά ενεργειών και συνδέει
     * τον κάθε ActionListener με την αντίστοιχη μέθοδο.
     */
    private JPanel createButtonPanel() {
        // Πλέγμα 2 x 2 με ίσο μέγεθος για όλα τα κουμπιά
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

        registerButton = createButton("Καταχώριση", PRIMARY_BLUE,
                "Καταχώριση νέου σπουδαστή με τα στοιχεία της φόρμας");
        searchButton = createButton("Αναζήτηση", SECONDARY_BLUE,
                "Αναζήτηση σπουδαστή με βάση το ονοματεπώνυμο");
        deleteButton = createButton("Διαγραφή", FAILURE_RED,
                "Διαγραφή του σπουδαστή που έχει επιλεγεί στον πίνακα");
        clearButton = createButton("Καθαρισμός", NEUTRAL_GREY,
                "Καθαρισμός των πεδίων της φόρμας (οι καταχωρίσεις διατηρούνται)");

        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registerStudent();
            }
        });
        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchStudent();
            }
        });
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteStudent();
            }
        });
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearFields();
            }
        });

        buttonPanel.add(registerButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        return buttonPanel;
    }

    /**
     * Δημιουργεί την ενότητα του πίνακα (JTable μέσα σε JScrollPane).
     */
    private JPanel createTablePanel() {
        JPanel card = createCard("Καταχωρισμένοι σπουδαστές");

        // Μοντέλο πίνακα στο οποίο κανένα κελί δεν είναι επεξεργάσιμο
        tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(tableModel);
        studentTable.setName("studentTable");
        studentTable.setFont(TABLE_FONT);
        studentTable.setForeground(TEXT_PRIMARY);
        studentTable.setRowHeight(30);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.setSelectionBackground(ROW_SELECTED);
        studentTable.setSelectionForeground(TEXT_PRIMARY);
        studentTable.setGridColor(BORDER_COLOR);
        studentTable.setShowVerticalLines(false);
        studentTable.setFillsViewportHeight(true);
        studentTable.getTableHeader().setReorderingAllowed(false);

        // Κοινός renderer για όλα τα κελιά (στοίχιση και χρώματα)
        StudentCellRenderer cellRenderer = new StudentCellRenderer();
        for (int i = 0; i < COLUMN_NAMES.length; i++) {
            studentTable.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        // Η στήλη του ονοματεπωνύμου είναι πλατύτερη από τις υπόλοιπες
        studentTable.getColumnModel().getColumn(0).setPreferredWidth(340);
        studentTable.getColumnModel().getColumn(1).setPreferredWidth(110);
        studentTable.getColumnModel().getColumn(2).setPreferredWidth(110);
        studentTable.getColumnModel().getColumn(3).setPreferredWidth(110);
        studentTable.getColumnModel().getColumn(4).setPreferredWidth(150);

        // Εμφάνιση της επικεφαλίδας των στηλών
        JTableHeader header = studentTable.getTableHeader();
        header.setDefaultRenderer(new HeaderRenderer());
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));

        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        scrollPane.getViewport().setBackground(SURFACE_WHITE);
        scrollPane.setPreferredSize(new Dimension(600, 180));

        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    /**
     * Δημιουργεί την περιοχή στατιστικών στο κάτω μέρος του παραθύρου.
     */
    private JPanel createStatisticsPanel() {
        JPanel statsPanel = new JPanel(new BorderLayout());
        statsPanel.setBackground(SURFACE_WHITE);
        statsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));

        JPanel valuesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        valuesPanel.setOpaque(false);

        totalStudentsLabel = new JLabel();
        totalStudentsLabel.setName("totalStudentsLabel");
        totalStudentsLabel.setFont(SECTION_FONT);
        totalStudentsLabel.setForeground(PRIMARY_BLUE);

        classAverageLabel = new JLabel();
        classAverageLabel.setName("classAverageLabel");
        classAverageLabel.setFont(SECTION_FONT);
        classAverageLabel.setForeground(PRIMARY_BLUE);

        JLabel separator = new JLabel("|");
        separator.setFont(SECTION_FONT);
        separator.setForeground(BORDER_COLOR);
        separator.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));

        valuesPanel.add(totalStudentsLabel);
        valuesPanel.add(separator);
        valuesPanel.add(classAverageLabel);

        statusLabel = new JLabel();
        statusLabel.setName("statusLabel");
        statusLabel.setFont(HINT_FONT);
        statusLabel.setForeground(TEXT_SECONDARY);

        statsPanel.add(valuesPanel, BorderLayout.WEST);
        statsPanel.add(statusLabel, BorderLayout.EAST);
        return statsPanel;
    }

    // =====================================================================
    //  Βοηθητικές μέθοδοι δημιουργίας στοιχείων
    // =====================================================================

    /**
     * Δημιουργεί μια λευκή «κάρτα» με τίτλο ενότητας και λεπτό περίγραμμα.
     */
    private JPanel createCard(String title) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(SURFACE_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 16, 14, 16)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(SECTION_FONT);
        titleLabel.setForeground(PRIMARY_BLUE);
        card.add(titleLabel, BorderLayout.NORTH);
        return card;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    private JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(FIELD_FONT);
        field.setForeground(TEXT_PRIMARY);
        Border line = BorderFactory.createLineBorder(new Color(0xB8C3CC));
        field.setBorder(BorderFactory.createCompoundBorder(line,
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return field;
    }

    private JButton createButton(String text, Color background, String tooltip) {
        JButton button = new JButton(text);
        button.setName(text);
        button.setFont(BUTTON_FONT);
        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        button.setPreferredSize(new Dimension(140, 38));
        button.setToolTipText(tooltip);
        return button;
    }

    // =====================================================================
    //  Λειτουργίες κουμπιών
    // =====================================================================

    /**
     * Καταχώριση νέου σπουδαστή.
     * Η καταχώριση ολοκληρώνεται μόνο αν περάσουν όλοι οι έλεγχοι.
     * Σε περίπτωση σφάλματος δεν προστίθεται τίποτα στη συλλογή.
     */
    private void registerStudent() {
        // 1. Ανάγνωση και κανονικοποίηση των στοιχείων της φόρμας
        String fullName = normalizeName(nameField.getText());
        String grade1Text = grade1Field.getText().trim();
        String grade2Text = grade2Field.getText().trim();

        // 2. Έλεγχος κενού ονοματεπωνύμου
        if (fullName.isEmpty()) {
            showErrorMessage("Παρακαλώ συμπληρώστε το ονοματεπώνυμο του σπουδαστή.");
            nameField.requestFocusInWindow();
            return;
        }

        // 3. Έλεγχος συμπλήρωσης των δύο βαθμών
        if (grade1Text.isEmpty() || grade2Text.isEmpty()) {
            showErrorMessage("Παρακαλώ συμπληρώστε και τους δύο βαθμούς.");
            return;
        }

        // 4. Μετατροπή των βαθμών σε αριθμούς (try-catch για μη έγκυρες τιμές)
        double grade1;
        double grade2;
        try {
            grade1 = parseGrade(grade1Text);
            grade2 = parseGrade(grade2Text);
        } catch (NumberFormatException ex) {
            showErrorMessage("Οι βαθμοί πρέπει να είναι έγκυρες αριθμητικές τιμές.");
            return;
        }

        // 5. Έλεγχος ορίων βαθμολογίας (0 έως 10)
        if (!isValidGrade(grade1) || !isValidGrade(grade2)) {
            showErrorMessage("Κάθε βαθμός πρέπει να βρίσκεται μεταξύ 0 και 10.");
            return;
        }

        // 6. Έλεγχος διπλής καταχώρισης
        if (findStudentByName(fullName) != null) {
            showErrorMessage("Υπάρχει ήδη καταχωρισμένος σπουδαστής με αυτό το ονοματεπώνυμο.");
            return;
        }

        // 7. Δημιουργία του αντικειμένου και προσθήκη στη συλλογή
        Student student = new Student(fullName, grade1, grade2);
        students.add(student);

        // 8. Ενημέρωση του πίνακα και των στατιστικών
        refreshTable();
        updateStatistics();
        clearFields();
    }

    /**
     * Αναζήτηση σπουδαστή με βάση το ονοματεπώνυμο.
     * Η αναζήτηση δεν μεταβάλλει κανένα δεδομένο.
     */
    private void searchStudent() {
        String fullName = normalizeName(nameField.getText());

        if (fullName.isEmpty()) {
            showInfoMessage("Εισαγάγετε το ονοματεπώνυμο του σπουδαστή που θέλετε να αναζητήσετε.",
                    "Αναζήτηση");
            nameField.requestFocusInWindow();
            return;
        }

        Student found = findStudentByName(fullName);
        if (found == null) {
            studentTable.clearSelection();
            showInfoMessage("Δεν βρέθηκε σπουδαστής με το συγκεκριμένο ονοματεπώνυμο.",
                    "Αναζήτηση");
            return;
        }

        // Επιλογή της αντίστοιχης γραμμής και κύλιση ώστε να είναι ορατή
        int row = students.indexOf(found);
        int viewRow = studentTable.convertRowIndexToView(row);
        studentTable.setRowSelectionInterval(viewRow, viewRow);
        studentTable.scrollRectToVisible(studentTable.getCellRect(viewRow, 0, true));

        // Συμπλήρωση των πεδίων με τα στοιχεία που βρέθηκαν
        nameField.setText(found.getFullName());
        grade1Field.setText(formatGrade(found.getGrade1()));
        grade2Field.setText(formatGrade(found.getGrade2()));

        String message = "Ο σπουδαστής εντοπίστηκε.\n\n"
                + "Ονοματεπώνυμο: " + found.getFullName() + "\n"
                + "Βαθμός 1: " + formatGrade(found.getGrade1()) + "\n"
                + "Βαθμός 2: " + formatGrade(found.getGrade2()) + "\n"
                + "Μέσος όρος: " + formatAverage(found.getAverage()) + "\n"
                + "Επίδοση: " + found.getPerformance();
        showInfoMessage(message, "Αποτέλεσμα αναζήτησης");
    }

    /**
     * Διαγραφή του σπουδαστή που έχει επιλεγεί στον πίνακα,
     * μετά από επιβεβαίωση του χρήστη.
     */
    private void deleteStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            showErrorMessage("Παρακαλώ επιλέξτε έναν σπουδαστή από τον πίνακα.");
            return;
        }

        // Μετατροπή της γραμμής του πίνακα στη θέση του σπουδαστή στη συλλογή
        int index = studentTable.convertRowIndexToModel(selectedRow);
        Student student = students.get(index);

        Object[] options = {"Ναι", "Όχι"};
        int answer = JOptionPane.showOptionDialog(this,
                "Είστε βέβαιοι ότι θέλετε να διαγράψετε τον σπουδαστή "
                        + student.getFullName() + ";",
                "Επιβεβαίωση διαγραφής",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null, options, options[1]);

        // Αν ο χρήστης δεν πατήσει «Ναι», δεν γίνεται καμία αλλαγή
        if (answer != 0) {
            return;
        }

        students.remove(student);
        refreshTable();
        updateStatistics();
        clearFields();
    }

    /**
     * Καθαρίζει μόνο τα πεδία της φόρμας και την επιλογή του πίνακα.
     * Οι καταχωρισμένοι σπουδαστές ΔΕΝ διαγράφονται.
     */
    private void clearFields() {
        nameField.setText("");
        grade1Field.setText("");
        grade2Field.setText("");
        studentTable.clearSelection();
        nameField.requestFocusInWindow();
    }

    // =====================================================================
    //  Ενημέρωση πίνακα και στατιστικών
    // =====================================================================

    /**
     * Ξαναγεμίζει τον πίνακα από τη συλλογή students.
     * Οι γραμμές του μοντέλου αφαιρούνται μόνο για να ξαναχτιστεί η εμφάνιση·
     * τα πραγματικά δεδομένα παραμένουν στο ArrayList.
     */
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Student student : students) {
            Object[] row = {
                student.getFullName(),
                formatGrade(student.getGrade1()),
                formatGrade(student.getGrade2()),
                formatAverage(student.getAverage()),
                student.getPerformance()
            };
            tableModel.addRow(row);
        }
    }

    /**
     * Υπολογίζει και εμφανίζει το πλήθος των σπουδαστών και τον
     * γενικό μέσο όρο του τμήματος (από τους πραγματικούς μέσους όρους).
     */
    private void updateStatistics() {
        int count = students.size();
        totalStudentsLabel.setText("Συνολικός αριθμός σπουδαστών: " + count);

        // Χωρίς σπουδαστές δεν γίνεται διαίρεση με το μηδέν
        if (count == 0) {
            classAverageLabel.setText("Γενικός μέσος όρος τμήματος: —");
            statusLabel.setText("Δεν υπάρχουν καταχωρισμένοι σπουδαστές.");
            return;
        }

        double sum = 0;
        int passed = 0;
        for (Student student : students) {
            sum = sum + student.getAverage();
            if (student.hasPassed()) {
                passed++;
            }
        }
        double classAverage = sum / count;

        classAverageLabel.setText("Γενικός μέσος όρος τμήματος: " + formatAverage(classAverage));
        statusLabel.setText("Επιτυχόντες: " + passed + " από " + count);
    }

    // =====================================================================
    //  Βοηθητικές μέθοδοι ελέγχου και μορφοποίησης
    // =====================================================================

    /**
     * Αναζητά στη συλλογή σπουδαστή με το ίδιο ονοματεπώνυμο,
     * χωρίς διάκριση πεζών/κεφαλαίων και τόνων. Επιστρέφει null αν δεν βρεθεί.
     */
    private Student findStudentByName(String fullName) {
        String searchKey = createComparisonKey(fullName);
        for (Student student : students) {
            if (createComparisonKey(student.getFullName()).equals(searchKey)) {
                return student;
            }
        }
        return null;
    }

    /**
     * Δημιουργεί μια μορφή του ονόματος κατάλληλη για σύγκριση:
     * χωρίς περιττά κενά, χωρίς τόνους/διαλυτικά και με πεζά γράμματα.
     * Έτσι τα «Ελένη Ιωάννου», «ελένη ιωάννου» και «ΕΛΕΝΗ ΙΩΑΝΝΟΥ» θεωρούνται ίδια.
     */
    private String createComparisonKey(String name) {
        String withoutAccents = Normalizer.normalize(normalizeName(name), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return withoutAccents.toLowerCase(Locale.forLanguageTag("el-GR")).replace('ς', 'σ');
    }

    /**
     * Αφαιρεί τα κενά στην αρχή/τέλος και αντικαθιστά τα πολλαπλά
     * συνεχόμενα κενά με ένα.
     */
    private String normalizeName(String text) {
        return text.trim().replaceAll("\\s+", " ");
    }

    /**
     * Μετατρέπει το κείμενο ενός βαθμού σε double.
     * Δέχεται δεκαδικό με τελεία ή κόμμα (π.χ. 8.5 ή 8,5).
     * Πετάει NumberFormatException για μη έγκυρη μορφή (π.χ. abc, 7α, 8.5.2).
     */
    private double parseGrade(String text) {
        String value = text.trim().replace(',', '.');

        // Επιτρέπονται μόνο ψηφία, ένα πρόσημο «-» στην αρχή και μία τελεία
        int separators = 0;
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '.') {
                separators++;
            } else if (ch == '-' && i == 0) {
                continue;
            } else if (ch < '0' || ch > '9') {
                throw new NumberFormatException("Μη έγκυρος χαρακτήρας: " + ch);
            }
        }
        if (separators > 1) {
            throw new NumberFormatException("Πολλαπλοί δεκαδικοί διαχωριστές");
        }

        return Double.parseDouble(value);
    }

    /**
     * Ένας βαθμός είναι έγκυρος όταν είναι πεπερασμένος αριθμός
     * (όχι NaN ή Infinity) και βρίσκεται στο διάστημα [0, 10].
     */
    private boolean isValidGrade(double grade) {
        return Double.isFinite(grade) && grade >= 0 && grade <= 10;
    }

    private String formatAverage(double value) {
        return averageFormat.format(value);
    }

    private String formatGrade(double value) {
        return gradeFormat.format(value);
    }

    private void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Σφάλμα καταχώρισης",
                JOptionPane.ERROR_MESSAGE);
    }

    private void showInfoMessage(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title,
                JOptionPane.INFORMATION_MESSAGE);
    }

    // =====================================================================
    //  Renderers του πίνακα
    // =====================================================================

    /**
     * Renderer κελιών: κεντράρει τις αριθμητικές στήλες, εναλλάσσει
     * διακριτικά το φόντο των γραμμών και χρωματίζει τη στήλη «Επίδοση».
     */
    private class StudentCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);

            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setFont(TABLE_FONT);

            if (column == 0) {
                setHorizontalAlignment(SwingConstants.LEFT);
            } else {
                setHorizontalAlignment(SwingConstants.CENTER);
            }

            if (isSelected) {
                setBackground(ROW_SELECTED);
            } else if (row % 2 == 1) {
                setBackground(ROW_STRIPE);
            } else {
                setBackground(SURFACE_WHITE);
            }

            // Πράσινο για επιτυχή, κόκκινο για μη επιτυχή επίδοση
            if (column == 4 && value != null) {
                setFont(TABLE_FONT.deriveFont(Font.BOLD));
                if ("Επιτυχής".equals(value)) {
                    setForeground(SUCCESS_GREEN);
                } else {
                    setForeground(FAILURE_RED);
                }
            } else {
                setForeground(TEXT_PRIMARY);
            }
            return this;
        }
    }

    /**
     * Renderer επικεφαλίδας: ανοιχτό φόντο, έντονη γραφή, κεντραρισμένοι τίτλοι.
     */
    private class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setFont(TABLE_FONT.deriveFont(Font.BOLD));
            setForeground(PRIMARY_BLUE);
            setBackground(new Color(0xE9EEF3));
            setOpaque(true);
            setHorizontalAlignment(column == 0 ? SwingConstants.LEFT : SwingConstants.CENTER);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 1, BORDER_COLOR),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }
}
