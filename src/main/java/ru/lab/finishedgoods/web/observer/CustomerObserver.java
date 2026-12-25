package ru.lab.finishedgoods.web.observer;

import java.util.Optional;
import ru.lab.finishedgoods.Customer;

public interface CustomerObserver {
    void update(Optional<Customer> customer);
}
