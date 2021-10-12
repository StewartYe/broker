package vip.bitcove.nexus.component;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import vip.bitcove.nexus.component.crypto.schnorrkel.sign.KeyPair;
import vip.bitcove.nexus.component.crypto.schnorrkel.sign.SigningContext;
import vip.bitcove.nexus.component.crypto.schnorrkel.utils.HexUtils;
import vip.bitcove.nexus.core.utils.Base58;
import vip.bitcove.nexus.web.component.Sr25519;

import java.nio.ByteBuffer;

public class Sr25519Test {

    @Test
    public void testVerifyingIdentity() throws Exception {
        var key = KeyPair.generateKeyPair();
        var ctx = SigningContext.createSigningContext("identity".getBytes());
        int nonce = 10086;
        var buf = ByteBuffer.allocate(4);
        buf.putInt(nonce);
        var transcript = ctx.bytes(buf.array());
        var signature = HexUtils.bytesToHex(key.sign(transcript).to_bytes());
        System.out.println(signature);
        var pub = key.getPublicKey().toPublicKey();
        Assertions.assertThat(Sr25519.verifyIdentity(signature, Base58.encode(pub), nonce)).isTrue();
    }
}
