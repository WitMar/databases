package org.example.common.support;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;
import java.util.concurrent.ThreadLocalRandom;

import org.example.common.model.CustomerOrdersRequest;
import org.example.common.model.CustomerPayload;
import org.example.common.model.OrderPayload;
import org.springframework.stereotype.Component;

@Component
public class RandomCustomerOrdersFactory {
    private static final List<String> FIRST_NAMES = List.of(
            "Alice", "Bob", "Charlie", "Diana", "Ethan", "Fiona", "George", "Hanna", "Ivan", "Julia",
            "Kevin", "Laura", "Mason", "Nina", "Oliver", "Paula", "Quentin", "Ruby", "Samuel", "Tina"
    );
    private static final List<String> LAST_NAMES = List.of(
            "Johnson", "Smith", "Brown", "Taylor", "Anderson", "Thomas", "Jackson", "White", "Harris", "Martin"
    );
    private static final List<String> ORDER_PREFIXES = List.of(
            "Starter", "Premium", "Renewal", "Upgrade", "Support", "Seasonal", "Bulk", "Trial", "Loyalty", "Express"
    );
    private static final List<String> ORDER_SUFFIXES = List.of(
            "plan", "package", "subscription", "shipment", "bundle", "license", "order", "delivery", "purchase", "kit"
    );

    private final Clock clock;

    public RandomCustomerOrdersFactory(Clock clock) {
        this.clock = clock;
    }

    public List<CustomerOrdersRequest> createRequests(int customerCount, int orderCount) {
        return createRequests(customerCount, orderCount, ThreadLocalRandom.current());
    }

    List<CustomerOrdersRequest> createRequests(int customerCount, int orderCount, RandomGenerator random) {
        if (customerCount <= 0) {
            throw new IllegalArgumentException("customerCount must be greater than zero");
        }
        if (orderCount < customerCount) {
            throw new IllegalArgumentException("orderCount must be at least customerCount so every customer gets at least one order");
        }

        List<CustomerOrdersRequest> requests = new ArrayList<>(customerCount);
        List<Integer> orderDistribution = randomOrderDistribution(customerCount, orderCount, random);

        for (int index = 0; index < customerCount; index++) {
            int ordersForCustomer = orderDistribution.get(index);
            requests.add(new CustomerOrdersRequest(
                    randomCustomer(index, random),
                    randomOrders(index, ordersForCustomer, random)
            ));
        }

        return requests;
    }

    private List<Integer> randomOrderDistribution(int customerCount, int orderCount, RandomGenerator random) {
        List<Integer> distribution = new ArrayList<>(customerCount);
        for (int index = 0; index < customerCount; index++) {
            distribution.add(1);
        }

        int remainingOrders = orderCount - customerCount;
        for (int index = 0; index < remainingOrders; index++) {
            int customerIndex = random.nextInt(customerCount);
            distribution.set(customerIndex, distribution.get(customerIndex) + 1);
        }
        return distribution;
    }

    private CustomerPayload randomCustomer(int index, RandomGenerator random) {
        String firstName = FIRST_NAMES.get(index % FIRST_NAMES.size());
        String lastName = LAST_NAMES.get(random.nextInt(LAST_NAMES.size()));
        String fullName = firstName + " " + lastName;
        String email = (firstName + "." + lastName + "." + index + "@example.com").toLowerCase();
        return new CustomerPayload(null, fullName, email);
    }

    private List<OrderPayload> randomOrders(int customerIndex, int orderCount, RandomGenerator random) {
        List<OrderPayload> orders = new ArrayList<>(orderCount);
        for (int orderIndex = 0; orderIndex < orderCount; orderIndex++) {
            orders.add(new OrderPayload(
                    null,
                    null,
                    randomDescription(customerIndex, orderIndex, random),
                    randomAmount(random),
                    randomTimestamp(customerIndex, orderIndex, random)
            ));
        }
        return orders;
    }

    private String randomDescription(int customerIndex, int orderIndex, RandomGenerator random) {
        String prefix = ORDER_PREFIXES.get((customerIndex + orderIndex) % ORDER_PREFIXES.size());
        String suffix = ORDER_SUFFIXES.get(random.nextInt(ORDER_SUFFIXES.size()));
        return prefix + " " + suffix;
    }

    private BigDecimal randomAmount(RandomGenerator random) {
        double amount = random.nextDouble(10.0, 500.0);
        return BigDecimal.valueOf(amount).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    private Instant randomTimestamp(int customerIndex, int orderIndex, RandomGenerator random) {
        long minutesBack = customerIndex * 60L + orderIndex * 15L + random.nextInt(60);
        return Instant.now(clock).minus(minutesBack, ChronoUnit.MINUTES);
    }
}

