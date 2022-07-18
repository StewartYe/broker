package vip.bitcove.nexus.web.data.po.openapi;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class DeleteOrderPO {
    String symbol;
    String orderId;
}
