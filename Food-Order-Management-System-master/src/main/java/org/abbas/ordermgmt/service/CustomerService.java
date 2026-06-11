package org.abbas.ordermgmt.service;

import org.abbas.ordermgmt.dto.CustomerDTO;
import org.abbas.ordermgmt.exception.ResourceNotFoundException;
import org.abbas.ordermgmt.model.Customer;
import org.abbas.ordermgmt.model.User;
import org.abbas.ordermgmt.repository.CustomerRepository;
import org.abbas.ordermgmt.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModelMapper modelMapper;

    public CustomerDTO createCustomer(CustomerDTO customerDTO) {
        if (userRepository.existsByEmail(customerDTO.getEmail())) {
            throw new RuntimeException("Customer with this email already exists");
        }
        if (customerRepository.existsByCustomerPhoneNumber(customerDTO.getPhoneNumber())) {
            throw new RuntimeException("Customer with this phone number already exists");
        }

        Customer customer = modelMapper.map(customerDTO, Customer.class);
        customer.setLoyaltyPoints(0);
        Customer savedCustomer = customerRepository.save(customer);
        return modelMapper.map(savedCustomer, CustomerDTO.class);
    }

    public CustomerDTO getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        return convertToDTO(customer);
    }

    public CustomerDTO getCustomerByEmail(String email) {
        Customer customer = customerRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with email: " + email));
        return convertToDTO(customer);
    }

    public List<CustomerDTO> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CustomerDTO updateCustomer(Long id, CustomerDTO customerDTO) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));

        User user = customer.getUser();
        if (!user.getEmail().equals(customerDTO.getEmail()) && userRepository.existsByEmail(customerDTO.getEmail())) {
            throw new RuntimeException("Customer with this email already exists");
        }

        customer.setCustomerDisplayName(customerDTO.getName());
        user.setEmail(customerDTO.getEmail());
        customer.setCustomerPhoneNumber(customerDTO.getPhoneNumber());
        customer.setCustomerAddress(customerDTO.getAddress());

        Customer updatedCustomer = customerRepository.save(customer);
        return convertToDTO(updatedCustomer);
    }

    public void deleteCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        customerRepository.delete(customer);
    }

    public CustomerDTO addLoyaltyPoints(Long customerId, Integer points) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));
        customer.setLoyaltyPoints(customer.getLoyaltyPoints() + points);
        Customer updatedCustomer = customerRepository.save(customer);
        return convertToDTO(updatedCustomer);
    }

    private CustomerDTO convertToDTO(Customer customer) {
        CustomerDTO dto = new CustomerDTO();
        dto.setId(customer.getId());
        if (customer.getUser() != null) {
            dto.setEmail(customer.getUser().getEmail());
            dto.setName(customer.getUser().getFullName());
        }
        dto.setPhoneNumber(customer.getCustomerPhoneNumber());
        dto.setAddress(customer.getCustomerAddress());
        dto.setLoyaltyPoints(customer.getLoyaltyPoints());
        return dto;
    }
}
