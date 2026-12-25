package ru.lab.finishedgoods.repository;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import ru.lab.finishedgoods.Customer;
import ru.lab.finishedgoods.ShortCustomer;

/**
 * Общий контракт репозиториев для работы с клиентами.
 *
 * <p>Определяет операции, доступные независимо от способа хранения данных.
 */
public interface CustomerRepository {

    /**
     * Находит клиента по идентификатору.
     *
     * @param customerId идентификатор клиента
     * @return Optional с найденным клиентом или пустой Optional
     */
    Optional<Customer> findById(long customerId) throws IOException;

    /**
     * Возвращает краткий список клиентов с пагинацией.
     *
     * @param limit максимальное количество клиентов
     * @param offset количество пропускаемых записей
     * @return список кратких представлений клиентов
     */
    List<ShortCustomer> getShortList(int limit, int offset) throws IOException;

    /**
     * Возвращает всех клиентов, отсортированных по имени.
     *
     * @return отсортированный список клиентов
     */
    List<Customer> getAllSortedByName() throws IOException;

    /**
     * Добавляет клиента с новым идентификатором.
     *
     * @param customer добавляемый клиент
     * @return добавленный клиент с присвоенным идентификатором
     */
    Customer add(Customer customer) throws IOException;

    /**
     * Заменяет клиента с указанным идентификатором.
     *
     * @param customerId идентификатор заменяемого клиента
     * @param customer новые данные клиента
     * @return true, если клиент найден и заменён
     */
    boolean replaceById(long customerId, Customer customer) throws IOException;

    /**
     * Удаляет клиента по идентификатору.
     *
     * @param customerId идентификатор удаляемого клиента
     * @return true, если клиент найден и удалён
     */
    boolean deleteById(long customerId) throws IOException;

    /**
     * Возвращает количество клиентов.
     *
     * @return количество клиентов
     */
    int count() throws IOException;
}
