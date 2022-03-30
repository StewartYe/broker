package vip.bitcove.nexus.web.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;
import vip.bitcove.nexus.core.dto.Depth;
import vip.bitcove.nexus.web.data.vo.MarketVO;

@AllArgsConstructor
@Data
@Accessors(chain = true)
public class DepthAndMarket {

    Depth depth;
    MarketVO market;
}
