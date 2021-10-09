package vip.bitcove.nexus.web.component;

import vip.bitcove.nexus.web.data.UserContext;

import java.util.Optional;

public interface Credentials {

    String gen(UserContext up) ;

    Optional<UserContext> verify(String token);

    Optional<String> verify(UserContext up);

    void remove(String pubkey);
}
