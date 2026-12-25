package ru.lab.finishedgoods.web.model;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import ru.lab.finishedgoods.Customer;
import ru.lab.finishedgoods.ShortCustomer;
import ru.lab.finishedgoods.repository.CustomerFileRepository;
import ru.lab.finishedgoods.repository.CustomerRepository;

/** Делегирует CRUD файловому репозиторию и сохраняет изменения в исходный файл. */
public final class PersistentCustomerRepository implements CustomerRepository {
    private final CustomerFileRepository repository;
    private final Path path;

    public PersistentCustomerRepository(Path path) throws IOException {
        this.path = path.toAbsolutePath().normalize();
        this.repository = new CustomerFileRepository();
        repository.load(this.path);
    }

    @Override
    public Optional<Customer> findById(long customerId) throws IOException {
        return repository.findById(customerId);
    }

    @Override
    public List<ShortCustomer> getShortList(int limit, int offset) throws IOException {
        return repository.getShortList(limit, offset);
    }

    @Override
    public List<Customer> getAllSortedByName() throws IOException {
        return repository.getAllSortedByName();
    }

    @Override
    public int count() throws IOException {
        return repository.count();
    }

    @Override
    public Customer add(Customer customer) throws IOException {
        Customer added = repository.add(customer);
        saveChanges();
        return added;
    }

    @Override
    public boolean replaceById(long customerId, Customer customer) throws IOException {
        boolean replaced = repository.replaceById(customerId, customer);
        if (replaced) {
            saveChanges();
        }
        return replaced;
    }

    @Override
    public boolean deleteById(long customerId) throws IOException {
        boolean deleted = repository.deleteById(customerId);
        if (deleted) {
            saveChanges();
        }
        return deleted;
    }

    private void saveChanges() throws IOException {
        Path temporary = null;
        try {
            Files.createDirectories(path.getParent());
            String fileName = path.getFileName().toString();
            String extension = fileName.substring(fileName.lastIndexOf('.'));
            temporary = Files.createTempFile(path.getParent(), "customers-", extension);
            repository.save(temporary);
            try {
                Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | RuntimeException exception) {
            // При неудачной записи восстанавливаем состояние из исходного файла.
            try {
                repository.load(path);
            } catch (IOException | RuntimeException reloadException) {
                exception.addSuppressed(reloadException);
            }
            throw exception;
        } finally {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException exception) {
                    System.err.println("Не удалось удалить временный файл: " + temporary);
                }
            }
        }
    }
}
