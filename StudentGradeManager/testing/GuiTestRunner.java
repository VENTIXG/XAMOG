import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Window;
import java.awt.event.InputEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Βοηθητικό εργαλείο ελέγχου (ΔΕΝ αποτελεί μέρος της εφαρμογής).
 * Εκκινεί την πραγματική εφαρμογή μέσω Main.main(), πατά τα πραγματικά
 * κουμπιά, διαβάζει τα πραγματικά μηνύματα JOptionPane, τον πίνακα και
 * τις ετικέτες στατιστικών, και καταγράφει PASS/FAIL για κάθε δοκιμή.
 *
 * Χρήση: java -cp out;testing/out GuiTestRunner <main|edge|restart> <results-file> <screenshots-dir>
 */
public class GuiTestRunner {

    private static PrintWriter out;
    private static String screenshotDir;
    private static JFrame frame;
    private static Robot robot;
    private static int passCount = 0;
    private static int failCount = 0;

    public static void main(String[] args) throws Exception {
        String mode = args[0];
        out = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(args[1], true), StandardCharsets.UTF_8), true);
        screenshotDir = args[2];
        robot = new Robot();

        // Στο Xvfb δεν υπάρχει window manager· η Swing σχεδιάζει η ίδια τη γραμμή τίτλου
        JFrame.setDefaultLookAndFeelDecorated(true);
        JDialog.setDefaultLookAndFeelDecorated(true);

        Main.main(new String[0]);
        frame = waitForFrame();
        pause(800);

        if (mode.equals("main")) {
            runMainScenario();
        } else if (mode.equals("edge")) {
            runEdgeScenario();
        } else if (mode.equals("restart")) {
            runRestartScenario();
        }

        System.out.println("PASS=" + passCount + " FAIL=" + failCount);
        out.close();
        System.exit(failCount == 0 ? 0 : 1);
    }

    // =====================================================================
    //  Σενάριο 1: βασική ροή, σφάλματα, αναζήτηση, διαγραφή, screenshots
    // =====================================================================
    private static void runMainScenario() throws Exception {
        // TC-01
        boolean ok = rowCount() == 0 && text("nameField").isEmpty()
                && text("grade1Field").isEmpty() && text("grade2Field").isEmpty()
                && label("totalStudentsLabel").equals("Συνολικός αριθμός σπουδαστών: 0")
                && label("classAverageLabel").equals("Γενικός μέσος όρος τμήματος: —")
                && label("statusLabel").equals("Δεν υπάρχουν καταχωρισμένοι σπουδαστές.")
                && !dialogOpen();
        record("TC-01", "Αρχική εκκίνηση",
                "Κενά πεδία, κενός πίνακας, πλήθος 0, Γενικός Μ.Ο. —",
                "γραμμές=" + rowCount() + "; " + label("totalStudentsLabel") + "; "
                        + label("classAverageLabel") + "; " + label("statusLabel"), ok);
        screenshot("01_Initial_Interface.png");

        // TC-02 .. TC-04
        registerAndCheck("TC-02", "Καταχώριση πρώτου σπουδαστή", "Μαρία Παπαδοπούλου", "7", "9",
                "8,00", "Επιτυχής", 1, "8,00");
        registerAndCheck("TC-03", "Καταχώριση δεύτερου σπουδαστή", "Γιώργος Νικολάου", "4", "5",
                "4,50", "Μη επιτυχής", 2, "6,25");
        registerAndCheck("TC-04", "Καταχώριση τρίτου σπουδαστή", "Ελένη Ιωάννου", "8", "10",
                "9,00", "Επιτυχής", 3, "7,17");
        screenshot("02_Student_Records.png");

        // TC-09 .. TC-17: λανθασμένες εισαγωγές -> απόρριψη, τα δεδομένα μένουν ίδια
        expectRejected("TC-09", "Κενό ονοματεπώνυμο (μόνο κενά)", "   ", "7", "8",
                "Παρακαλώ συμπληρώστε το ονοματεπώνυμο του σπουδαστή.");
        expectRejected("TC-10", "Κενός πρώτος βαθμός", "Νίκος Δημητρίου", "", "8",
                "Παρακαλώ συμπληρώστε και τους δύο βαθμούς.");
        expectRejected("TC-11", "Κενός δεύτερος βαθμός", "Νίκος Δημητρίου", "7", "",
                "Παρακαλώ συμπληρώστε και τους δύο βαθμούς.");
        String[] nonNumeric = {"abc", "test", "δέκα", "7α", "8.5.2", "8,5,2", "1e1", "7d"};
        for (String bad : nonNumeric) {
            expectRejected("TC-12", "Μη αριθμητικός βαθμός «" + bad + "»", "Νίκος Δημητρίου", bad, "8",
                    "Οι βαθμοί πρέπει να είναι έγκυρες αριθμητικές τιμές.");
        }
        for (String bad : new String[] {"-1", "-0.5"}) {
            expectRejected("TC-13", "Αρνητικός βαθμός «" + bad + "»", "Νίκος Δημητρίου", "7", bad,
                    "Κάθε βαθμός πρέπει να βρίσκεται μεταξύ 0 και 10.");
        }
        for (String bad : new String[] {"10.1", "11", "100", "12"}) {
            expectRejected("TC-14", "Βαθμός μεγαλύτερος του 10 «" + bad + "»", "Νίκος Δημητρίου", bad, "8",
                    "Κάθε βαθμός πρέπει να βρίσκεται μεταξύ 0 και 10.");
        }
        for (String bad : new String[] {"NaN", "Infinity", "-Infinity"}) {
            expectRejected("TC-15", "Μη πεπερασμένη τιμή «" + bad + "»", "Νίκος Δημητρίου", bad, "8",
                    "Οι βαθμοί πρέπει να είναι έγκυρες αριθμητικές τιμές.");
        }
        expectRejected("TC-16", "Διπλότυπο ονοματεπώνυμο", "Μαρία Παπαδοπούλου", "5", "6",
                "Υπάρχει ήδη καταχωρισμένος σπουδαστής με αυτό το ονοματεπώνυμο.");
        expectRejected("TC-17", "Διπλότυπο με πεζά και επιπλέον κενά", "  μαρία    παπαδοπούλου ", "5", "6",
                "Υπάρχει ήδη καταχωρισμένος σπουδαστής με αυτό το ονοματεπώνυμο.");

        expectRejected("TC-17b", "Διπλότυπο με κεφαλαία χωρίς τόνους", "ΜΑΡΙΑ ΠΑΠΑΔΟΠΟΥΛΟΥ", "5", "6",
                "Υπάρχει ήδη καταχωρισμένος σπουδαστής με αυτό το ονοματεπώνυμο.");

        // Screenshot 04: πραγματική προσπάθεια καταχώρισης με βαθμό 12 (το μήνυμα παραμένει ανοιχτό)
        clickClear();
        setText("nameField", "Κώστας Αντωνίου");
        setText("grade1Field", "12");
        setText("grade2Field", "8");
        click("Καταχώριση");
        JDialog errorDialog = waitForDialog();
        pause(500);
        screenshot("04_Validation_Error.png");
        closeDialog(errorDialog, "Εντάξει");
        clickClear();

        // TC-18: επιτυχημένη αναζήτηση
        setText("nameField", "Μαρία Παπαδοπούλου");
        click("Αναζήτηση");
        JDialog searchDialog = waitForDialog();
        String searchMsg = dialogMessage(searchDialog);
        int selected = selectedRow();
        pause(500);
        screenshot("03_Student_Search.png");
        closeDialog(searchDialog, "Εντάξει");
        String expectedSearch = "Ο σπουδαστής εντοπίστηκε.\n\nΟνοματεπώνυμο: Μαρία Παπαδοπούλου\n"
                + "Βαθμός 1: 7\nΒαθμός 2: 9\nΜέσος όρος: 8,00\nΕπίδοση: Επιτυχής";
        ok = searchMsg.equals(expectedSearch) && selected == 0 && rowCount() == 3
                && text("grade1Field").equals("7") && text("grade2Field").equals("9")
                && label("classAverageLabel").endsWith("7,17");
        record("TC-18", "Επιτυχημένη αναζήτηση «Μαρία Παπαδοπούλου»",
                "Σωστά στοιχεία, επιλογή γραμμής 1, συμπλήρωση πεδίων, καμία μεταβολή δεδομένων",
                "μήνυμα=[" + searchMsg.replace("\n", " / ") + "]; επιλεγμένη γραμμή=" + (selected + 1)
                        + "; πεδία=" + text("grade1Field") + "," + text("grade2Field")
                        + "; γραμμές=" + rowCount() + "; " + label("classAverageLabel"), ok);

        // Αναζήτηση με διαφορετικά κεφαλαία/κενά και χωρίς βαθμούς
        clickClear();
        setText("nameField", "  ΕΛΕΝΗ   ιωάννου ");
        click("Αναζήτηση");
        searchDialog = waitForDialog();
        searchMsg = dialogMessage(searchDialog);
        selected = selectedRow();
        closeDialog(searchDialog, "Εντάξει");
        ok = searchMsg.startsWith("Ο σπουδαστής εντοπίστηκε.") && searchMsg.contains("Ελένη Ιωάννου")
                && selected == 2;
        record("TC-18b", "Αναζήτηση χωρίς διάκριση πεζών/κεφαλαίων («  ΕΛΕΝΗ   ιωάννου »), κενά πεδία βαθμών",
                "Εντοπισμός της Ελένης Ιωάννου, επιλογή γραμμής 3",
                "μήνυμα ξεκινά «" + firstLine(searchMsg) + "»; επιλεγμένη γραμμή=" + (selected + 1), ok);

        // TC-19
        clickClear();
        setText("nameField", "Πέτρος Ανδρέου");
        String msg = clickAndReadDialog("Αναζήτηση", "Εντάξει");
        ok = msg.equals("Δεν βρέθηκε σπουδαστής με το συγκεκριμένο ονοματεπώνυμο.") && rowCount() == 3;
        record("TC-19", "Αποτυχημένη αναζήτηση", "Μήνυμα «Δεν βρέθηκε σπουδαστής...»",
                "μήνυμα=[" + msg + "]; γραμμές=" + rowCount(), ok);

        // TC-20
        clickClear();
        msg = clickAndReadDialog("Αναζήτηση", "Εντάξει");
        ok = msg.equals("Εισαγάγετε το ονοματεπώνυμο του σπουδαστή που θέλετε να αναζητήσετε.");
        record("TC-20", "Αναζήτηση κενού ονόματος", "Μήνυμα «Εισαγάγετε το ονοματεπώνυμο...»",
                "μήνυμα=[" + msg + "]", ok);

        // TC-25: καθαρισμός φόρμας
        setText("nameField", "Κάτι");
        setText("grade1Field", "5");
        setText("grade2Field", "6");
        selectRow(1);
        click("Καθαρισμός");
        idle();
        ok = text("nameField").isEmpty() && text("grade1Field").isEmpty() && text("grade2Field").isEmpty()
                && selectedRow() == -1 && rowCount() == 3
                && label("totalStudentsLabel").endsWith(": 3") && label("classAverageLabel").endsWith("7,17");
        record("TC-25", "Καθαρισμός φόρμας", "Κενά πεδία, καμία επιλογή, διατήρηση 3 εγγραφών και Μ.Ο. 7,17",
                "πεδία κενά=" + text("nameField").isEmpty() + "; επιλογή=" + selectedRow()
                        + "; γραμμές=" + rowCount() + "; " + label("classAverageLabel"), ok);

        // TC-26: διπλό κλικ σε κελί βαθμού και προσπάθεια πληκτρολόγησης
        JTable table = (JTable) find("studentTable");
        Rectangle cell = onEdt(() -> table.getCellRect(0, 1, true));
        Point origin = onEdt(() -> table.getLocationOnScreen());
        robot.mouseMove(origin.x + cell.x + cell.width / 2, origin.y + cell.y + cell.height / 2);
        pause(200);
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
        pause(400);
        robot.keyPress(java.awt.event.KeyEvent.VK_1);
        robot.keyRelease(java.awt.event.KeyEvent.VK_1);
        pause(400);
        boolean editing = onEdt(() -> table.isEditing());
        boolean anyEditable = false;
        for (int r = 0; r < rowCount(); r++) {
            for (int c = 0; c < 5; c++) {
                final int rr = r;
                final int cc = c;
                if (onEdt(() -> table.isCellEditable(rr, cc) || table.editCellAt(rr, cc))) {
                    anyEditable = true;
                }
            }
        }
        String cellValue = onEdt(() -> String.valueOf(table.getValueAt(0, 1)));
        ok = !editing && !anyEditable && cellValue.equals("7");
        record("TC-26", "Επεξεργασία κελιών (διπλό κλικ + πληκτρολόγηση)", "Τα κελιά δεν είναι επεξεργάσιμα",
                "isEditing=" + editing + "; επεξεργάσιμο κελί=" + anyEditable + "; τιμή κελιού=" + cellValue, ok);
        clickClear();

        // TC-21: διαγραφή χωρίς επιλογή
        msg = clickAndReadDialog("Διαγραφή", "Εντάξει");
        ok = msg.equals("Παρακαλώ επιλέξτε έναν σπουδαστή από τον πίνακα.") && rowCount() == 3;
        record("TC-21", "Διαγραφή χωρίς επιλογή", "Μήνυμα «Παρακαλώ επιλέξτε...», καμία διαγραφή",
                "μήνυμα=[" + msg + "]; γραμμές=" + rowCount(), ok);

        // TC-22: ακύρωση διαγραφής
        selectRow(1);
        msg = clickAndReadDialog("Διαγραφή", "Όχι");
        ok = msg.equals("Είστε βέβαιοι ότι θέλετε να διαγράψετε τον σπουδαστή Γιώργος Νικολάου;")
                && rowCount() == 3 && label("classAverageLabel").endsWith("7,17");
        record("TC-22", "Ακύρωση διαγραφής (Όχι)", "Διατήρηση 3 εγγραφών και Μ.Ο. 7,17",
                "μήνυμα=[" + msg + "]; γραμμές=" + rowCount() + "; " + label("classAverageLabel"), ok);

        // TC-23: επιτυχημένη διαγραφή του Γιώργου Νικολάου
        selectRow(1);
        msg = clickAndReadDialog("Διαγραφή", "Ναι");
        ok = rowCount() == 2 && cellText(0, 0).equals("Μαρία Παπαδοπούλου")
                && cellText(1, 0).equals("Ελένη Ιωάννου")
                && label("totalStudentsLabel").equals("Συνολικός αριθμός σπουδαστών: 2")
                && label("classAverageLabel").equals("Γενικός μέσος όρος τμήματος: 8,50");
        record("TC-23", "Επιτυχημένη διαγραφή «Γιώργος Νικολάου»", "Παραμένουν Μαρία και Ελένη, πλήθος 2, Μ.Ο. 8,50",
                "γραμμές=" + rowCount() + " [" + cellText(0, 0) + ", " + cellText(1, 0) + "]; "
                        + label("totalStudentsLabel") + "; " + label("classAverageLabel"), ok);
        pause(300);
        screenshot("05_Delete_Student.png");

        // TC-27: αλλαγή μεγέθους παραθύρου
        String sizes = "";
        ok = true;
        int[][] testSizes = {{850, 550}, {700, 400}, {1400, 900}, {1000, 650}};
        for (int[] s : testSizes) {
            final int w = s[0];
            final int h = s[1];
            SwingUtilities.invokeAndWait(() -> {
                frame.setSize(w, h);
                frame.validate();
            });
            pause(500);
            Dimension actual = onEdt(() -> frame.getSize());
            boolean layoutOk = componentsInsideAndVisible();
            sizes += w + "x" + h + "→" + actual.width + "x" + actual.height + (layoutOk ? " OK" : " ΠΡΟΒΛΗΜΑ") + "; ";
            ok = ok && layoutOk && actual.width >= 850 && actual.height >= 550;
            if (w == 850) {
                screenshot("../testing/resize_850x550.png");
            }
        }
        record("TC-27", "Αλλαγή μεγέθους παραθύρου (850x550, 700x400, 1400x900)",
                "Ελάχιστο 850x550, όλα τα στοιχεία ορατά χωρίς επικαλύψεις", sizes.trim(), ok);
    }

    // =====================================================================
    //  Σενάριο 2: οριακές τιμές, δεκαδικοί, διαγραφή όλων, διαδοχική χρήση
    // =====================================================================
    private static void runEdgeScenario() throws Exception {
        registerAndCheck("TC-05", "Οριακή επιτυχία (0 και 10)", "Οριακός Α", "0", "10",
                "5,00", "Επιτυχής", 1, "5,00");
        registerAndCheck("TC-06", "Ελάχιστη βαθμολογία (0 και 0)", "Ελάχιστος Β", "0", "0",
                "0,00", "Μη επιτυχής", 2, "2,50");
        registerAndCheck("TC-07", "Μέγιστη βαθμολογία (10 και 10)", "Μέγιστος Γ", "10", "10",
                "10,00", "Επιτυχής", 3, "5,00");
        registerAndCheck("TC-08", "Δεκαδικοί βαθμοί (7,5 και 8.5)", "Δεκαδικός Δ", "7,5", "8.5",
                "8,00", "Επιτυχής", 4, "5,75");
        registerAndCheck("TC-08b", "Δεκαδικοί βαθμοί (9,25 και 9.25)", "Δεκαδικός Ε", "9,25", "9.25",
                "9,25", "Επιτυχής", 5, "6,45");
        registerAndCheck("TC-29", "Μη στρογγυλοποιημένη επίδοση (4,999 και 4,999)", "Οριακός Ζ", "4,999", "4,999",
                "5,00", "Μη επιτυχής", 6, "6,21");

        // TC-24: διαγραφή όλων των εγγραφών, μέχρι και της τελευταίας
        while (rowCount() > 0) {
            selectRow(0);
            clickAndReadDialog("Διαγραφή", "Ναι");
        }
        boolean ok = rowCount() == 0
                && label("totalStudentsLabel").equals("Συνολικός αριθμός σπουδαστών: 0")
                && label("classAverageLabel").equals("Γενικός μέσος όρος τμήματος: —")
                && label("statusLabel").equals("Δεν υπάρχουν καταχωρισμένοι σπουδαστές.")
                && !label("classAverageLabel").contains("NaN") && !label("classAverageLabel").contains("Infinity");
        record("TC-24", "Διαγραφή όλων των εγγραφών (6 διαδοχικές διαγραφές)",
                "Κενός πίνακας, πλήθος 0, Γενικός Μ.Ο. —, χωρίς NaN/Infinity",
                "γραμμές=" + rowCount() + "; " + label("totalStudentsLabel") + "; " + label("classAverageLabel")
                        + "; " + label("statusLabel"), ok);

        // TC-30: διαδοχική χρήση με ανεξάρτητο υπολογισμό του αναμενόμενου αποτελέσματος
        List<String> names = new ArrayList<String>();
        List<Double> averages = new ArrayList<Double>();
        java.util.Random random = new java.util.Random(2026);
        boolean allOk = true;
        int operations = 0;
        int counter = 1;
        for (int step = 0; step < 60; step++) {
            int action = random.nextInt(4);
            if (action <= 1 || names.isEmpty()) {
                // Καταχώριση
                String name = "Σπουδαστής " + counter++;
                int g1 = random.nextInt(11);
                int g2 = random.nextInt(11);
                setText("nameField", name);
                setText("grade1Field", String.valueOf(g1));
                setText("grade2Field", String.valueOf(g2));
                click("Καταχώριση");
                idle();
                if (dialogOpen()) {
                    allOk = false;
                    closeDialog(waitForDialog(), "Εντάξει");
                }
                names.add(name);
                averages.add((g1 + g2) / 2.0);
            } else if (action == 2) {
                // Αναζήτηση υπάρχοντος σπουδαστή
                int i = random.nextInt(names.size());
                setText("nameField", names.get(i));
                String m = clickAndReadDialog("Αναζήτηση", "Εντάξει");
                if (!m.contains(names.get(i)) || selectedRow() != i) {
                    allOk = false;
                }
                clickClear();
            } else {
                // Διαγραφή τυχαίας γραμμής
                int i = random.nextInt(names.size());
                selectRow(i);
                String m = clickAndReadDialog("Διαγραφή", "Ναι");
                if (!m.contains(names.get(i))) {
                    allOk = false;
                }
                names.remove(i);
                averages.remove(i);
            }
            operations++;

            // Σύγκριση πίνακα με την αναμενόμενη κατάσταση
            if (rowCount() != names.size()) {
                allOk = false;
            }
            for (int r = 0; r < names.size() && r < rowCount(); r++) {
                if (!cellText(r, 0).equals(names.get(r))) {
                    allOk = false;
                }
            }
            String expectedAvg = "—";
            if (!averages.isEmpty()) {
                double sum = 0;
                for (double a : averages) {
                    sum += a;
                }
                expectedAvg = new java.text.DecimalFormat("0.00",
                        new java.text.DecimalFormatSymbols(java.util.Locale.GERMANY)).format(sum / averages.size());
            }
            if (!label("classAverageLabel").equals("Γενικός μέσος όρος τμήματος: " + expectedAvg)
                    || !label("totalStudentsLabel").equals("Συνολικός αριθμός σπουδαστών: " + names.size())) {
                allOk = false;
            }
        }
        record("TC-30", "Διαδοχική χρήση (" + operations + " τυχαίες καταχωρίσεις/αναζητήσεις/διαγραφές)",
                "Καμία εξαίρεση, πίνακας = αναμενόμενη λίστα, σωστό πλήθος και Μ.Ο. μετά από κάθε βήμα",
                "τελικές γραμμές=" + rowCount() + " (αναμενόμενες " + names.size() + "); "
                        + label("classAverageLabel") + "; όλοι οι ενδιάμεσοι έλεγχοι="
                        + (allOk ? "σωστοί" : "ΑΠΟΚΛΙΣΗ"), allOk);
    }

    // =====================================================================
    //  Σενάριο 3: επανεκκίνηση (νέα JVM)
    // =====================================================================
    private static void runRestartScenario() throws Exception {
        boolean ok = rowCount() == 0 && label("totalStudentsLabel").endsWith(": 0")
                && label("classAverageLabel").endsWith("—");
        record("TC-28", "Επανεκκίνηση εφαρμογής (νέα εκτέλεση JVM μετά τα προηγούμενα σενάρια)",
                "Καμία παλαιά εγγραφή", "γραμμές=" + rowCount() + "; " + label("totalStudentsLabel")
                        + "; " + label("classAverageLabel"), ok);
    }

    // =====================================================================
    //  Βοηθητικές μέθοδοι
    // =====================================================================

    private static void registerAndCheck(String id, String desc, String name, String g1, String g2,
            String avg, String perf, int expectedCount, String classAvg) throws Exception {
        setText("nameField", name);
        setText("grade1Field", g1);
        setText("grade2Field", g2);
        click("Καταχώριση");
        idle();
        String dialog = "";
        if (dialogOpen()) {
            JDialog d = waitForDialog();
            dialog = dialogMessage(d);
            closeDialog(d, "Εντάξει");
        }
        int last = rowCount() - 1;
        String row = last >= 0 ? cellText(last, 0) + " | " + cellText(last, 1) + " | " + cellText(last, 2)
                + " | " + cellText(last, 3) + " | " + cellText(last, 4) : "(κενό)";
        boolean ok = dialog.isEmpty() && rowCount() == expectedCount
                && cellText(last, 0).equals(name) && cellText(last, 3).equals(avg) && cellText(last, 4).equals(perf)
                && label("totalStudentsLabel").equals("Συνολικός αριθμός σπουδαστών: " + expectedCount)
                && label("classAverageLabel").equals("Γενικός μέσος όρος τμήματος: " + classAvg)
                && text("nameField").isEmpty() && text("grade1Field").isEmpty() && text("grade2Field").isEmpty();
        record(id, desc + ": " + name + ", " + g1 + ", " + g2,
                "Μ.Ο. " + avg + ", " + perf + ", πλήθος " + expectedCount + ", Γενικός Μ.Ο. " + classAvg
                        + ", καθαρισμός πεδίων",
                "γραμμή=[" + row + "]; " + label("totalStudentsLabel") + "; " + label("classAverageLabel")
                        + (dialog.isEmpty() ? "" : "; μήνυμα=" + dialog), ok);
    }

    private static void expectRejected(String id, String desc, String name, String g1, String g2,
            String expectedMessage) throws Exception {
        int rowsBefore = rowCount();
        String countBefore = label("totalStudentsLabel");
        String avgBefore = label("classAverageLabel");
        setText("nameField", name);
        setText("grade1Field", g1);
        setText("grade2Field", g2);
        String msg = clickAndReadDialog("Καταχώριση", "Εντάξει");
        boolean fieldsKept = text("nameField").equals(name) && text("grade1Field").equals(g1)
                && text("grade2Field").equals(g2);
        boolean ok = msg.equals(expectedMessage) && rowCount() == rowsBefore
                && label("totalStudentsLabel").equals(countBefore) && label("classAverageLabel").equals(avgBefore)
                && fieldsKept && frame.isDisplayable();
        record(id, desc, "Απόρριψη με μήνυμα «" + expectedMessage + "», αμετάβλητα δεδομένα, τα πεδία διατηρούνται",
                "μήνυμα=[" + msg + "]; γραμμές " + rowsBefore + "→" + rowCount() + "; " + label("classAverageLabel")
                        + "; πεδία διατηρήθηκαν=" + fieldsKept, ok);
        clickClear();
    }

    private static void record(String id, String desc, String expected, String actual, boolean pass) {
        if (pass) {
            passCount++;
        } else {
            failCount++;
        }
        out.println(id + "\t" + desc + "\t" + expected + "\t" + actual + "\t" + (pass ? "PASS" : "FAIL"));
        System.out.println((pass ? "PASS " : "FAIL ") + id + " " + desc + " -> " + actual);
    }

    private static JFrame waitForFrame() throws Exception {
        for (int i = 0; i < 100; i++) {
            for (Frame f : Frame.getFrames()) {
                if (f instanceof JFrame && f.isShowing()) {
                    return (JFrame) f;
                }
            }
            Thread.sleep(100);
        }
        throw new IllegalStateException("Το παράθυρο δεν εμφανίστηκε");
    }

    private static Component find(String name) throws Exception {
        return onEdt(() -> findIn(frame.getContentPane(), name));
    }

    private static Component findIn(Container container, String name) {
        for (Component c : container.getComponents()) {
            if (name.equals(c.getName())) {
                return c;
            }
            if (c instanceof Container) {
                Component found = findIn((Container) c, name);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static void setText(String name, String value) throws Exception {
        JTextField field = (JTextField) find(name);
        SwingUtilities.invokeAndWait(() -> field.setText(value));
    }

    private static String text(String name) throws Exception {
        JTextField field = (JTextField) find(name);
        return onEdt(() -> field.getText());
    }

    private static String label(String name) throws Exception {
        JLabel label = (JLabel) find(name);
        return onEdt(() -> label.getText());
    }

    private static int rowCount() throws Exception {
        JTable table = (JTable) find("studentTable");
        return onEdt(() -> table.getRowCount());
    }

    private static int selectedRow() throws Exception {
        JTable table = (JTable) find("studentTable");
        return onEdt(() -> table.getSelectedRow());
    }

    private static String cellText(int row, int col) throws Exception {
        JTable table = (JTable) find("studentTable");
        return onEdt(() -> row < table.getRowCount() ? String.valueOf(table.getValueAt(row, col)) : "");
    }

    private static void selectRow(int row) throws Exception {
        // Πραγματικό κλικ του ποντικιού πάνω στη γραμμή
        JTable table = (JTable) find("studentTable");
        SwingUtilities.invokeAndWait(() -> table.scrollRectToVisible(table.getCellRect(row, 0, true)));
        pause(150);
        Rectangle cell = onEdt(() -> table.getCellRect(row, 0, true));
        Point origin = onEdt(() -> table.getLocationOnScreen());
        robot.mouseMove(origin.x + cell.x + 30, origin.y + cell.y + cell.height / 2);
        pause(100);
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
        pause(250);
        if (selectedRow() != row) {
            throw new IllegalStateException("Η γραμμή " + row + " δεν επιλέχθηκε");
        }
    }

    private static void click(String buttonName) throws Exception {
        JButton button = (JButton) find(buttonName);
        SwingUtilities.invokeLater(() -> button.doClick());
    }

    private static void clickClear() throws Exception {
        click("Καθαρισμός");
        idle();
    }

    private static String clickAndReadDialog(String buttonName, String answer) throws Exception {
        click(buttonName);
        JDialog dialog = waitForDialog();
        String message = dialogMessage(dialog);
        closeDialog(dialog, answer);
        return message;
    }

    private static boolean dialogOpen() {
        for (Window w : Window.getWindows()) {
            if (w instanceof JDialog && w.isShowing()) {
                return true;
            }
        }
        return false;
    }

    private static JDialog waitForDialog() throws Exception {
        for (int i = 0; i < 100; i++) {
            for (Window w : Window.getWindows()) {
                if (w instanceof JDialog && w.isShowing()) {
                    pause(150);
                    return (JDialog) w;
                }
            }
            Thread.sleep(50);
        }
        throw new IllegalStateException("Δεν εμφανίστηκε παράθυρο μηνύματος");
    }

    private static String dialogMessage(JDialog dialog) throws Exception {
        return onEdt(() -> {
            JOptionPane pane = findOptionPane(dialog.getContentPane());
            return pane == null ? "" : String.valueOf(pane.getMessage());
        });
    }

    private static JOptionPane findOptionPane(Container c) {
        for (Component child : c.getComponents()) {
            if (child instanceof JOptionPane) {
                return (JOptionPane) child;
            }
            if (child instanceof Container) {
                JOptionPane p = findOptionPane((Container) child);
                if (p != null) {
                    return p;
                }
            }
        }
        return null;
    }

    private static void closeDialog(JDialog dialog, String buttonText) throws Exception {
        AtomicReference<AbstractButton> ref = new AtomicReference<AbstractButton>();
        SwingUtilities.invokeAndWait(() -> ref.set(findButton(dialog.getContentPane(), buttonText)));
        if (ref.get() == null) {
            throw new IllegalStateException("Δεν βρέθηκε κουμπί «" + buttonText + "» στο μήνυμα");
        }
        SwingUtilities.invokeLater(() -> ref.get().doClick());
        for (int i = 0; i < 100 && dialog.isShowing(); i++) {
            Thread.sleep(30);
        }
        idle();
    }

    private static AbstractButton findButton(Container c, String text) {
        for (Component child : c.getComponents()) {
            if (child instanceof AbstractButton && text.equals(((AbstractButton) child).getText())) {
                return (AbstractButton) child;
            }
            if (child instanceof Container) {
                AbstractButton b = findButton((Container) child, text);
                if (b != null) {
                    return b;
                }
            }
        }
        return null;
    }

    /** Ελέγχει ότι τα βασικά στοιχεία είναι ορατά, μέσα στο παράθυρο και χωρίς επικαλύψεις. */
    private static boolean componentsInsideAndVisible() throws Exception {
        String[] names = {"nameField", "grade1Field", "grade2Field", "Καταχώριση", "Αναζήτηση",
            "Διαγραφή", "Καθαρισμός", "studentTable", "totalStudentsLabel", "classAverageLabel"};
        return onEdt(() -> {
            Container root = frame.getContentPane();
            List<Rectangle> rects = new ArrayList<Rectangle>();
            for (String n : names) {
                Component c = findIn(root, n);
                if (c == null || !c.isShowing() || c.getWidth() <= 0 || c.getHeight() <= 0) {
                    return false;
                }
                // Κανένα στοιχείο δεν πρέπει να έχει συρρικνωθεί κάτω από το προτιμώμενο μέγεθός του
                if (!n.equals("studentTable") && !n.endsWith("Label")
                        && (c.getWidth() < c.getPreferredSize().width || c.getHeight() < c.getPreferredSize().height)) {
                    return false;
                }
                Rectangle r = SwingUtilities.convertRectangle(c.getParent(), c.getBounds(), root);
                if (n.equals("studentTable")) {
                    Component viewport = c.getParent();
                    r = SwingUtilities.convertRectangle(viewport.getParent(), viewport.getBounds(), root);
                    if (r.height < 60) {
                        return false;
                    }
                }
                if (r.x < 0 || r.y < 0 || r.x + r.width > root.getWidth() || r.y + r.height > root.getHeight()) {
                    return false;
                }
                rects.add(r);
            }
            for (int i = 0; i < rects.size(); i++) {
                for (int j = i + 1; j < rects.size(); j++) {
                    if (rects.get(i).intersects(rects.get(j))) {
                        return false;
                    }
                }
            }
            return true;
        });
    }

    private static void screenshot(String fileName) throws Exception {
        idle();
        pause(300);
        Rectangle bounds = onEdt(() -> frame.getBounds());
        BufferedImage image = robot.createScreenCapture(bounds);
        ImageIO.write(image, "png", new File(screenshotDir, fileName));
    }

    private static String firstLine(String s) {
        int i = s.indexOf('\n');
        return i < 0 ? s : s.substring(0, i);
    }

    private static void idle() throws Exception {
        SwingUtilities.invokeAndWait(() -> { });
        pause(120);
        SwingUtilities.invokeAndWait(() -> { });
    }

    private static void pause(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private interface EdtCall<T> {
        T call() throws Exception;
    }

    private static <T> T onEdt(EdtCall<T> call) throws Exception {
        if (SwingUtilities.isEventDispatchThread()) {
            return call.call();
        }
        AtomicReference<T> result = new AtomicReference<T>();
        AtomicReference<Exception> error = new AtomicReference<Exception>();
        SwingUtilities.invokeAndWait(() -> {
            try {
                result.set(call.call());
            } catch (Exception e) {
                error.set(e);
            }
        });
        if (error.get() != null) {
            throw error.get();
        }
        return result.get();
    }
}
