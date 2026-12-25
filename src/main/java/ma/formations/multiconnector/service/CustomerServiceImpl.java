package ma.formations.multiconnector.service;

import lombok.AllArgsConstructor;
import ma.formations.multiconnector.dao.CustomerRepository;
import ma.formations.multiconnector.dtos.customer.UpdateCustomerRequest;
import ma.formations.multiconnector.dtos.customer.UpdateCustomerResponse;
import ma.formations.multiconnector.dtos.customer.AddCustomerRequest;
import ma.formations.multiconnector.dtos.customer.AddCustomerResponse;
import ma.formations.multiconnector.dtos.customer.CustomerConverter;
import ma.formations.multiconnector.dtos.customer.CustomerDto;
import ma.formations.multiconnector.service.exception.BusinessException;
import ma.formations.multiconnector.service.model.Customer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@AllArgsConstructor
public class CustomerServiceImpl implements ICustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerConverter customerConverter;

    @Override
    public List<CustomerDto> getAllCustomers() {
        return customerConverter.customerDtos(customerRepository.findAll());
    }


    @Override
    public AddCustomerResponse createCustomer(AddCustomerRequest addCustomerRequest) {
        Customer bo = customerConverter.addCustomerRequestToCustomer(addCustomerRequest);
        String identityRef = bo.getIdentityRef();
        String username = bo.getUsername();

        customerRepository.findByIdentityRef(identityRef).ifPresent(a ->
                {
                    throw new BusinessException(String.format("Customer with the same identity [%s] exist", identityRef));
                }
        );

        customerRepository.findByUsername(username).ifPresent(a ->
                {
                    throw new BusinessException(String.format("The username [%s] is already used", username));
                }
        );

        AddCustomerResponse response = customerConverter.customerToAddCustomerResponse(customerRepository.save(bo));
        response.setMessage(String.format("Customer : [identity= %s,First Name= %s, Last Name= %s, username= %s] was created with success",
                response.getIdentityRef(), response.getFirstname(), response.getLastname(), response.getUsername()));
        return response;
    }

    @Override
    public CustomerDto getCustomByIdentity(String identity) {
        return customerConverter.customerToCustomerDTO(customerRepository.findByIdentityRef(identity).orElseThrow(
                () -> new BusinessException(String.format("No Customer with identity [%s] exist ", identity))));
    }
    @Override
    public UpdateCustomerResponse updateCustomer(String identityRef, UpdateCustomerRequest dto) {
        Customer customer = customerRepository.findByIdentityRef(identityRef)
                .orElseThrow(() -> new BusinessException("No Customer with identity " + identityRef));
        customerRepository.findByUsername(dto.getUsername()).ifPresent(existing -> {
            if (!existing.getId().equals(customer.getId())) {
                throw new BusinessException("The username " + dto.getUsername() + " is already used");
            }
        });
        customer.setUsername(dto.getUsername());
        customer.setFirstname(dto.getFirstname());
        customer.setLastname(dto.getLastname());
        Customer saved = customerRepository.save(customer);
        return UpdateCustomerResponse.builder().id(saved.getId())
                .identityRef(saved.getIdentityRef()).username(saved.getUsername())
                .firstname(saved.getFirstname()).lastname(saved.getLastname())
                .message("Customer updated with success").build();
    }

    @Override
    public String deleteCustomerByIdentityRef(String identityRef) {
        Customer customer = customerRepository.findByIdentityRef(identityRef)
                .orElseThrow(() -> new BusinessException("No Customer with identity " + identityRef));
        if ((customer.getBankAccounts() != null && !customer.getBankAccounts().isEmpty())
                || (customer.getBankAccountTransactionList() != null && !customer.getBankAccountTransactionList().isEmpty())) {
            throw new BusinessException("Cannot delete a customer with accounts or transactions");
        }
        customerRepository.delete(customer);
        return "Customer with identity " + identityRef + " is removed";
    }
}
