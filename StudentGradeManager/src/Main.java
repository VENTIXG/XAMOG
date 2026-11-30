import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Σημείο εισόδου της εφαρμογής.
 * Δημιουργεί το κύριο παράθυρο στο Event Dispatch Thread της Swing.
 */
public class Main {

    public static void main(String[] args) {
        // Ελληνικά κείμενα στα κουμπιά των τυποποιημένων παραθύρων μηνυμάτων
        UIManager.put("OptionPane.okButtonText", "Εντάξει");
        UIManager.put("OptionPane.yesButtonText", "Ναι");
        UIManager.put("OptionPane.noButtonText", "Όχι");
        UIManager.put("OptionPane.cancelButtonText", "Ακύρωση");

        // Η δημιουργία του γραφικού περιβάλλοντος γίνεται στο Event Dispatch Thread
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                StudentGradeManager window = new StudentGradeManager();
                window.setVisible(true);
            }
        });
    }
}
