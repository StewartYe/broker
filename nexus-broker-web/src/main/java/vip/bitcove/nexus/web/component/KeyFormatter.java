package vip.bitcove.nexus.web.component;

public class KeyFormatter {

    public static String userAccessKey(String pubkey) {
        return String.format("user_access_key_v1:%s", pubkey);
    }

    public static String userContextKey() {
        return "user_context";
    }

    public static String nonceKey(String nonce) {
        return String.format("nonce:%s", nonce);
    }
}
