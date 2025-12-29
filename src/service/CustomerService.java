package service;

import model.Customer;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class CustomerService {

    // Singleton instance
    private static final CustomerService INSTANCE = new CustomerService();

    // Store customers using email as key
    private final Map<String, Customer> customers = new HashMap<>();

    // Email validation pattern
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");

    // Private constructor (Singleton)
    private CustomerService() {}

    // Get singleton instance
    public static CustomerService getInstance() {
        return INSTANCE;
    }

    // Add a new customer
    public void addCustomer(String email, String firstName, String lastName) {

        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email format.");
        }

        if (customers.containsKey(email)) {
            throw new IllegalArgumentException("Customer already exists with this email.");
        }

        Customer customer = new Customer(firstName, lastName, email);
        customers.put(email, customer);
    }

    // Get customer by email
    public Customer getCustomer(String email) {
        return customers.get(email);
    }

    // Get all customers
    public Collection<Customer> getAllCustomers() {
        return customers.values();
    }

    // Email validation helper
    private boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }
}
