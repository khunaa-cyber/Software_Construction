package num.library.adapter.web;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import num.library.core.domain.Book;
import num.library.core.domain.Loan;
import num.library.core.domain.User;
import num.library.core.port.UserRepository;
import num.library.core.service.LoanService;

@WebServlet(WebConstants.REDIRECT_ADMIN_LOANS)
public class AdminLoanServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private LoanService loanService;
    private UserRepository userRepository;

    @Override
    public void init() throws ServletException {
        this.loanService = ServiceFactory.getLoanService();
        this.userRepository = ServiceFactory.getUserRepository();
    }

    private String getApiUrl() {
        String url = System.getenv("BOOK_API_URL");
        return (url != null) ? url : "http://book-service:8080/api/books";
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User admin = ServletHelper.getAdmin(request, response);
        if (admin == null) return;
        String searchStudentId = request.getParameter("searchStudentId");
        List<Loan> loans = loadLoans(searchStudentId, request);
        List<Book> books = fetchBooksFromApi();
        request.setAttribute("loans", loans);
        request.setAttribute("books", books);
        request.setAttribute("user", admin);
        request.getRequestDispatcher(WebConstants.VIEW_ADMIN_LOANS).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User admin = ServletHelper.getAdmin(request, response);
        if (admin == null) return;
        String action = request.getParameter("action");
        if ("borrow".equals(action)) handleBorrow(request, response);
        else if ("return".equals(action)) handleReturn(request, response);
        else response.sendRedirect(ServletHelper.buildRedirect(request, WebConstants.REDIRECT_ADMIN_LOANS));
    }

    private List<Book> fetchBooksFromApi() {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest apiRequest = HttpRequest.newBuilder().uri(URI.create(getApiUrl())).GET().build();
            HttpResponse<String> apiResponse = client.send(apiRequest, HttpResponse.BodyHandlers.ofString());
            return parseBooks(apiResponse.body());
        } catch (Exception e) { return new ArrayList<>(); }
    }

    private List<Loan> loadLoans(String searchStudentId, HttpServletRequest request) {
        if (searchStudentId != null && !searchStudentId.trim().isEmpty()) {
            User student = userRepository.findByStudentId(searchStudentId.trim());
            if (student != null) {
                request.setAttribute("searchStudentId", searchStudentId.trim());
                request.setAttribute("foundStudent", student);
                request.setAttribute("totalFines", loanService.getTotalFines(student.getId()));
                return loanService.getLoansByUser(student.getId());
            } else {
                request.setAttribute("searchStudentId", searchStudentId.trim());
                request.getSession().setAttribute(WebConstants.SESSION_ERROR, "Student ID '" + searchStudentId.trim() + "' not found.");
                return loanService.getAllLoans();
            }
        }
        return loanService.getAllLoans();
    }

    private void handleBorrow(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String studentId = request.getParameter("studentId");
        int bookId = Integer.parseInt(request.getParameter("bookId"));
        User student = userRepository.findByStudentId(studentId);
        if (student == null) {
            request.getSession().setAttribute(WebConstants.SESSION_ERROR, "Student ID '" + studentId + "' not found.");
            response.sendRedirect(ServletHelper.buildRedirect(request, WebConstants.REDIRECT_ADMIN_LOANS));
            return;
        }
        try {
            loanService.borrowBook(student.getId(), bookId);
            request.getSession().setAttribute(WebConstants.SESSION_SUCCESS, "Book borrowed for " + student.getFullName() + " (" + studentId + ")");
        } catch (IllegalStateException e) {
            request.getSession().setAttribute(WebConstants.SESSION_ERROR, e.getMessage());
        }
        response.sendRedirect(ServletHelper.buildRedirect(request, WebConstants.REDIRECT_ADMIN_LOANS + "?searchStudentId=" + studentId));
    }

    private void handleReturn(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int loanId = Integer.parseInt(request.getParameter("loanId"));
        String searchStudentId = request.getParameter("searchStudentId");
        loanService.returnBook(loanId);
        request.getSession().setAttribute(WebConstants.SESSION_SUCCESS, "Book returned successfully.");
        String redirect = WebConstants.REDIRECT_ADMIN_LOANS;
        if (searchStudentId != null && !searchStudentId.isEmpty()) redirect += "?searchStudentId=" + searchStudentId;
        response.sendRedirect(ServletHelper.buildRedirect(request, redirect));
    }

    private List<Book> parseBooks(String json) {
        List<Book> books = new ArrayList<>();
        if (json == null || json.trim().equals("[]")) return books;
        json = json.trim();
        if (json.startsWith("[")) json = json.substring(1);
        if (json.endsWith("]")) json = json.substring(0, json.length() - 1);
        String[] items = json.split("\\},\\s*\\{");
        for (String item : items) {
            item = item.replace("{", "").replace("}", "").trim();
            if (item.isEmpty()) continue;
            int id = 0; String title = ""; String author = ""; int totalCopies = 0; int availableCopies = 0;
            String[] fields = item.split(",(?=\\s*\")");
            for (String field : fields) {
                field = field.trim();
                if (field.startsWith("\"id\"")) id = Integer.parseInt(field.split(":")[1].trim());
                else if (field.startsWith("\"title\"")) title = extractStringValue(field);
                else if (field.startsWith("\"author\"")) author = extractStringValue(field);
                else if (field.startsWith("\"totalCopies\"")) totalCopies = Integer.parseInt(field.split(":")[1].trim());
                else if (field.startsWith("\"availableCopies\"")) availableCopies = Integer.parseInt(field.split(":")[1].trim());
            }
            books.add(new Book(id, title, author, totalCopies, availableCopies));
        }
        return books;
    }

    private String extractStringValue(String field) {
        int colonIdx = field.indexOf(":");
        String value = field.substring(colonIdx + 1).trim();
        if (value.startsWith("\"")) value = value.substring(1);
        if (value.endsWith("\"")) value = value.substring(0, value.length() - 1);
        return value;
    }
}
