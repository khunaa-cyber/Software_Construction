package num.library.adapter.web;

import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import num.library.core.domain.Loan;
import num.library.core.domain.User;
import num.library.core.service.LoanService;

@WebServlet(WebConstants.REDIRECT_USER_LOANS)
public class UserMyLoansServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private LoanService loanService;

    @Override
    public void init() throws ServletException {
        this.loanService = ServiceFactory.getLoanService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = ServletHelper.getLoggedInUser(request, response);
        if (user == null) return;
        List<Loan> loans = loanService.getLoansByUser(user.getId());
        double totalFines = loanService.getTotalFines(user.getId());
        request.setAttribute("loans", loans);
        request.setAttribute("totalFines", totalFines);
        request.setAttribute("user", user);
        request.getRequestDispatcher(WebConstants.VIEW_USER_LOANS).forward(request, response);
    }
}
