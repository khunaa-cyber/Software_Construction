<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="num.library.core.domain.Book" %>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Browse Books</title></head>
<body>
    <%@ include file="_header.jspf" %>
    <div class="container">
        <h1>Library Books</h1>
        <table>
            <thead><tr><th>Title</th><th>Author</th><th>Available / Total</th><th>Status</th></tr></thead>
            <tbody>
            <% List<Book> books = (List<Book>) request.getAttribute("books");
               if (books != null) { for (Book b : books) { %>
                <tr>
                    <td><%= b.getTitle() %></td><td><%= b.getAuthor() %></td>
                    <td><%= b.getAvailableCopies() %> / <%= b.getTotalCopies() %></td>
                    <td><% if (b.isAvailable()) { %><span class="badge badge-green">Available</span><% } else { %><span class="badge badge-red">Unavailable</span><% } %></td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
</body>
</html>
