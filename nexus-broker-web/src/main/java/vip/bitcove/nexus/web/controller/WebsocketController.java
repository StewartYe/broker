package vip.bitcove.nexus.web.controller;

import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import vip.bitcove.nexus.component.Markets;
import vip.bitcove.nexus.component.MetaWatchdog;
import vip.bitcove.nexus.core.dto.Symbol;
import vip.bitcove.nexus.core.dto.Topic;
import vip.bitcove.nexus.web.component.Credentials;
import vip.bitcove.nexus.web.component.SingletonWebsocketConfigurator;
import vip.bitcove.nexus.web.component.WsMessageBroker;
import vip.bitcove.nexus.web.component.WsSession;
import vip.bitcove.nexus.web.data.WsIncomingMessage;
import vip.bitcove.nexus.web.data.WsOutgoingMessage;

import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.function.BiConsumer;

@Slf4j
@ServerEndpoint(value = "/v2/ws", configurator = SingletonWebsocketConfigurator.class)
@Controller
public class WebsocketController {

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
                Symbol symbol = null;
                for(int i = 0; i <5; i++) {
                    var ss =  watchdog.symbol(msg.getSymbol());
                    if(ss.isPresent()) {
                        symbol = ss.get();
                        break;
                    }
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }

                var history = markets.getSticks(symbol.key(), msg.getScale());
                broker.onInit(s.getSession().getId(), history);
                broker.subscribe(s.getSession().getId(),
                        Topic.stickTopic(symbol.key(), msg.getScale().getMillis()).getTopic(),
                        Topic.depthTopic(symbol.key(), 32).getTopic(),
                        Topic.tradeTopic(symbol.key()).getTopic());
            },
            WsIncomingMessage.Auth.class, (s, o) -> {
                var msg = (WsIncomingMessage.Auth) o;
                var pubkey = credentials.verify(msg.getCredential()).orElseThrow();
                broker.authorize(s.getSession().getId(), pubkey);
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
            log.debug("", error);
            session.close(new CloseReason(CloseReason.CloseCodes.UNEXPECTED_CONDITION, error.getMessage()));
        } catch (IOException e) {
            log.debug("", e);
        }
    }
}
