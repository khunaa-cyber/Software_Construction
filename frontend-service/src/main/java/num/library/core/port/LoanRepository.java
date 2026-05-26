package num.library.core.port;

import java.util.List;
import num.library.core.domain.Loan;

public interface LoanRepository {
    List<Loan> findAll();
    List<Loan> findByUserId(int userId);
    Loan findActiveByUserAndBook(int userId, int bookId);
    void save(Loan loan);
    void markReturned(int loanId);
}
