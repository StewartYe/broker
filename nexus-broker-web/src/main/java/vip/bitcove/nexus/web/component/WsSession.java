package vip.bitcove.nexus.web.component;

import lombok.extern.slf4j.Slf4j;
import vip.bitcove.nexus.component.WrappedSession;

import javax.websocket.Session;
import java.io.IOException;

@Slf4j
public class WsSession extends WrappedSession<Session> {

    public WsSession(Session session) {
        super(session);
    }

    public WsSession(Session session, boolean debug) {
        super(session, debug);
    }

    @Override
    public synchronized void write(Object msg) {
        try {
            if (isDebug()) {
                getSession().getBasicRemote().sendText(WsMessageSerializer.serializeToJson(msg));
            } else {
                getSession().getBasicRemote().sendBinary(WsMessageSerializer.serializeToCompressed(msg));
            }
        } catch (IOException e) {
            log.debug("error occur while write message", e);
            try {
                getSession().close();
            } catch (IOException ignore) {
            }
        } catch (Exception ex) {
            log.debug("push error", ex);
        }
    }
}
