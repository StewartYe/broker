package vip.bitcove.nexus.web.component;

import org.web3j.crypto.ECDSASignature;
import org.web3j.crypto.Hash;
import org.web3j.crypto.Keys;
import org.web3j.crypto.Sign;
import org.web3j.utils.Numeric;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class ECDSA {

    public final static boolean verify(String signature, String address, String content) {
        final String personalMessagePrefix = "\u0019Ethereum Signed Message:\n";
        final String s = personalMessagePrefix + content.length() + content;
        final byte[] msgHash = Hash.sha3(s.getBytes(StandardCharsets.UTF_8));
        byte[] signatureBytes = Numeric.hexStringToByteArray(signature);
        byte v = signatureBytes[64];
        v = v < 27 ? (byte) (v + 27) : v;
        Sign.SignatureData sd =
                new Sign.SignatureData(
                        v,
                        Arrays.copyOfRange(signatureBytes, 0, 32),
                        Arrays.copyOfRange(signatureBytes, 32, 64));
        for (int i = 0; i < 4; i++) {
            BigInteger publicKey =
                    Sign.recoverFromSignature(
                            (byte) i,
                            new ECDSASignature(
                                    new BigInteger(1, sd.getR()), new BigInteger(1, sd.getS())),
                            msgHash);
            if (publicKey != null) {
                String addressRecovered = Keys.getAddress(publicKey);
                if (addressRecovered.equalsIgnoreCase(cleanAddressPrefix(address))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static String cleanAddressPrefix(String address) {
        String addr = address == null ? "" : address;
        return addr.startsWith("0x") ? addr.substring(2) : addr;
    }
}
