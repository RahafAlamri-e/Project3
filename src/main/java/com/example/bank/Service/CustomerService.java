package com.example.bank.Service;

import com.example.bank.API.ApiException;
import com.example.bank.DTO.CustomerDTO;
import com.example.bank.Model.Customer;
import com.example.bank.Model.User;
import com.example.bank.Repository.CustomerRepository;
import com.example.bank.Repository.AuthRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final AuthRepository authRepository;


    public void registerCustomer(CustomerDTO dto) {
        if (authRepository.findUserByUsername(dto.getUsername()) != null) {
            throw new ApiException("Username already exists");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(new BCryptPasswordEncoder().encode(dto.getPassword()));
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setRole("CUSTOMER");
        authRepository.save(user);

        Customer customer = new Customer();
        customer.setPhoneNumber(dto.getPhoneNumber());
        customer.setUser(user);
        customerRepository.save(customer);
    }


    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }


    public void updateCustomer(Integer customerId, CustomerDTO updatedCustomer) {
        Customer customer = customerRepository.findCustomerByUserId(customerId);
        if (customer == null) {
            throw new ApiException("Customer not found");
        }
        customer.setPhoneNumber(updatedCustomer.getPhoneNumber());
        customerRepository.save(customer);
    }

    public void deleteCustomer(Integer customerId) {
        Customer customer = customerRepository.findCustomerByUserId(customerId);
        if (customer == null) {
            throw new ApiException("Customer not found");
        }
        customerRepository.delete(customer);
    }
}
