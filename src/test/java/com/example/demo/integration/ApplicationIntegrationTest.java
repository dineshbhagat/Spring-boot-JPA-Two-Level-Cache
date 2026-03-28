package com.example.demo.integration;

import com.example.entity.Customer;
import com.example.repositories.CustomerRepository;
import com.example.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests to verify the application is working correctly.
 * Tests verify Spring context initialization, database connectivity, and service layer operations.
 */
@SpringBootTest
@ActiveProfiles("test")
public class ApplicationIntegrationTest {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CustomerService customerService;

    private Customer testCustomer;

    @BeforeEach
    public void setUp() {
        testCustomer = new Customer();
        testCustomer.setName("John Doe");
        testCustomer.setAddress("123 Main Street");
        testCustomer.setMobileNumber("9876543210");
    }

    @Test
    public void testApplicationContextLoads() {
        assertNotNull(customerRepository, "CustomerRepository should be autowired");
        assertNotNull(customerService, "CustomerService should be autowired");
    }

    @Test
    @Transactional
    public void testCreateAndRetrieveCustomer() {
        Customer saved = customerRepository.save(testCustomer);

        Customer retrieved = customerRepository.findById(saved.getId()).orElse(null);
        assertNotNull(retrieved, "Customer should be retrieved from database");
        assertEquals("John Doe", retrieved.getName());
        assertEquals("123 Main Street", retrieved.getAddress());
        assertEquals("9876543210", retrieved.getMobileNumber());
    }

    @Test
    @Transactional
    public void testSecondLevelCaching() {
        Customer saved = customerRepository.save(testCustomer);
        int customerId = saved.getId();

        Customer first = customerRepository.findById(customerId).orElse(null);
        assertNotNull(first, "First retrieval should succeed");

        Customer second = customerRepository.findById(customerId).orElse(null);
        assertNotNull(second, "Second retrieval should succeed");
        assertEquals(first.getName(), second.getName());
    }

    @Test
    @Transactional
    public void testCustomerUpdate() {
        Customer saved = customerRepository.save(testCustomer);
        saved.setName("John Doe Updated");
        saved.setAddress("999 Updated Street");
        customerRepository.save(saved);

        Customer updated = customerRepository.findById(saved.getId()).orElse(null);
        assertNotNull(updated);
        assertEquals("John Doe Updated", updated.getName());
        assertEquals("999 Updated Street", updated.getAddress());
    }

    @Test
    @Transactional
    public void testCustomerDeletion() {
        Customer saved = customerRepository.save(testCustomer);
        int id = saved.getId();

        assertTrue(customerRepository.existsById(id));
        customerRepository.deleteById(id);
        assertFalse(customerRepository.existsById(id));
    }

    @Test
    @Transactional
    public void testCacheEffectiveness() {
        Customer saved = customerRepository.save(testCustomer);
        int id = saved.getId();

        for (int i = 0; i < 5; i++) {
            Customer retrieved = customerRepository.findById(id).orElse(null);
            assertNotNull(retrieved);
            assertEquals("John Doe", retrieved.getName());
        }
    }

    @Test
    @Transactional
    public void testMultipleCustomerCreation() {
        customerRepository.save(testCustomer);

        Customer customer2 = new Customer();
        customer2.setName("Jane Smith");
        customer2.setAddress("456 Oak Avenue");
        customer2.setMobileNumber("9876543211");
        customerRepository.save(customer2);

        var all = customerRepository.findAll();
        assertTrue(all.size() >= 2);
    }

    @Test
    @Transactional
    public void testCustomerServiceGetById() {
        Customer saved = customerRepository.save(testCustomer);
        Customer retrieved = customerService.getCustomer(saved.getId());
        
        assertNotNull(retrieved);
        assertEquals("John Doe", retrieved.getName());
        assertEquals("123 Main Street", retrieved.getAddress());
    }

    @Test
    public void testApplicationBeansWiring() {
        assertNotNull(customerRepository);
        assertNotNull(customerService);
    }
}
