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

    @Test
    public void testForPlugin() throws Exception {
        int nonce = 10000;
        String pub = "5HWPN5SQrYKE9fWAAnfNw59WkporjZH5JPKetwsPjzGqW7hb";
        String sign = "0x14b89cc45ac8a0551570bf82b866bcb381b69702d99bf01e77588ff39cfb555f8867fa3821ae1cd64b3d327b518ae98996940912713056de918e441aa7d53b80";
        Assertions.assertThat(Sr25519.verifyIdentity(sign, pub, "")).isTrue();
    }

    @Test
    public void testForPlugin2() throws Exception {
        String pub = "5HmEPTkbaFU7vSLgCj8dpqbrjRqd88HB3a1UFBx4vxHbaz2F";
        String sign = "0xbc68a64de0b75e5c371fc95b5b32f42c46889794f07d057e92092ae4e766385146fffcf787808e5a40ead5bd6901194bc8b80907b6427d38540a73ca588e548d";
        Assertions.assertThat(Sr25519.verifyIdentity(sign, pub, "")).isTrue();
    }

    @Test
    public void testForPlugin3() throws Exception {
        String pub = "5HmEPTkbaFU7vSLgCj8dpqbrjRqd88HB3a1UFBx4vxHbaz2F";
        String sign = "0x9a011cb85ad2480082f6703b8460fa8520bcc2d3b7e87f67df9a4a9e69982132e5ad0f049d4aef32ef3edf4a3577834e3474a85718081bfa70893ccdc85e738c";
        Assertions.assertThat(Sr25519.verifyIdentity(sign, pub, "")).isTrue();
    }

    @Test
    public void testForPlugin4() throws Exception {
        String pub = "5HmEPTkbaFU7vSLgCj8dpqbrjRqd88HB3a1UFBx4vxHbaz2F";
        String sign = "0x169d796416023558ef5c2580ef38c1c4f43f3c06f76ceab2412e6fc5d486a36eb0a9cb808dd4eb72f6264b4113c1a722479be205edc84d6ac5403d33d09b0087";
        Assertions.assertThat(Sr25519.verifyIdentity(sign, pub,"")).isTrue();
    }
}
