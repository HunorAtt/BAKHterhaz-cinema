package org.example.repository;

import org.example.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Az ügyfelek elérése.
 */
public interface CustomerRepository extends JpaRepository<Customer, Integer> {
}
