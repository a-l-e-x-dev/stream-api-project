import entities.Customer;
import entities.Order;
import entities.OrderItem;
import entities.OrderStatus;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class OrderMetrics {

    // Метрика 1: Список уникальных городов
    public static Set<String> getUniqueCities(List<Order> orders) {
        return orders.stream()
                .map(order -> order.getCustomer().getCity())
                .collect(Collectors.toSet());
    }

    // Метрика 2: Общий доход от доставленных заказов
    public static double getTotalIncomeForDelivered(List<Order> orders) {
        return orders.stream()
                .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                .flatMap(order -> order.getItems().stream())
                .mapToDouble(item -> item.getTotalPrice())
                .sum();
    }

    // Метрика 3: Самый популярный товар (по количеству проданных единиц)
    public static String getMostPopularProduct(List<Order> orders) {
        return orders.stream()
                .flatMap(order -> order.getItems().stream())
                .collect(Collectors.groupingBy(
                        OrderItem::getProductName,
                        Collectors.summingInt(OrderItem::getQuantity)
                ))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    // Метрика 4: Средний чек доставленных заказов
    public static double getAverageCheckForDelivered(List<Order> orders) {
        long deliveredCount = orders.stream()
                .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                .count();

        if (deliveredCount == 0) {
            return 0.0;
        }

        double totalIncome = getTotalIncomeForDelivered(orders);
        return totalIncome / deliveredCount;
    }

    // Метрика 5: Покупатели с более чем 5 заказами
    public static Set<Customer> getCustomersWithMoreThan5Orders(List<Order> orders) {
        Map<Customer, Long> orderCountByCustomer = orders.stream()
                .collect(Collectors.groupingBy(
                        Order::getCustomer,
                        Collectors.counting()
                ));

        return orderCountByCustomer.entrySet().stream()
                .filter(entry -> entry.getValue() > 5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
    }
}