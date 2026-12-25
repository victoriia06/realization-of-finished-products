package ru.lab.finishedgoods.repository;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import ru.lab.finishedgoods.Customer;

public interface CustomerFileStorage {

    List<Customer> readAll(Path filePath) throws IOException;

    void writeAll(Path filePath, List<Customer> customers)
            throws IOException;
}