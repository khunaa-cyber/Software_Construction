<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="num.library.core.domain.Loan" %>
<%@ page import="num.library.core.domain.User" %>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>My Loans</title></head>
<body>
    <%@ include file="_header.jspf" %>
    <div class="container">
        <h1>My Loans &amp; Fines</h1>
        <% User student = (User) request.getAttribute("user"); %>
        <div class="card" style="border-left: 4px solid #3498db;">
            <strong>Name:</strong> <%= student.getFullName() %> &nbsp;|&nbsp;
            <strong>Student ID:</strong> <%= student.getStudentId() %>
        </div>
        <% Double totalFines = (Double) request.getAttribute("totalFines");
           if (totalFines != null && totalFines > 0) { %>
            <div class="fine-box">
                <div style="font-size:14px; color:#856404;">Total Outstanding Fines</div>
                <div class="amount"><%= String.format("%.0f", totalFines) %></div>
                <div style="font-size:12px; color:#856404; margin-top:5px;">(<%= String.format("%.0f", Loan.getFinePerDay()) %> per overdue day)</div>
            </div>
        <% } %>
        <table>
            <thead><tr><th>Book</th><th>Borrow Date</th><th>Due Date</th><th>Return Date</th><th>Status</th><th>Overdue Days</th><th>Fine</th></tr></thead>
            <tbody>
            <% List<Loan> loans = (List<Loan>) request.getAttribute("loans");
               if (loans != null && !loans.isEmpty()) { for (Loan l : loans) { double fine = l.calculateFine(); long overdueDays = l.getOverdueDays(); %>
                <tr>
                    <td><%= l.getBookTitle() %></td><td><%= l.getBorrowDate() %></td><td><%= l.getDueDate() %></td>
                    <td><%= l.getReturnDate() != null ? l.getReturnDate() : "-" %></td>
                    <td><% if (l.isReturned()) { %><span class="badge badge-gray">Returned</span><% } else if (l.isOverdue()) { %><span class="badge badge-red">OVERDUE</span><% } else { %><span class="badge badge-green">Active</span><% } %></td>
                    <td style="<%= overdueDays > 0 ? "color:#e74c3c; font-weight:bold;" : "" %>"><%= overdueDays > 0 ? overdueDays + " days" : "-" %></td>
                    <td style="<%= fine > 0 ? "color:#e74c3c; font-weight:bold;" : "" %>"><%= fine > 0 ? String.format("%.0f", fine) : "-" %></td>
                </tr>
            <% } } else { %>
                <tr><td colspan="7" style="text-align:center; color:#95a5a6; padding:30px;">No loan records found.</td></tr>
            <% } %>
            </tbody>
        </table>
    </div>
</body>
</html>
