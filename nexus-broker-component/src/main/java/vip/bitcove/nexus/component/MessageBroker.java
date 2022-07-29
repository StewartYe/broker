package vip.bitcove.nexus.component;

import lombok.extern.slf4j.Slf4j;
import vip.bitcove.nexus.core.dto.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Slf4j
public abstract class MessageBroker<S extends WrappedSession<?>> {

    // sessionId -> WrappedSession
    protected final ConcurrentHashMap<String, S> sessions = new ConcurrentHashMap<>();

    // userId -> WrappedSession
    protected final ConcurrentHashMap<String, Set<S>> authorizedSessions = new ConcurrentHashMap<>();

    protected final ConcurrentHashMap<String, Set<S>> topics = new ConcurrentHashMap<>();

    public void join(String sessionId, S session) {
        sessions.put(sessionId, session);
        log.debug("{} joined", sessionId);
    }

    public void quite(String sessionId) {
        var wrapped = sessions.remove(sessionId);
        if (wrapped != null) {
            if (wrapped.getIdentity() != null) {
                authorizedSessions.computeIfPresent(wrapped.getIdentity(),(p,set) ->{
                    set.remove(wrapped);
                    return set;
                });
            }
            for (var topic : wrapped.getInterests()) {
                topics.computeIfPresent(topic, (t, sessions) -> {
                    sessions.remove(wrapped);
                    return sessions;
                });
            }
            log.debug("{} quited, remove {} from topics", sessionId, wrapped.getInterests());
        }
    }

    public S get(String sessionId) {
        return sessions.get(sessionId);
    }

    public void authorize(String sessionId, String pubkey) {
        var session = sessions.get(sessionId);
        if (session != null) {
            session.attach(pubkey);
           // authorizedSessions.put(pubkey, session);
            authorizedSessions.compute(pubkey, (p, set) -> {
                if(set == null) {
                    var init = new CopyOnWriteArraySet<S>();
                    init.add(session);
                    return init;
                }else {
                    set.add(session);
                    return set;
                }
            });
            log.debug("{} authorized as {}", session.getSession(), pubkey);
        }
    }

    public void subscribe(String sessionId, String... overrides) {
        var session = sessions.get(sessionId);
        if (session != null) {
            var old = session.register(overrides);
            for (var topic : old) {
                topics.computeIfPresent(topic, (t, sessions) -> {
                    sessions.remove(session);
                    return sessions;
                });
                log.debug("{} removed from {}, {} remain", session, topic, topics.get(topic).size());
            }
            for (var topic : overrides) {
                topics.compute(topic, (t, set) -> {
                    if (set == null) {
                        var init = new CopyOnWriteArraySet<S>();
                        init.add(session);
                        return init;
                    } else {
                        set.add(session);
                        return set;
                    }
                });
                log.debug("{} added into {}, {} remain", session, topic, topics.get(topic).size());
            }
            log.debug("{} changes the topics from {} to {}", session.getSession(), old, overrides);
        }
    }

    public abstract void onInit(String sessionId, List<Stick> sticks);

    public abstract void onOrderUpdate(PersistentOrder order, ClearingResult cr, List<ClearingResult> makers);

    public abstract void onStickOpen(Stick stick);

    public abstract void onStickClose(Stick stick);

    public abstract void onTrades(List<ClearingResult> trades, Symbol symbol);

    public abstract void onDepthAndMarketUpdate(DepthAndMarket depth, Topic topic);

}
