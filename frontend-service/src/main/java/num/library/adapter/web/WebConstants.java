package num.library.adapter.web;

public final class WebConstants {
    public static final String SESSION_USER    = "loggedInUser";
    public static final String SESSION_ERROR   = "errorMessage";
    public static final String SESSION_SUCCESS = "successMessage";

    public static final String VIEW_LOGIN       = "/WEB-INF/views/login.jsp";
    public static final String VIEW_ADMIN_BOOKS = "/WEB-INF/views/admin-books.jsp";
    public static final String VIEW_ADMIN_LOANS = "/WEB-INF/views/admin-loans.jsp";
    public static final String VIEW_USER_BOOKS  = "/WEB-INF/views/user-books.jsp";
    public static final String VIEW_USER_LOANS  = "/WEB-INF/views/user-my-loans.jsp";

    public static final String REDIRECT_LOGIN       = "/login";
    public static final String REDIRECT_ADMIN_BOOKS = "/admin/books";
    public static final String REDIRECT_ADMIN_LOANS = "/admin/loans";
    public static final String REDIRECT_USER_BOOKS  = "/user/books";
    public static final String REDIRECT_USER_LOANS  = "/user/my-loans";

    private WebConstants() {}
}
