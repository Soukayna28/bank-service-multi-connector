package ma.formations.multiconnector.presentation.grpc;

import io.grpc.stub.StreamObserver;
import lombok.AllArgsConstructor;
import ma.formations.multiconnector.dtos.bankaccount.AddBankAccountRequest;
import ma.formations.multiconnector.dtos.bankaccount.AddBankAccountResponse;
import ma.formations.multiconnector.dtos.bankaccount.BankAccountDto;
import ma.formations.multiconnector.dtos.customer.*;
import ma.formations.multiconnector.dtos.transaction.AddWirerTransferRequest;
import ma.formations.multiconnector.dtos.transaction.AddWirerTransferResponse;
import ma.formations.multiconnector.dtos.transaction.GetTransactionListRequest;
import ma.formations.multiconnector.dtos.transaction.TransactionDto;
import ma.formations.multiconnector.grpc.stub.Bank;
import ma.formations.multiconnector.grpc.stub.BankServiceGrpc;
import ma.formations.multiconnector.service.IBankAccountService;
import ma.formations.multiconnector.service.ICustomerService;
import ma.formations.multiconnector.service.ITransactionService;
import net.devh.boot.grpc.server.service.GrpcService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
@GrpcService
public class BankGrpcController extends BankServiceGrpc.BankServiceImplBase {
    private ICustomerService customerService;
    private IBankAccountService bankAccountService;
    private ModelMapper modelMapper;
    private ITransactionService transactionService;

