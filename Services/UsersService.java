package Services;

import Repositories.UsersRepository;
import model.Users;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UsersService {
    private final UsersRepository repository;

    public UsersService() {
        this(new UsersRepository());
    }

    public UsersService(UsersRepository repository) {
        this.repository = repository;
    }

    public List<Users> getAllUsers() throws SQLException {
        return repository.findAll();
    }

    public Optional<Users> getUser(String userId) throws SQLException {
        ServiceValidator.requireText(userId, "User ID", 30);
        return repository.findById(userId.trim());
    }

    public Optional<Users> getUserByUsername(String username) throws SQLException {
        ServiceValidator.requireText(username, "Username", 50);
        return repository.findByUsername(username.trim());
    }

    public void createUser(Users user) throws SQLException {
        ServiceValidator.validateUser(user);
        repository.insert(user);
    }

    public boolean updateUser(Users user) throws SQLException {
        ServiceValidator.validateUser(user);
        return repository.update(user);
    }

    public boolean deleteUser(String userId) throws SQLException {
        ServiceValidator.requireText(userId, "User ID", 30);
        return repository.deleteById(userId.trim());
    }
}
