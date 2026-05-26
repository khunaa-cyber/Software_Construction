package num.library.adapter.persistence;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import num.library.core.domain.Loan;
import num.library.core.domain.LoanStatus;
import num.library.core.port.LoanRepository;

public class JdbcLoanRepository implements LoanRepository {

    private static final String SELECT_BASE =
            "SELECT l.*, b.title AS book_title, u.full_name AS user_name, u.student_id AS student_id "
          + "FROM loans l "
          + "JOIN books b ON l.book_id = b.id "
          + "JOIN users u ON l.user_id = u.id ";

    @Override
    public List<Loan> findAll() {
        List<Loan> loans = new ArrayList<>();
        try (Connection conn = DbConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SELECT_BASE + "ORDER BY l.id DESC")) {
            while (rs.next()) { loans.add(mapRow(rs)); }
        } catch (SQLException e) { throw new RuntimeException("Failed to fetch all loans", e); }
        return loans;
    }

    @Override
    public List<Loan> findByUserId(int userId) {
        List<Loan> loans = new ArrayList<>();
        try (Connection conn = DbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BASE + "WHERE l.user_id = ? ORDER BY l.id DESC")) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) { loans.add(mapRow(rs)); }
        } catch (SQLException e) { throw new RuntimeException("Failed to fetch loans for user: " + userId, e); }
        return loans;
    }

    @Override
    public Loan findActiveByUserAndBook(int userId, int bookId) {
        try (Connection conn = DbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BASE + "WHERE l.user_id = ? AND l.book_id = ? AND l.status = ?")) {
            ps.setInt(1, userId);
            ps.setInt(2, bookId);
            ps.setString(3, LoanStatus.ACTIVE);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { throw new RuntimeException("Failed to find active loan", e); }
        return null;
    }

    @Override
    public void save(Loan loan) {
        String sql = "INSERT INTO loans (user_id, book_id, borrow_date, due_date, status) VALUES (?,?,?,?,?)";
        try (Connection conn = DbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, loan.getUserId());
            ps.setInt(2, loan.getBookId());
            ps.setDate(3, Date.valueOf(loan.getBorrowDate()));
            ps.setDate(4, Date.valueOf(loan.getDueDate()));
            ps.setString(5, loan.getStatus());
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Failed to save loan", e); }
    }

    @Override
    public void markReturned(int loanId) {
        try (Connection conn = DbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE loans SET status = ?, return_date = ? WHERE id = ?")) {
            ps.setString(1, LoanStatus.RETURNED);
            ps.setDate(2, Date.valueOf(LocalDate.now()));
            ps.setInt(3, loanId);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Failed to mark loan as returned: " + loanId, e); }

        try (Connection conn = DbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT book_id FROM loans WHERE id = ?")) {
            ps.setInt(1, loanId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int bookId = rs.getInt("book_id");
                try (PreparedStatement ps2 = conn.prepareStatement("UPDATE books SET available_copies = available_copies + 1 WHERE id = ?")) {
                    ps2.setInt(1, bookId);
                    ps2.executeUpdate();
                }
            }
        } catch (SQLException e) { throw new RuntimeException("Failed to increment available copies for loan: " + loanId, e); }
    }

    private Loan mapRow(ResultSet rs) throws SQLException {
        Loan loan = new Loan();
        loan.setId(rs.getInt("id"));
        loan.setUserId(rs.getInt("user_id"));
        loan.setBookId(rs.getInt("book_id"));
        loan.setBorrowDate(rs.getDate("borrow_date").toLocalDate());
        loan.setDueDate(rs.getDate("due_date").toLocalDate());
        Date returnDate = rs.getDate("return_date");
        if (returnDate != null) { loan.setReturnDate(returnDate.toLocalDate()); }
        loan.setStatus(rs.getString("status"));
        loan.setBookTitle(rs.getString("book_title"));
        loan.setUserName(rs.getString("user_name"));
        loan.setStudentId(rs.getString("student_id"));
        return loan;
    }
}
