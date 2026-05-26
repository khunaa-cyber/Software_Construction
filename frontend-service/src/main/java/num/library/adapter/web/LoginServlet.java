package num.library.adapter.web;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import num.library.core.domain.User;
import num.library.core.service.AuthService;

@WebServlet(WebConstants.REDIRECT_LOGIN)
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private AuthService authService;

    @Override
    public void init() throws ServletException {
        this.authService = ServiceFactory.getAuthService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher(WebConstants.VIEW_LOGIN).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        User user = authService.authenticate(username, password);
        if (user != null) {
            HttpSession session = request.getSession();
            session.setAttribute(WebConstants.SESSION_USER, user);
            String redirect = user.isAdmin() ? WebConstants.REDIRECT_ADMIN_BOOKS : WebConstants.REDIRECT_USER_BOOKS;
            response.sendRedirect(ServletHelper.buildRedirect(request, redirect));
        } else {
            response.sendRedirect(ServletHelper.buildRedirect(request, WebConstants.REDIRECT_LOGIN + "?error=true"));
        }
    }
}
