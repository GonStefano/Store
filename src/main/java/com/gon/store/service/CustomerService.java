package com.gon.store.service;

import java.math.BigDecimal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gon.store.dto.CustomerRequestDTO;
import com.gon.store.dto.CustomerResponseDTO;
import com.gon.store.dto.SaleItemResponseDTO;
import com.gon.store.dto.SaleResponseDTO;
import com.gon.store.entity.Customer;
import com.gon.store.entity.Sale;
import com.gon.store.entity.SaleItem;
import com.gon.store.exception.EmailDuplicateException;
import com.gon.store.exception.EntityNotFoundException;
import com.gon.store.repository.CustomerRepository;
import com.gon.store.repository.SaleRepository;

@Service 
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final SaleRepository saleRepository;

    public CustomerService(CustomerRepository customerRepository, SaleRepository saleRepository){
        this.customerRepository = customerRepository;
        this.saleRepository =saleRepository;
    }

    public CustomerResponseDTO createCustomer(CustomerRequestDTO customerRequestDTO){
        if (customerRepository.existsByEmail(customerRequestDTO.email())) {
            throw new EmailDuplicateException();
        }
        Customer customer = customerRepository.save(toEntity(customerRequestDTO));
        return toResponse(customer);
    }

    public CustomerResponseDTO findById(Long id){
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Customer", id));

        return toResponse(customer);
    }

    @Transactional(readOnly = true)
    public CustomerResponseDTO findByUserId(Long id) {
        return customerRepository.findByUserId(id).map(this::toResponse).orElseThrow(() -> new EntityNotFoundException("Customer", id));
    }

    @Transactional(readOnly = true)
    public Customer findEntityByUserId(Long userId) {
        return customerRepository.findByUserId(userId)
            .orElseThrow(() -> new EntityNotFoundException("Customer for User", userId));
    }

    public Customer findEntityById(Long id){
        return customerRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Customer", id));
    }

    public Page<CustomerResponseDTO> findAll(Pageable pageable){
        return customerRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<SaleResponseDTO> findAllSales(Long idCustomer, Pageable pageable){
        if (!customerRepository.existsById(idCustomer)) {
            throw new EntityNotFoundException("Customer", idCustomer);
        }
        return saleRepository.findByCustomerId(idCustomer, pageable)
            .map(this::toResponseSale);
    }

    @Transactional 
    public void updateCustomer(Long id, CustomerRequestDTO customerRequestDTO){
        Customer customer = findEntityById(id);

        if (!customer.getEmail().equals(customerRequestDTO.email()) && customerRepository.existsByEmail(customerRequestDTO.email())) {
            throw new EmailDuplicateException();
        }

        customer.setName(customerRequestDTO.name());
        customer.setEmail(customerRequestDTO.email());
        customer.setPhoneNumber(customerRequestDTO.phoneNumber());
        
        customerRepository.save(customer);
    }

    public void deleteCustomer(Long id){
        if (!customerRepository.existsById(id)) {
            throw new EntityNotFoundException("Customer", id);
        }

        customerRepository.deleteById(id);
    }

    private SaleResponseDTO toResponseSale(Sale sale){
        return new SaleResponseDTO(
            sale.getId(), 
            sale.getSaleDate(), 
            sale.getCustomer().getName(), 
            sale.getItems().stream().map(this::toItemResponseDTO).toList(),
            sale.getTotal()
        );
    }

    private  SaleItemResponseDTO toItemResponseDTO(SaleItem item) {
        BigDecimal subtotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        return new SaleItemResponseDTO(
            item.getVideogame().getId(),
            item.getVideogame().getTitle(),
            item.getQuantity(),
            item.getUnitPrice(),
            subtotal);
    }

    private Customer toEntity(CustomerRequestDTO customer){
        return new Customer(
            null,
            customer.name(),
            customer.email(),
            customer.phoneNumber());
    }

    private CustomerResponseDTO toResponse(Customer customer){
        return new CustomerResponseDTO(
            customer.getId(), 
            customer.getName(), 
            customer.getEmail(), 
            customer.getPhoneNumber(), 
            customer.getRegistrationDate()
        );
    }

}
