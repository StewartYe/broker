package vip.bitcove.nexus.component;

import lombok.Getter;

import java.util.*;

@Getter
public abstract class WrappedSession<T> {

    T session;

    String identity;

    boolean debug;

    List<String> interests;

    protected WrappedSession(T session) {
        this(session, false);
    }

    protected WrappedSession(T session, boolean debug) {
        this.session = session;
        this.debug = debug;
        interests = new LinkedList<>();
    }

    synchronized void attach(String pubkey) {
        identity = pubkey;
    }

    synchronized List<String> register(String... topic) {
        var swap = new ArrayList<>(interests);
        interests.clear();
        interests.addAll(Arrays.asList(topic));
        return swap;
    }

    public abstract void write(Object msg);

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        WrappedSession<?> that = (WrappedSession<?>) o;
        return Objects.equals(session, that.session);
    }

    @Override
    public int hashCode() {
        return Objects.hash(session);
    }
}