    @Override
    public void customers(Bank.CustomersRequest request, StreamObserver<Bank.CustomersResponse> responseObserver) {
        List<CustomerDto> customers = customerService.getAllCustomers();
        Bank.CustomersResponse response = Bank.CustomersResponse.newBuilder().
                addAllCustomers(
                        customers.stream().map(customerDto ->
                                        customerProto(customerDto)).
                                collect(Collectors.toList())).
                build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void customerByIdentity(Bank.CustomerByIdentityRequest request, StreamObserver<Bank.CustomerByIdentityResponse> responseObserver) {
        CustomerDto customerDto = customerService.getCustomByIdentity(request.getIdentityRef());
        Bank.CustomerByIdentityResponse response = Bank.CustomerByIdentityResponse.newBuilder().
                setCustomer(customerProto(customerDto)).
                build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void createCustomer(Bank.CreateCustomerRequest request, StreamObserver<Bank.CreateCustomerResponse> responseObserver) {
        AddCustomerResponse addCustomerResponse = customerService.createCustomer(modelMapper.map(request, AddCustomerRequest.class));
        Bank.CreateCustomerResponse response = Bank.CreateCustomerResponse.newBuilder().
                setMessage(addCustomerResponse.getMessage()).
                setCustomer(customerProto(addCustomerResponse.getId(), addCustomerResponse.getUsername(), addCustomerResponse.getIdentityRef(), addCustomerResponse.getFirstname(), addCustomerResponse.getLastname())).
                build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void updateCustomer(Bank.UpdateCustomerRequest request, StreamObserver<Bank.UpdateCustomerResponse> responseObserver) {

        UpdateCustomerResponse updateCustomerResponse = customerService.updateCustomer(
                request.getIdentityRef(), modelMapper.map(request.getUpdatedCustomer(), UpdateCustomerRequest.class));
        Bank.UpdateCustomerResponse response = Bank.UpdateCustomerResponse.newBuilder().
                setMessage(updateCustomerResponse.getMessage()).
                setCustomer(customerProto(updateCustomerResponse.getId(), updateCustomerResponse.getUsername(), updateCustomerResponse.getIdentityRef(), updateCustomerResponse.getFirstname(), updateCustomerResponse.getLastname())).
                build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void deleteCustomer(Bank.DeleteCustomerRequest request, StreamObserver<Bank.DeleteCustomerResponse> responseObserver) {
        String message = customerService.deleteCustomerByIdentityRef(request.getIdentityRef());
        Bank.DeleteCustomerResponse response = Bank.DeleteCustomerResponse.newBuilder().
                setMessage(message).
                build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }


    @Override
    public void bankAccounts(Bank.BankAccountsRequest request, StreamObserver<Bank.BankAccountsResponse> responseObserver) {
        List<BankAccountDto> bankAccounts = bankAccountService.getAllBankAccounts();
        Bank.BankAccountsResponse response = Bank.BankAccountsResponse.newBuilder().
                addAllBankAccount(
                        bankAccounts.stream().
                                map(bankAccount -> accountProto(bankAccount)).
                                collect(Collectors.toList())).
                build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void bankAccountByRib(Bank.BankAccountByRibRequest request, StreamObserver<Bank.BankAccountByRibResponse> responseObserver) {
        BankAccountDto bankAccount = bankAccountService.getBankAccountByRib(request.getRib());

        Bank.BankAccountByRibResponse response = Bank.BankAccountByRibResponse.newBuilder().
                setBankAccount(accountProto(bankAccount)).
                build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void addBankAccount(Bank.AddBankAccountRequest request, StreamObserver<Bank.AddBankAccountResponse> responseObserver) {
        AddBankAccountResponse addBankAccountResponse = bankAccountService.saveBankAccount(
                modelMapper.map(request, AddBankAccountRequest.class));
        Bank.AddBankAccountResponse response = Bank.AddBankAccountResponse.newBuilder().
                setMessage(addBankAccountResponse.getMessage()).
                setBankAccount(accountProto(addBankAccountResponse.getId(), addBankAccountResponse.getRib(), addBankAccountResponse.getAmount(), addBankAccountResponse.getCreatedAt(), addBankAccountResponse.getAccountStatus().name(), addBankAccountResponse.getCustomer())).
                build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void addWirerTransfer(Bank.AddWirerTransferRequest request, StreamObserver<Bank.AddWirerTransferResponse> responseObserver) {
        AddWirerTransferResponse addWirerTransferResponse = transactionService.wiredTransfer(modelMapper.map(request, AddWirerTransferRequest.class));
        Bank.AddWirerTransferResponse response = Bank.AddWirerTransferResponse.newBuilder().
                setMessage(addWirerTransferResponse.getMessage()).
                setTransactionFrom(transactionProto(addWirerTransferResponse.getTransactionFrom())).
                setTransactionTo(transactionProto(addWirerTransferResponse.getTransactionTo())).
                build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getTransactions(Bank.GetTransactionsRequest request, StreamObserver<Bank.GetTransactionsResponse> responseObserver) {
        List<TransactionDto> transactions = transactionService.getTransactions(modelMapper.map(request, GetTransactionListRequest.class));
        Bank.GetTransactionsResponse response = Bank.GetTransactionsResponse.newBuilder().
                addAllTransaction(transactions.stream().
                        map(transactionDto -> transactionProto(transactionDto)).
                        collect(Collectors.toList())).
                build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();

    }
    private Bank.CustomerDTO customerProto(CustomerDto dto) {
        return customerProto(dto.getId(), dto.getUsername(), dto.getIdentityRef(), dto.getFirstname(), dto.getLastname());
    }

    private Bank.CustomerDTO customerProto(Long id, String username, String identity, String first, String last) {
        return Bank.CustomerDTO.newBuilder().setId(id == null ? 0L : id)
                .setUsername(username).setIdentityRef(identity).setFirstname(first).setLastname(last).build();
    }

    private Bank.BankAccountDto accountProto(BankAccountDto dto) {
        return accountProto(dto.getId(), dto.getRib(), dto.getAmount(), dto.getCreatedAt(), dto.getAccountStatus().name(), dto.getCustomer());
    }

    private Bank.BankAccountDto accountProto(Long id, String rib, Double amount, String createdAt, String status, CustomerDto customer) {
        Bank.BankAccountDto.Builder builder = Bank.BankAccountDto.newBuilder().setId(id == null ? 0L : id)
                .setRib(rib).setAmount(amount).setCreatedAt(createdAt).setAccountStatus(status);
        if (customer != null) builder.setCustomer(customerProto(customer));
        return builder.build();
    }

    private Bank.TransactionDto transactionProto(TransactionDto dto) {
        return Bank.TransactionDto.newBuilder().setCreatedAt(dto.getCreatedAt())
                .setTransactionType(dto.getTransactionType()).setAmount(dto.getAmount())
                .setBankAccount(accountProto(dto.getBankAccount()))
                .setUser(Bank.UserDto.newBuilder().setUsername(dto.getUser().getUsername())
                        .setFirstname(dto.getUser().getFirstname()).setLastname(dto.getUser().getLastname()).build()).build();
    }
}
