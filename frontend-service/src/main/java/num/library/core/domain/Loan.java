package num.library.core.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Loan {

    private int id;
    private int userId;
    private int bookId;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private String status;
    private String bookTitle;
    private String userName;
    private String studentId;

    private static final int LOAN_DAYS     = 3;
    private static final double FINE_PER_DAY = 500.0;
    private static final int MAX_LOANS     = 3;

    public Loan() {}

    public Loan(int id, int userId, int bookId, LocalDate borrowDate) {
        this.id = id;
        this.userId = userId;
        this.bookId = bookId;
        this.borrowDate = borrowDate;
        this.dueDate = borrowDate.plusDays(LOAN_DAYS);
        this.status = LoanStatus.ACTIVE;
    }

    public double calculateFine() {
        LocalDate checkDate = (returnDate != null) ? returnDate : LocalDate.now();
        long overdueDays = ChronoUnit.DAYS.between(dueDate, checkDate);
        return (overdueDays > 0) ? overdueDays * FINE_PER_DAY : 0;
    }

    public long getOverdueDays() {
        LocalDate checkDate = (returnDate != null) ? returnDate : LocalDate.now();
        long days = ChronoUnit.DAYS.between(dueDate, checkDate);
        return Math.max(0, days);
    }

    public boolean isOverdue() {
        if (returnDate != null) return false;
        return LocalDate.now().isAfter(dueDate);
    }

    public boolean isActive() { return LoanStatus.ACTIVE.equals(status); }
    public boolean isReturned() { return LoanStatus.RETURNED.equals(status); }

    public static int getLoanDays()     { return LOAN_DAYS; }
    public static double getFinePerDay() { return FINE_PER_DAY; }
    public static int getMaxLoans()     { return MAX_LOANS; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public void setBorrowDate(LocalDate borrowDate) { this.borrowDate = borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
}
