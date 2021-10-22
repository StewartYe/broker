package vip.bitcove.nexus.web.component;

import java.util.Optional;

public interface Credentials {

    String initToken(String pubkey) ;

    Optional<String> verify(String token);

    void remove(String pubkey);

    String nonce();

    Optional<String> consume(String nonce);
}
