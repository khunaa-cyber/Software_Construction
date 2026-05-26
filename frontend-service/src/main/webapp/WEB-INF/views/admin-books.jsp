<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="num.library.core.domain.Book" %>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Admin — Books</title></head>
<body>
    <%@ include file="_header.jspf" %>
    <div class="container">
        <h1>Manage Books</h1>
        <% String errorMsg = (String) session.getAttribute("errorMessage");
           if (errorMsg != null) { session.removeAttribute("errorMessage"); %>
            <div class="alert alert-danger"><%= errorMsg %></div>
        <% } %>
        <% String successMsg = (String) session.getAttribute("successMessage");
           if (successMsg != null) { session.removeAttribute("successMessage"); %>
            <div class="alert alert-success"><%= successMsg %></div>
        <% } %>
        <% Book editBook = (Book) request.getAttribute("editBook"); %>
        <% if (editBook != null) { %>
            <div class="card" style="border-left: 4px solid #3498db;">
                <h3 style="margin-bottom:10px;">Edit Book (ID: <%= editBook.getId() %>)</h3>
                <form action="${pageContext.request.contextPath}/admin/books" method="POST">
                    <input type="hidden" name="action" value="edit">
                    <input type="hidden" name="bookId" value="<%= editBook.getId() %>">
                    <div class="form-row">
                        <input type="text" name="title" value="<%= editBook.getTitle() %>" required>
                        <input type="text" name="author" value="<%= editBook.getAuthor() %>" required>
                        <input type="number" name="totalCopies" value="<%= editBook.getTotalCopies() %>" min="1" required style="width:80px;">
                        <button type="submit" class="btn btn-primary">Save</button>
                        <a href="${pageContext.request.contextPath}/admin/books" class="btn btn-secondary">Cancel</a>
                    </div>
                </form>
            </div>
        <% } else { %>
            <div class="card">
                <h3 style="margin-bottom:10px;">Add New Book</h3>
                <form action="${pageContext.request.contextPath}/admin/books" method="POST">
                    <input type="hidden" name="action" value="add">
                    <div class="form-row">
                        <input type="text" name="title" placeholder="Title" required>
                        <input type="text" name="author" placeholder="Author" required>
                        <input type="number" name="copies" placeholder="Copies" value="1" min="1" required style="width:80px;">
                        <button type="submit" class="btn btn-primary">Add Book</button>
                    </div>
                </form>
            </div>
        <% } %>
        <table>
            <thead><tr><th>ID</th><th>Title</th><th>Author</th><th>Total</th><th>Available</th><th>Status</th><th>Actions</th></tr></thead>
            <tbody>
            <% List<Book> books = (List<Book>) request.getAttribute("books");
               if (books != null) { for (Book b : books) { %>
                <tr>
                    <td><%= b.getId() %></td><td><%= b.getTitle() %></td><td><%= b.getAuthor() %></td>
                    <td><%= b.getTotalCopies() %></td><td><%= b.getAvailableCopies() %></td>
                    <td><% if (b.isAvailable()) { %><span class="badge badge-green">Available</span><% } else { %><span class="badge badge-red">All Borrowed</span><% } %></td>
                    <td>
                        <a href="${pageContext.request.contextPath}/admin/books?editId=<%= b.getId() %>" class="btn btn-primary" style="text-decoration:none;">Edit</a>
                        <form style="display:inline;" action="${pageContext.request.contextPath}/admin/books" method="POST">
                            <input type="hidden" name="action" value="delete"><input type="hidden" name="bookId" value="<%= b.getId() %>">
                            <button type="submit" class="btn btn-danger" onclick="return confirm('Delete this book?');">Delete</button>
                        </form>
                    </td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
</body>
</html>
