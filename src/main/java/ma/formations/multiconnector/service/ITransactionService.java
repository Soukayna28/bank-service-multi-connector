package ma.formations.multiconnector.service;

import ma.formations.multiconnector.dtos.transaction.AddWirerTransferRequest;
import ma.formations.multiconnector.dtos.transaction.AddWirerTransferResponse;
import ma.formations.multiconnector.dtos.transaction.TransactionDto;
import ma.formations.multiconnector.dtos.transaction.GetTransactionListRequest;

import java.util.Date;
import java.util.List;

public interface ITransactionService {
    AddWirerTransferResponse wiredTransfer(AddWirerTransferRequest dto);
    List<TransactionDto> getTransactions(String rib, Date dateFrom, Date dateTo);
    List<TransactionDto> getTransactions(GetTransactionListRequest dto);
}
