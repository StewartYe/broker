package vip.bitcove.nexus.component;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import vip.bitcove.nexus.component.crypto.schnorrkel.debuggor.sign.KeyPair;
import vip.bitcove.nexus.component.crypto.schnorrkel.debuggor.sign.SigningContext;
import vip.bitcove.nexus.component.crypto.schnorrkel.debuggor.utils.HexUtils;
import vip.bitcove.nexus.core.utils.Base58;
import vip.bitcove.nexus.web.component.Sr25519;

public class Sr25519Test {

    @Test
    public void testVerifyingIdentity() throws Exception {
        var key = KeyPair.generateKeyPair();
        var ctx = SigningContext.createSigningContext("substrate".getBytes());
        String nonce = "hello,world";
        var transcript = ctx.bytes(nonce.getBytes());
        var signature = HexUtils.bytesToHex(key.sign(transcript).to_bytes());
        var pub = key.getPublicKey().toPublicKey();
        var ss58check = new byte[pub.length + 3];
        ss58check[0] = 42;
        System.arraycopy(pub, 0, ss58check, 1, pub.length);
        Assertions.assertThat(Sr25519.verifyIdentity(signature, Base58.encode(ss58check), nonce)).isTrue();
    }

}
