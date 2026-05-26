<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="num.library.core.domain.Loan" %>
<%@ page import="num.library.core.domain.LoanStatus" %>
<%@ page import="num.library.core.domain.Book" %>
<%@ page import="num.library.core.domain.User" %>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Admin — Loan Management</title></head>
<body>
    <%@ include file="_header.jspf" %>
    <div class="container">
        <h1>Loan Management</h1>
        <% String errorMsg = (String) session.getAttribute("errorMessage");
           if (errorMsg != null) { session.removeAttribute("errorMessage"); %>
            <div class="alert alert-danger"><%= errorMsg %></div>
        <% } %>
        <% String successMsg = (String) session.getAttribute("successMessage");
           if (successMsg != null) { session.removeAttribute("successMessage"); %>
            <div class="alert alert-success"><%= successMsg %></div>
        <% } %>
        <div class="card">
            <h3 style="margin-bottom:10px;">Search by Student ID</h3>
            <form action="${pageContext.request.contextPath}/admin/loans" method="GET">
                <div class="form-row">
                    <input type="text" name="searchStudentId" placeholder="Student ID (e.g. NUM2024001)" required
                           value="<%= request.getAttribute("searchStudentId") != null ? request.getAttribute("searchStudentId") : "" %>" style="width:220px;">
                    <button type="submit" class="btn btn-primary">Search</button>
                    <a href="${pageContext.request.contextPath}/admin/loans" class="btn btn-secondary">Show All</a>
                </div>
            </form>
        </div>
        <% User foundStudent = (User) request.getAttribute("foundStudent");
           if (foundStudent != null) { %>
            <div class="card" style="border-left: 4px solid #3498db;">
                <strong>Student:</strong> <%= foundStudent.getFullName() %> &nbsp;|&nbsp;
                <strong>Student ID:</strong> <%= foundStudent.getStudentId() %> &nbsp;|&nbsp;
                <strong>Username:</strong> <%= foundStudent.getUsername() %>
            </div>
        <% } %>
        <div class="card">
            <h3 style="margin-bottom:10px;">Borrow Book for Student</h3>
            <form action="${pageContext.request.contextPath}/admin/loans" method="POST">
                <input type="hidden" name="action" value="borrow">
                <div class="form-row">
                    <input type="text" name="studentId" placeholder="Student ID" required style="width:180px;"
                           value="<%= request.getAttribute("searchStudentId") != null ? request.getAttribute("searchStudentId") : "" %>">
                    <select name="bookId" required>
                        <option value="">-- Select Book --</option>
                        <% List<Book> books = (List<Book>) request.getAttribute("books");
                           if (books != null) { for (Book b : books) { if (b.isAvailable()) { %>
                            <option value="<%= b.getId() %>"><%= b.getTitle() %> (<%= b.getAvailableCopies() %> available)</option>
                        <% } } } %>
                    </select>
                    <button type="submit" class="btn btn-success">Borrow</button>
                </div>
            </form>
        </div>
        <% Double totalFines = (Double) request.getAttribute("totalFines");
           if (totalFines != null && totalFines > 0) { %>
            <div class="fine-box">
                <div style="font-size:14px; color:#856404;">Total Fines for this Student</div>
                <div class="amount"><%= String.format("%.0f", totalFines) %></div>
            </div>
        <% } %>
        <table>
            <thead><tr><th>ID</th><th>Student ID</th><th>Student Name</th><th>Book</th><th>Borrow Date</th><th>Due Date</th><th>Return Date</th><th>Status</th><th>Fine</th><th>Action</th></tr></thead>
            <tbody>
            <% List<Loan> loans = (List<Loan>) request.getAttribute("loans");
               String searchStudentId = (String) request.getAttribute("searchStudentId");
               if (loans != null) { for (Loan l : loans) { double fine = l.calculateFine(); %>
                <tr>
                    <td><%= l.getId() %></td><td><strong><%= l.getStudentId() %></strong></td><td><%= l.getUserName() %></td>
                    <td><%= l.getBookTitle() %></td><td><%= l.getBorrowDate() %></td><td><%= l.getDueDate() %></td>
                    <td><%= l.getReturnDate() != null ? l.getReturnDate() : "-" %></td>
                    <td><% if (l.isReturned()) { %><span class="badge badge-gray">Returned</span><% } else if (l.isOverdue()) { %><span class="badge badge-red">Overdue</span><% } else { %><span class="badge badge-green">Active</span><% } %></td>
                    <td style="<%= fine > 0 ? "color:#e74c3c; font-weight:bold;" : "" %>"><%= fine > 0 ? String.format("%.0f", fine) : "-" %></td>
                    <td><% if (l.isActive()) { %>
                        <form style="display:inline;" action="${pageContext.request.contextPath}/admin/loans" method="POST">
                            <input type="hidden" name="action" value="return"><input type="hidden" name="loanId" value="<%= l.getId() %>">
                            <input type="hidden" name="searchStudentId" value="<%= searchStudentId != null ? searchStudentId : "" %>">
                            <button type="submit" class="btn btn-primary" onclick="return confirm('Return this book?');">Return</button>
                        </form>
                    <% } %></td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
</body>
</html>
