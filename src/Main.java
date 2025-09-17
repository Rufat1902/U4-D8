import com.github.javafaker.Faker;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

class Product {
    Long id;
    String name;
    String category;
    Double price;

    public Product(Long id, String name, String category, Double price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    @Override
    public String toString() {
        return name + " (" + category + ", " + price + ")";
    }
}

class Customer {
    Long id;
    String name;
    Integer tier;


    public Customer(Long id, String name, Integer tier) {
        this.id = id;
        this.name = name;
        this.tier = tier;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Integer getTier() { return tier; }
}

class Order {
    Long id;
    String status;
    LocalDate orderDate;
    LocalDate deliveryDate;
    List<Product> products;
    Customer customer;

    public Order(Long id, String status, LocalDate orderDate, LocalDate deliveryDate, List<Product> products, Customer customer) {
        this.id = id;
        this.status = status;
        this.orderDate = orderDate;
        this.deliveryDate = deliveryDate;
        this.products = products;
        this.customer = customer;
    }

    public Long getId() { return id; }
    public String getStatus() { return status; }
    public LocalDate getOrderDate() { return orderDate; }
    public LocalDate getDeliveryDate() { return deliveryDate; }
    public List<Product> getProducts() { return products; }
    public Customer getCustomer() { return customer; }

    @Override
    public String toString() {
        return "Order " + id + " (" + customer.getName() + ")";
    }
}

public class Main {
    public static void main(String[] args) {
        Faker faker = new Faker();

        List<Product> products = new ArrayList<>();
        String[] categories = {"Books", "Baby", "Boys", "Electronics"};
        for (long i = 1; i <= 10; i++) {
            String name = faker.commerce().productName();
            String category = categories[faker.number().numberBetween(0, categories.length)];
            Double price = Double.valueOf(faker.commerce().price(10.0, 1000.0));
            products.add(new Product(i, name, category, price));
        }

        List<Customer> customers = new ArrayList<>();
        for (long i = 1; i <= 5; i++) {
            String name = faker.name().fullName();
            Integer tier = faker.number().numberBetween(1, 3); // tier 1-2
            customers.add(new Customer(i, name, tier));
        }


        List<Order> orders = new ArrayList<>();
        for (long i = 1; i <= 10; i++) {
            Customer customer = customers.get(faker.number().numberBetween(0, customers.size()));

            int prodCount = faker.number().numberBetween(1, 4);
            List<Product> orderProducts = new ArrayList<>();
            for (int j = 0; j < prodCount; j++) {
                orderProducts.add(products.get(faker.number().numberBetween(0, products.size())));
            }

            LocalDate orderDate = LocalDate.of(2021, faker.number().numberBetween(1, 12), faker.number().numberBetween(1, 28));
            LocalDate deliveryDate = orderDate.plusDays(faker.number().numberBetween(1, 10));
            String status = faker.options().option("Pending", "Shipped", "Delivered");

            orders.add(new Order(i, status, orderDate, deliveryDate, orderProducts, customer));
        }

        // 🔹 Esercizio #1: Books > 100
        List<Product> booksOver100 = products.stream()
                .filter(p -> p.getCategory().equalsIgnoreCase("Books") && p.getPrice() > 100)
                .collect(Collectors.toList());
        System.out.println("Books > 100: " + booksOver100);

        // 🔹 Esercizio #2: Orders with Baby products
        List<Order> ordersWithBaby = orders.stream()
                .filter(o -> o.getProducts().stream()
                        .anyMatch(p -> p.getCategory().equalsIgnoreCase("Baby")))
                .collect(Collectors.toList());
        System.out.println("Orders with Baby products: " + ordersWithBaby);

        // 🔹 Esercizio #3: Boys products with 10% discount
        List<Product> boysWithDiscount = products.stream()
                .filter(p -> p.getCategory().equalsIgnoreCase("Boys"))
                .map(p -> { p.setPrice(p.getPrice() * 0.9); return p; })
                .collect(Collectors.toList());
        System.out.println("Boys products with 10% discount: " + boysWithDiscount);

        // 🔹 Esercizio #4: Tier 2 orders in date range
        LocalDate start = LocalDate.of(2021, 2, 1);
        LocalDate end = LocalDate.of(2021, 4, 1);
        List<Order> tier2Orders = orders.stream()
                .filter(o -> o.getCustomer().getTier() == 2)
                .filter(o -> !o.getOrderDate().isBefore(start) && !o.getOrderDate().isAfter(end))
                .collect(Collectors.toList());
        System.out.println("Tier 2 orders between 01-Feb-2021 and 01-Apr-2021: " + tier2Orders);
    }
}
