package num.library.core.port;

import num.library.core.domain.User;

public interface UserRepository {
    User findByUsername(String username);
    User findById(int id);
    User findByStudentId(String studentId);
}
