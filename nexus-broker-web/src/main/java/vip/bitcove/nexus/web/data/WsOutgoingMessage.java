package vip.bitcove.nexus.web.data;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import vip.bitcove.nexus.core.dto.Depth;
import vip.bitcove.nexus.core.dto.DepthAndMarket;
import vip.bitcove.nexus.core.dto.Stick;
import vip.bitcove.nexus.web.data.vo.OrderVO;
import vip.bitcove.nexus.web.data.vo.StickVo;
import vip.bitcove.nexus.web.data.vo.TradeVO;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Accessors(chain = true)
public class WsOutgoingMessage<T> {

    int type;

    T data;

    public static WsOutgoingMessage<List<Stick>> newInitMessage(List<Stick> history) {
        return new WsOutgoingMessage<>(1, history);
    }

    public static WsOutgoingMessage<StickVo> newStickCloseMessage(StickVo close) {
        return new WsOutgoingMessage<>(2, close);
    }

    public static WsOutgoingMessage<StickVo> newStickOpenMessage(StickVo open) {
        return new WsOutgoingMessage<>(3, open);
    }

    public static WsOutgoingMessage<List<TradeVO>> newTradesMessage(List<TradeVO> trades) {
        return new WsOutgoingMessage<>(4, trades);
    }

    public static WsOutgoingMessage<OrderVO> newOrderUpdatingMessage(OrderVO order) {
        return new WsOutgoingMessage<>(5, order);
    }

    public static WsOutgoingMessage<DepthAndMarket> newDepthAndMarketMessage(DepthAndMarket depth) {
        return new WsOutgoingMessage<>(6, depth);
    }

    public static WsOutgoingMessage<String> newPongMessage() {
        return new WsOutgoingMessage<>(0, "pong");
    }
}
