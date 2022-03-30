package vip.bitcove.nexus.web.component;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import vip.bitcove.nexus.component.MessageBroker;
import vip.bitcove.nexus.component.MetaWatchdog;
import vip.bitcove.nexus.core.dto.*;
import vip.bitcove.nexus.web.data.DepthAndMarket;
import vip.bitcove.nexus.web.data.WsOutgoingMessage;
import vip.bitcove.nexus.web.data.vo.OrderVO;
import vip.bitcove.nexus.web.data.vo.TradeVO;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
public class WsMessageBroker extends MessageBroker<WsSession> {

    @Autowired
    Blowfish blowfish;

    @Autowired
    private MetaWatchdog watchdog;

    @Override
    public void onInit(String sessionId, List<Stick> sticks) {
        var session = sessions.get(sessionId);
        if (session != null) {
            session.write(WsOutgoingMessage.newInitMessage(sticks));
        }
    }

    @Override
    public void onOrderUpdate(PersistentOrder order) {
        log.info("订单更新:::" + JSONObject.toJSONString(order));
        var session = authorizedSessions.get(order.getUserId());
        if (session != null) {
            log.info("订单更新_找到session:::" + JSONObject.toJSONString(order));
            Symbol symbol = watchdog.symbol(order.getBase(), order.getQuote()).orElseThrow();
            OrderVO vo = OrderVO.valueOf(order, symbol);
            vo.setOrderId(blowfish.encryptLong(order.getId()));
            vo.setSymbol(symbol.name());
            session.write(WsOutgoingMessage.newOrderUpdatingMessage(vo));
        }
    }

    @Override
    public void onStickOpen(Stick stick) {
        Topic topic = Topic.stickTopic(stick.key(), stick.getScale());
        var set = topics.getOrDefault(topic.getTopic(), Collections.emptySet());
        set.forEach(s -> s.write(WsOutgoingMessage.newStickOpenMessage(stick)));
    }

    @Override
    public void onStickClose(Stick stick) {
        Topic topic = Topic.stickTopic(stick.key(), stick.getScale());
        var set = topics.getOrDefault(topic.getTopic(), Collections.emptySet());
        set.forEach(s -> s.write(WsOutgoingMessage.newStickCloseMessage(stick)));
    }

    @Override
    public void onTrades(List<ClearingResult> crs, Symbol symbol) {
        if (!crs.isEmpty()) {
            Topic topic = Topic.tradeTopic(crs.get(0).key());
            var set = topics.getOrDefault(topic.getTopic(), Collections.emptySet());
            var trades = crs.stream().filter(t -> t.getRole() == Role.MAKER.getCode()).map(c -> new TradeVO(c, symbol)).collect(Collectors.toList());
            if (!trades.isEmpty()) {
                set.forEach(s -> s.write(WsOutgoingMessage.newTradesMessage(trades)));
            }
        }
    }

    @Override
    public void onDepthUpdate(Depth depth) {
        Topic topic = Topic.depthTopic(depth.key(), depth.getDepth());
        var set = topics.getOrDefault(topic.getTopic(), Collections.emptyNavigableSet());
        set.forEach(s -> s.write(WsOutgoingMessage.newDepthMessage(depth)));
    }


}
