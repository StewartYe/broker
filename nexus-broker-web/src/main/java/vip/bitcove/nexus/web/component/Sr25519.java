package vip.bitcove.nexus.web.component;

import vip.bitcove.nexus.component.crypto.schnorrkel.sign.KeyPair;
import vip.bitcove.nexus.component.crypto.schnorrkel.sign.SigningContext;
import vip.bitcove.nexus.component.crypto.schnorrkel.utils.HexUtils;
import vip.bitcove.nexus.core.utils.Base58;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Base64;

public class Sr25519 {

    public static boolean verifyIdentity(String signature, String ss58check, int nonce) {
        try {
            byte[] sign = HexUtils.hexToBytes(signature);
            byte[] ss58 = Base58.decode(ss58check);
            byte[] keybytes = new byte[ss58.length - 3];
            System.arraycopy(ss58, 1, keybytes, 0, ss58.length - 3);
            var pub = KeyPair.fromPublicKey(keybytes);
            ByteBuffer b = ByteBuffer.allocate(4);
            b.order(ByteOrder.BIG_ENDIAN);
            b.putInt(nonce);
            var msg = b.array();
            System.out.println(HexUtils.bytesToHex(msg));
            SigningContext ctx = SigningContext.createSigningContext("substrate".getBytes());
            var transcript = ctx.bytes(msg);
            return pub.verify(transcript, sign);
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean verifyCmd(String signature, String ss58check, String base64) {
        try {
            byte[] sign = HexUtils.hexToBytes(signature);
            byte[] msg = Base64.getDecoder().decode(base64);
            byte[] ss58 = Base58.decode(ss58check);
            byte[] keybytes = new byte[ss58.length - 3];
            System.arraycopy(ss58, 1, keybytes, 0, ss58.length - 3);
            var pub = KeyPair.fromPublicKey(keybytes);
            var ctx = SigningContext.createSigningContext("substrate".getBytes());
            var transcript = ctx.bytes(msg);
            return pub.verify(transcript, sign);
        } catch (Exception ignore) {
            return false;
        }
    }
}
