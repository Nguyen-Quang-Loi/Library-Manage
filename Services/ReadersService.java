package Services;

import Repositories.ReaderRepository;
import model.Readers;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ReadersService {
    private final ReaderRepository repository;

    public ReadersService() {
        this(new ReaderRepository());
    }

    public ReadersService(ReaderRepository repository) {
        this.repository = repository;
    }

    public List<Readers> getAllReaders() throws SQLException {
        return repository.findAll();
    }

    public Optional<Readers> getReader(String userId) throws SQLException {
        ServiceValidator.requireText(userId, "Reader ID", 30);
        return repository.findById(userId.trim());
    }

    public Optional<Readers> getReaderByUsername(String username) throws SQLException {
        ServiceValidator.requireText(username, "Username", 50);
        return repository.findByUsername(username.trim());
    }

    public void registerReader(Readers reader) throws SQLException {
        ServiceValidator.validateReader(reader);
        repository.insert(reader);
    }

    public boolean updateReader(Readers reader) throws SQLException {
        ServiceValidator.validateReader(reader);
        return repository.update(reader);
    }

    public boolean deleteReader(String userId) throws SQLException {
        ServiceValidator.requireText(userId, "Reader ID", 30);
        return repository.deleteById(userId.trim());
    }
}
