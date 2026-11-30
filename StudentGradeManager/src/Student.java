/**
 * Η κλάση Student αποτελεί το μοντέλο δεδομένων ενός σπουδαστή.
 * Αποθηκεύει το ονοματεπώνυμο και τους δύο βαθμούς του σπουδαστή.
 * Ο μέσος όρος και η επίδοση δεν αποθηκεύονται, αλλά υπολογίζονται
 * κάθε φορά από τους βαθμούς, ώστε να είναι πάντα σωστοί.
 */
public class Student {

    // Ελάχιστος μέσος όρος για να χαρακτηριστεί η επίδοση επιτυχής
    public static final double PASS_LIMIT = 5.0;

    // Ιδιωτικές ιδιότητες (ενθυλάκωση): η πρόσβαση γίνεται μόνο μέσω μεθόδων
    private String fullName;
    private double grade1;
    private double grade2;

    /**
     * Κατασκευαστής (constructor): δημιουργεί έναν νέο σπουδαστή
     * με το ονοματεπώνυμο και τους δύο βαθμούς του.
     */
    public Student(String fullName, double grade1, double grade2) {
        this.fullName = fullName;
        this.grade1 = grade1;
        this.grade2 = grade2;
    }

    public String getFullName() {
        return fullName;
    }

    public double getGrade1() {
        return grade1;
    }

    public double getGrade2() {
        return grade2;
    }

    /**
     * Υπολογίζει τον αριθμητικό μέσο όρο των δύο βαθμών.
     */
    public double getAverage() {
        return (grade1 + grade2) / 2;
    }

    /**
     * Επιστρέφει τον χαρακτηρισμό της επίδοσης.
     * Ο έλεγχος γίνεται με την πραγματική τιμή του μέσου όρου
     * (όχι με τη στρογγυλοποιημένη τιμή που εμφανίζεται στον πίνακα).
     */
    public String getPerformance() {
        if (getAverage() >= PASS_LIMIT) {
            return "Επιτυχής";
        } else {
            return "Μη επιτυχής";
        }
    }

    /**
     * Επιστρέφει true όταν η επίδοση είναι επιτυχής.
     * Χρησιμοποιείται για τον χρωματισμό της στήλης «Επίδοση».
     */
    public boolean hasPassed() {
        return getAverage() >= PASS_LIMIT;
    }
}
