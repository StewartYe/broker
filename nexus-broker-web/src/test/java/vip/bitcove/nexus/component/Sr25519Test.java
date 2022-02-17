package vip.bitcove.nexus.component;

import com.google.common.primitives.Bytes;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import vip.bitcove.nexus.component.crypto.schnorrkel.debuggor.sign.ExpansionMode;
import vip.bitcove.nexus.component.crypto.schnorrkel.debuggor.sign.KeyPair;
import vip.bitcove.nexus.component.crypto.schnorrkel.debuggor.sign.SigningContext;
import vip.bitcove.nexus.component.crypto.schnorrkel.debuggor.utils.HexUtils;
import vip.bitcove.nexus.core.utils.Base58;
import vip.bitcove.nexus.web.component.Sr25519;

public class Sr25519Test {

    @Test
    public void testVerifyingIdentity() throws Exception {
       // var key = KeyPair.generateKeyPair();
/*        var key = KeyPair.fromSecretSeed("hint toe senior invite lawn medal enrich other tiny pass reopen top".getBytes(), ExpansionMode.Ed25519);
        System.out.println(new String(key.getPrivateKey().getSeed()));
        var ctx = SigningContext.createSigningContext("substrate".getBytes());
        String nonce = "AdY4podd";
        var transcript = ctx.bytes(nonce.getBytes());
        var signature = HexUtils.bytesToHex(key.sign(transcript).to_bytes());
        signature = "0x90762781147dc942872413ec2a8fa5bd82a5b723e1d8fde883f54404ff430c2d2c57db8c116757dac3743a533d4a5b21a47f416cc14680821b80c11af0032988";
        var pub = key.getPublicKey().toPublicKey();
        var ss58check = new byte[pub.length + 3];
        ss58check[0] = 42;
        System.arraycopy(pub, 0, ss58check, 1, pub.length);*/
        String pubkey = "5HmEPTkbaFU7vSLgCj8dpqbrjRqd88HB3a1UFBx4vxHbaz2F";

        String nonce = "VKNBHXMo";
        nonce = String.format("<Bytes>%s</Bytes>", nonce);
        System.out.println(nonce);

        String ss[] = new String[]{
                "0xfc70df5479034e1ac3c4d910bafa64b1044659be224e2466f61967112b6ad16ebbcd7719f84ccdb494a2f724b5d7a8286dbcd52be6e853baf1480ad93d00628e",
                "0x5e763d1ae182309d8b18a2abc9608a88426b0b527e2c843ea878934c699166041abf799202fcc8f4e70394635d9e720612dbdefd05d107f21b208340ffabca81",
                "0xd61dee256f91731347757875406360503a454e735de25e7c4dad53e33074d6641baa81dd54d41392a63a7228527d32fd8d562455f9f9c53d5e987d1079ce8c8e",
                "0x56780b557aba5f5674155bf43765efdf70b9465f04de1d52ad63798ee6f90c0f98c158ee0b076778acc55d5c95d5605b00c978c73e861cdf9b4959532e6a9281",
                "0x78c87c71fb577313a6631db331d91871173563cf2ad8433b21bd43eaf594ee178ef1ef16c1063a443bddb26d4e50fa8059ef2543144dcb6eae283d4a814a5c8d",
                "0x0e7fbba14e3f2a9ce2ddc406f4a4e8dc006cb9a68e4f47d638d21b5fe582f229e25f05cba255e056f97165947192b51e7946c65039545f1a6dd7c0af6d989e88"};
        for(String s: ss) {
            System.out.println(Sr25519.verifyIdentity(s, pubkey, nonce));
        }
    }


}
