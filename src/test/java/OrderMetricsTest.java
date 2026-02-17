import entities.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class OrderMetricsTest {

    private List<Order> sampleOrders;

    @BeforeEach
    void setup() {
        // Создаём тестовых покупателей
        Customer customer1 = new Customer("c1", "Иван", "ivan@mail.ru",
                LocalDateTime.now(), 30, "Москва");
        Customer customer2 = new Customer("c2", "Мария", "maria@mail.ru",
                LocalDateTime.now(), 25, "Санкт-Петербург");
        Customer customer3 = new Customer("c3", "Пётр", "petr@mail.ru",
                LocalDateTime.now(), 35, "Москва");

        sampleOrders = new ArrayList<>();

        // Заказ 1: доставлен, Москва, customer1
        sampleOrders.add(new Order("o1", LocalDateTime.now(), customer1,
                Arrays.asList(
                        new OrderItem("Ноутбук", 1, 50000.0, Category.ELECTRONICS),
                        new OrderItem("Мышка", 2, 500.0, Category.ELECTRONICS)
                ),
                OrderStatus.DELIVERED));

        // Заказ 2: отменён, Санкт-Петербург, customer2
        sampleOrders.add(new Order("o2", LocalDateTime.now(), customer2,
                Arrays.asList(
                        new OrderItem("Книга", 3, 300.0, Category.BOOKS)
                ),
                OrderStatus.CANCELLED));

        // Заказ 3: доставлен, Москва, customer3
        sampleOrders.add(new Order("o3", LocalDateTime.now(), customer3,
                Arrays.asList(
                        new OrderItem("Книга", 5, 300.0, Category.BOOKS),
                        new OrderItem("Ноутбук", 1, 50000.0, Category.ELECTRONICS)
                ),
                OrderStatus.DELIVERED));

        // Добавляем ещё 6 заказов для customer1 (чтобы у него было >5 заказов)
        for (int i = 4; i <= 9; i++) {
            sampleOrders.add(new Order("o" + i, LocalDateTime.now(), customer1,
                    Arrays.asList(
                            new OrderItem("Мышка", 1, 500.0, Category.ELECTRONICS)
                    ),
                    OrderStatus.DELIVERED));
        }
    }

    @Test
    void shouldReturnCorrectUniqueCities() {
        Set<String> result = OrderMetrics.getUniqueCities(sampleOrders);

        // У нас 2 уникальных города
        assertEquals(2, result.size());
        assertTrue(result.contains("Москва"));
        assertTrue(result.contains("Санкт-Петербург"));
    }

    @Test
    void shouldCalculateTotalIncomeForDelivered() {
        double result = OrderMetrics.getTotalIncomeForDelivered(sampleOrders);

        // Заказ 1: 50000 + 2*500 = 51000
        // Заказ 3: 5*300 + 50000 = 51500
        // Заказы 4-9: 6*500 = 3000
        // Итого: 51000 + 51500 + 3000 = 105500
        assertEquals(105500.0, result, 0.01);
    }

    @Test
    void shouldFindMostPopularProduct() {
        String result = OrderMetrics.getMostPopularProduct(sampleOrders);

        // Мышка: 2 + 6*1 = 8 штук
        // Книга: 3 + 5 = 8 штук
        // Ноутбук: 1 + 1 = 2 штуки
        // Самый популярный - Мышка или Книга (оба по 8)
        assertTrue(result.equals("Мышка") || result.equals("Книга"));
    }

    @Test
    void shouldCalculateAverageCheck() {
        double result = OrderMetrics.getAverageCheckForDelivered(sampleOrders);

        // Всего доставленных заказов: 8 (заказы 1, 3, 4, 5, 6, 7, 8, 9)
        // Общий доход: 105500
        // Средний чек: 105500 / 8 = 13187.5
        assertEquals(13187.5, result, 0.01);
    }

    @Test
    void shouldReturnCustomersWithMoreThan5Orders() {
        Set<Customer> result = OrderMetrics.getCustomersWithMoreThan5Orders(sampleOrders);

        // Только customer1 имеет 7 заказов (>5)
        assertEquals(1, result.size());

        Customer customer = result.iterator().next();
        assertEquals("Иван", customer.getName());
    }
}