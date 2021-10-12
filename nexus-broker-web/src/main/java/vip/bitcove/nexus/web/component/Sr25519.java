package vip.bitcove.nexus.web.component;

import vip.bitcove.nexus.component.crypto.schnorrkel.sign.KeyPair;
import vip.bitcove.nexus.component.crypto.schnorrkel.sign.SigningContext;
import vip.bitcove.nexus.component.crypto.schnorrkel.utils.HexUtils;
import vip.bitcove.nexus.core.utils.Base58;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Base64;

public class Sr25519 {

    public static boolean verifyIdentity(String signature, String pubkey, int nonce) {
        try {
            byte[] sign = HexUtils.hexToBytes(signature);
            var pub = KeyPair.fromPublicKey(Base58.decode(pubkey));
            ByteBuffer b = ByteBuffer.allocate(4);
            b.order(ByteOrder.BIG_ENDIAN);
            b.putInt(nonce);
            var msg = b.array();
            SigningContext ctx = SigningContext.createSigningContext("identity".getBytes());
            var transcript = ctx.bytes(msg);
            return pub.verify(transcript, sign);
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean verifyCmd(String signature, String pubkey, String base64) {
        try {
            byte[] sign = HexUtils.hexToBytes(signature);
            byte[] msg = Base64.getDecoder().decode(base64);
            var pub = KeyPair.fromPublicKey(Base58.decode(pubkey));
            // TODO
            var ctx = SigningContext.createSigningContext("transparent".getBytes());
            var transcript = ctx.bytes(msg);
            return pub.verify(transcript, sign);
        } catch (Exception ignore) {
            return false;
        }
    }
}
