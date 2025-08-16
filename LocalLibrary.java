import java.io.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

class LibraryRecord implements Serializable {
    String memberName;
    String bookTitle;
    LocalDate borrowDate;
    LocalDate dueDate;

    LibraryRecord(String memberName, String bookTitle, LocalDate borrowDate, LocalDate dueDate) {
        this.memberName = memberName;
        this.bookTitle = bookTitle;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
    }

    @Override
    public String toString() {
        return "Member: " + memberName +
               ", Book: " + bookTitle +
               ", Borrowed: " + borrowDate +
               ", Due: " + dueDate;
    }
}

class locallibrary {
    private static final String DATA_FILE = "library_records.dat";
    private static final double LATE_FEE_PER_DAY = 5.0;
    private static HashMap<String, LibraryRecord> records = new HashMap<>();

    public static void main(String[] args) {
        loadRecords();
        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n=== Local Library Digital Log ===");
            System.out.println("1. Borrow Book");
            System.out.println("2. Return Book");
            System.out.println("3. View All Records");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine(); // clear buffer

            switch (choice) {
                case 1 -> borrowBook(sc);
                case 2 -> returnBook(sc);
                case 3 -> viewRecords();
                case 4 -> {
                    saveRecords();
                    System.out.println("Exiting... Data saved.");
                }
                default -> System.out.println("Invalid choice.");
            }
        } while (choice != 4);

        sc.close();
    }

    private static void borrowBook(Scanner sc) {
        System.out.print("Enter Member ID: ");
        String memberId = sc.nextLine();
        System.out.print("Enter Member Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Book Title: ");
        String title = sc.nextLine();

        LocalDate borrowDate = LocalDate.now();
        LocalDate dueDate = borrowDate.plusDays(14); // 2 weeks due

        records.put(memberId, new LibraryRecord(name, title, borrowDate, dueDate));
        System.out.println("Book borrowed successfully! Due date: " + dueDate);
    }

    private static void returnBook(Scanner sc) {
        System.out.print("Enter Member ID: ");
        String memberId = sc.nextLine();

        LibraryRecord record = records.remove(memberId);
        if (record == null) {
            System.out.println("No record found for this Member ID.");
            return;
        }

        LocalDate today = LocalDate.now();
        if (today.isAfter(record.dueDate)) {
            long overdueDays = ChronoUnit.DAYS.between(record.dueDate, today);
            double fine = overdueDays * LATE_FEE_PER_DAY;
            System.out.println("Late return! Overdue by " + overdueDays + " days. Fine: ₹" + fine);
        } else {
            System.out.println("Book returned on time. Thank you!");
        }
    }

    private static void viewRecords() {
        if (records.isEmpty()) {
            System.out.println("No active borrow records.");
            return;
        }
        for (Map.Entry<String, LibraryRecord> entry : records.entrySet()) {
            System.out.println("Member ID: " + entry.getKey() + " → " + entry.getValue());
        }
    }

    private static void saveRecords() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(records);
        } catch (IOException e) {
            System.out.println("Error saving records: " + e.getMessage());
        }
    }

    private static void loadRecords() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            records = (HashMap<String, LibraryRecord>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading records: " + e.getMessage());
        }
    }
}
