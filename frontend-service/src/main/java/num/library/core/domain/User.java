package num.library.core.domain;

public class User {

    private int id;
    private String studentId;
    private String username;
    private String password;
    private String fullName;
    private String role;

    public User() {}

    public User(int id, String studentId, String username, String password, String fullName, String role) {
        this.id = id;
        this.studentId = studentId;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
    }

    public boolean isAdmin() { return Role.ADMIN.equals(role); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
