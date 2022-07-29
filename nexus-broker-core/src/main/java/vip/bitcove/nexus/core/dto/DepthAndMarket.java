package vip.bitcove.nexus.core.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

@AllArgsConstructor
@Data
@Accessors(chain = true)
public class DepthAndMarket {

    Depth depth;
    Market market;
    String symbol;
}
