package num.library.adapter.web;

import java.io.IOException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import num.library.core.domain.User;

public final class ServletHelper {

    private ServletHelper() {}

    public static User getLoggedInUser(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute(WebConstants.SESSION_USER);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + WebConstants.REDIRECT_LOGIN);
            return null;
        }
        return user;
    }

    public static User getAdmin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User user = getLoggedInUser(request, response);
        if (user != null && !user.isAdmin()) {
            response.sendRedirect(request.getContextPath() + WebConstants.REDIRECT_LOGIN);
            return null;
        }
        return user;
    }

    public static String buildRedirect(HttpServletRequest request, String path) {
        return request.getContextPath() + path;
    }
}
