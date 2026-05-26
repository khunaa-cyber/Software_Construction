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
import num.library.core.domain.User;

@WebServlet(WebConstants.REDIRECT_ADMIN_BOOKS)
public class AdminBookServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private String getApiUrl() {
        String url = System.getenv("BOOK_API_URL");
        return (url != null) ? url : "http://book-service:8080/api/books";
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = ServletHelper.getAdmin(request, response);
        if (user == null) return;
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest apiRequest = HttpRequest.newBuilder().uri(URI.create(getApiUrl())).GET().build();
            HttpResponse<String> apiResponse = client.send(apiRequest, HttpResponse.BodyHandlers.ofString());
            List<Book> books = parseBooks(apiResponse.body());
            request.setAttribute("books", books);
            request.setAttribute("user", user);
            String editIdStr = request.getParameter("editId");
            if (editIdStr != null && !editIdStr.isEmpty()) {
                int editId = Integer.parseInt(editIdStr);
                for (Book b : books) { if (b.getId() == editId) { request.setAttribute("editBook", b); break; } }
            }
            request.getRequestDispatcher(WebConstants.VIEW_ADMIN_BOOKS).forward(request, response);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServletException("API call interrupted", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = ServletHelper.getAdmin(request, response);
        if (user == null) return;
        String action = request.getParameter("action");
        try {
            HttpClient client = HttpClient.newHttpClient();
            if ("add".equals(action)) {
                String title = request.getParameter("title");
                String author = request.getParameter("author");
                int copies = Integer.parseInt(request.getParameter("copies"));
                String json = String.format("{\"title\":\"%s\",\"author\":\"%s\",\"totalCopies\":%d}", title, author, copies);
                HttpRequest apiRequest = HttpRequest.newBuilder().uri(URI.create(getApiUrl()))
                    .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(json)).build();
                client.send(apiRequest, HttpResponse.BodyHandlers.ofString());
            } else if ("delete".equals(action)) {
                int id = Integer.parseInt(request.getParameter("bookId"));
                HttpRequest apiRequest = HttpRequest.newBuilder().uri(URI.create(getApiUrl() + "/" + id)).DELETE().build();
                client.send(apiRequest, HttpResponse.BodyHandlers.ofString());
            }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        response.sendRedirect(ServletHelper.buildRedirect(request, WebConstants.REDIRECT_ADMIN_BOOKS));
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
