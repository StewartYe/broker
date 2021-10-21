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
        var ctx = SigningContext.createSigningContext("substrate".getBytes());
        int nonce = 10000;
        var buf = ByteBuffer.allocate(4);
        buf.putInt(nonce);
        var transcript = ctx.bytes(buf.array());
        var signature = HexUtils.bytesToHex(key.sign(transcript).to_bytes());
        var pub = key.getPublicKey().toPublicKey();
        var ss58check = new byte[pub.length + 3];
        ss58check[0] = 42;
        System.arraycopy(pub, 0, ss58check, 1, pub.length);
        Assertions.assertThat(Sr25519.verifyIdentity(signature, Base58.encode(ss58check), nonce)).isTrue();
    }

    @Test
    public void testForPlugin() throws Exception {
        int nonce = 10000;
        String pub = "5HWPN5SQrYKE9fWAAnfNw59WkporjZH5JPKetwsPjzGqW7hb";
        String sign = "0x14b89cc45ac8a0551570bf82b866bcb381b69702d99bf01e77588ff39cfb555f8867fa3821ae1cd64b3d327b518ae98996940912713056de918e441aa7d53b80";
        Assertions.assertThat(Sr25519.verifyIdentity(sign, pub, nonce)).isTrue();
    }
}
