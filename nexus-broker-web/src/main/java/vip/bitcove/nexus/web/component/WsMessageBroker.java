package vip.bitcove.nexus.web.component;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import vip.bitcove.nexus.component.MessageBroker;
import vip.bitcove.nexus.component.MetaWatchdog;
import vip.bitcove.nexus.core.dto.*;
import vip.bitcove.nexus.dao.repository.ClearingResultRepository;
import vip.bitcove.nexus.web.data.WsOutgoingMessage;
import vip.bitcove.nexus.web.data.vo.OrderVO;
import vip.bitcove.nexus.web.data.vo.StickVo;
import vip.bitcove.nexus.web.data.vo.TradeVO;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@EnableScheduling
@Component
public class WsMessageBroker extends MessageBroker<WsSession> {

    @Autowired
    Blowfish blowfish;

    @Autowired
    ClearingResultRepository clearingResultRepository;

    @Autowired
    private MetaWatchdog watchdog;

    @Scheduled(initialDelay = 500, fixedDelay = 5000)
    public void ping() {
        sessions.values().forEach(s -> {
            try {
                s.getSession().getBasicRemote().sendPing(ByteBuffer.wrap("A".getBytes(StandardCharsets.UTF_8)));
            } catch (IOException e) {
                try {
                    s.getSession().close();
                } catch (IOException ex) {

                }
            }
        });
    }

    @Override
    public void onInit(String sessionId, List<Stick> sticks) {
        var session = sessions.get(sessionId);
        if (session != null) {
            session.write(WsOutgoingMessage.newInitMessage(sticks));
        }
    }

    @Override
    public void onOrderUpdate(PersistentOrder order, ClearingResult cr, List<ClearingResult> makers) {
        try {


            var sessions = authorizedSessions.get(order.getUserId());
            if (!ObjectUtils.isEmpty(sessions)) {
                Symbol symbol = watchdog.symbol(order.getBase(), order.getQuote()).orElseThrow();
                if (order.getStatus().equals(OrderStatus.REJECT.getCode())) {
                    OrderVO vo = new OrderVO().setStatus(order.getStatus()).setOrderId(blowfish.encryptLong(order.getId()));
                    vo.setSymbol(symbol.name());
                    sessions.forEach(session -> {
                        session.write(WsOutgoingMessage.newOrderUpdatingMessage(vo));
                        log.info("order update1: {}", JSONObject.toJSONString(vo));
                    });
                    return;
                }
                OrderVO vo = OrderVO.valueOf(order, symbol);
                if (cr != null) {
                    if (cr.getRole().equals(Role.MAKER.getCode())) {
                        TradeVO tradeVO = new TradeVO(cr, symbol);
                        vo.setTrades(Arrays.asList(tradeVO));
                    } else {
                        if (vo.getStatus().equals(OrderStatus.FILLED.getCode()) || vo.getStatus().equals(OrderStatus.PARTIAL_FILLED.getCode()) || vo.getStatus().equals(OrderStatus.CONDITIONAL_CANCELED.getCode())) {
                            var tradevos = new ArrayList<TradeVO>();
                            for (ClearingResult c : makers) {
                                tradevos.add(new TradeVO(c, symbol));
                            }
                            vo.setTrades(tradevos);
                        }

                    }
                }
                vo.setOrderId(blowfish.encryptLong(order.getId()));
                vo.setSymbol(symbol.name());
                sessions.forEach(session -> {
                    session.write(WsOutgoingMessage.newOrderUpdatingMessage(vo));
                    log.info("order update: {}", JSONObject.toJSONString(vo));
                });
            }
        } catch (Exception e) {
            log.error("推送订单更新错误", e);
        }
    }

    @Override
    public void onStickOpen(Stick stick) {
        try {

            Topic topic = Topic.stickTopic(stick.key(), stick.getScale());
            var set = topics.getOrDefault(topic.getTopic(), Collections.emptySet());
            set.forEach(s -> s.write(WsOutgoingMessage.newStickOpenMessage(StickVo.from(stick, watchdog))));
        } catch (Exception e) {
            log.error("推送开启stick错误", e);
        }
    }

    @Override
    public void onStickClose(Stick stick) {
        try {
            Topic topic = Topic.stickTopic(stick.key(), stick.getScale());
            var set = topics.getOrDefault(topic.getTopic(), Collections.emptySet());
            set.forEach(s -> s.write(WsOutgoingMessage.newStickCloseMessage(StickVo.from(stick, watchdog))));
        } catch (Exception e) {
            log.error("推送关闭stick错误", e);
        }
    }

    @Override
    public void onTrades(List<ClearingResult> crs, Symbol symbol) {
        try {
            if (!crs.isEmpty()) {
                Topic topic = Topic.tradeTopic(crs.get(0).key());
                var set = topics.getOrDefault(topic.getTopic(), Collections.emptySet());
                var trades = crs.stream().filter(t -> t.getRole() == Role.MAKER.getCode()).map(c -> new TradeVO(c, symbol)).collect(Collectors.toList());
                if (!trades.isEmpty()) {
                    set.forEach(s -> s.write(WsOutgoingMessage.newTradesMessage(trades)));
                }
            }
        } catch (Exception e) {
            log.error("推送实时成交错误", e);
        }
    }

    @Override
    public void onDepthAndMarketUpdate(DepthAndMarket dm, Topic topic) {
        var set = topics.getOrDefault(topic.getTopic(), Collections.emptyNavigableSet());
        set.forEach(s ->
        {
            try {
                s.write(WsOutgoingMessage.newDepthAndMarketMessage(dm));
            } catch (Exception e) {
                log.error("推送盘口错误", e);
            }
        });
    }

}
