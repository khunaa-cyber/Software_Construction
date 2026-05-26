package num.library.adapter.web;

import num.library.adapter.persistence.*;
import num.library.core.port.*;
import num.library.core.service.*;

public class ServiceFactory {
    private static final UserRepository userRepo = new JdbcUserRepository();
    private static final LoanRepository loanRepo = new JdbcLoanRepository();
    private static final AuthService authService = new AuthService(userRepo);
    private static final LoanService loanService = new LoanService(loanRepo, null);

    public static AuthService getAuthService() { return authService; }
    public static LoanService getLoanService() { return loanService; }
    public static UserRepository getUserRepository() { return userRepo; }
}
