package ma.formations.multiconnector.dtos.transaction;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetTransactionListRequest {
    private String rib;
    private String dateFrom;
    private String dateTo;
}
