package vip.bitcove.nexus.web.controller;

import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.PingMessage;
import vip.bitcove.nexus.component.Markets;
import vip.bitcove.nexus.component.MetaWatchdog;
import vip.bitcove.nexus.core.dto.Exchanger;
import vip.bitcove.nexus.core.dto.Topic;
import vip.bitcove.nexus.dao.repository.ExchangerRepository;
import vip.bitcove.nexus.web.component.Credentials;
import vip.bitcove.nexus.web.component.SingletonWebsocketConfigurator;
import vip.bitcove.nexus.web.component.WsMessageBroker;
import vip.bitcove.nexus.web.component.WsSession;
import vip.bitcove.nexus.web.data.WsIncomingMessage;
import vip.bitcove.nexus.web.data.WsOutgoingMessage;

import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.io.EOFException;
import java.io.IOException;
import java.util.Date;
import java.util.function.BiConsumer;

@Slf4j
@ServerEndpoint(value = "/v2/ws", configurator = SingletonWebsocketConfigurator.class)
@Controller
public class WebsocketController {

    @Autowired
    ExchangerRepository exchangerRepository;
    @Autowired
    WsMessageBroker broker;

    @Autowired
    Credentials credentials;

    @Autowired
    MetaWatchdog watchdog;

    @Autowired
    Markets markets;



    private final ImmutableMap<Class<?>, BiConsumer<WsSession, Object>> handlers = ImmutableMap.of(
            WsIncomingMessage.Marketing.class, (s, o) -> {
                var msg = (WsIncomingMessage.Marketing) o;
                var symbol = watchdog.symbol(msg.getSymbol()).orElseThrow(IllegalArgumentException::new);
                var history = markets.getSticks(symbol.key(), msg.getScale());
                broker.onInit(s.getSession().getId(), history);
                broker.subscribe(s.getSession().getId(),
                        Topic.stickTopic(symbol.key(), msg.getScale().getMillis()).getTopic(),
                        Topic.depthTopic(symbol.key(), 32).getTopic(),
                        Topic.tradeTopic(symbol.key()).getTopic());
            },
            WsIncomingMessage.Auth.class, (s, o) -> {
                var msg = (WsIncomingMessage.Auth) o;
                var pubkey = credentials.verify(msg.getCredential());
                if(  pubkey.isPresent()) {
                    broker.authorize(s.getSession().getId(), pubkey.get());
                }else {
                    Exchanger e = exchangerRepository.findBySecretKey(msg.getCredential());
                    if(e != null && e.expireAt.after(new Date())) {
                        broker.authorize(s.getSession().getId(), e.address);
                    }else {
                        throw new RuntimeException("websocket login error");
                    }
                }

            },
            WsIncomingMessage.Ping.class, (s, o) -> {
                s.write(WsOutgoingMessage.newPongMessage());
            }
    );

    @OnOpen
    public void onOpen(Session session) {
        var s = session.getQueryString();
        boolean debug = !Strings.isNullOrEmpty(s) && s.contains("debug");
        broker.join(session.getId(), new WsSession(session, debug));
    }

    @OnMessage
    public void onPing(PingMessage pingMessage, Session session) throws IOException {
        session.getBasicRemote().sendPong(pingMessage.getPayload());
    }
    @OnClose
    public void onClose(Session session) {
        broker.quite(session.getId());
    }

    @OnMessage
    public void onMessage(String message, Session session) {

        var typeAndData = WsIncomingMessage.parse(message);
        var s = broker.get(session.getId());
        if (s == null) {
            return;
        }
        handlers.get(typeAndData.getFirst()).accept(s, typeAndData.getSecond());
    }


    @OnError
    public void onError(Session session, Throwable error) {
        try {
            broker.quite(session.getId());
            session.close(new CloseReason(CloseReason.CloseCodes.UNEXPECTED_CONDITION, error.getMessage()));
        } catch (IOException e) {
            log.error("close error", e);
        }
    }
}
