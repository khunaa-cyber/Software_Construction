package num.library.core.service;

import java.time.LocalDate;
import java.util.List;
import num.library.core.domain.Loan;
import num.library.core.domain.LoanStatus;
import num.library.core.port.BookRepository;
import num.library.core.port.LoanRepository;

public class LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;

    public LoanService(LoanRepository loanRepository, BookRepository bookRepository) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
    }

    public void borrowBook(int userId, int bookId) {
        Loan existing = loanRepository.findActiveByUserAndBook(userId, bookId);
        if (existing != null) {
            throw new IllegalStateException("Hereglegch ali hediin ene nopmiig zeelsen");
        }
        List<Loan> activeLoans = loanRepository.findByUserId(userId);
        long activeCount = activeLoans.stream().filter(Loan::isActive).count();
        if (activeCount >= Loan.getMaxLoans()) {
            throw new IllegalStateException("Maximum " + Loan.getMaxLoans() + " books allowed at a time.");
        }
        Loan loan = new Loan(0, userId, bookId, LocalDate.now());
        loanRepository.save(loan);
        bookRepository.decrementAvailable(bookId);
    }

    public double returnBook(int loanId) {
        loanRepository.markReturned(loanId);
        return 0;
    }

    public List<Loan> getAllLoans() { return loanRepository.findAll(); }
    public List<Loan> getLoansByUser(int userId) { return loanRepository.findByUserId(userId); }

    public double getTotalFines(int userId) {
        return loanRepository.findByUserId(userId).stream()
                .mapToDouble(Loan::calculateFine).sum();
    }
}
