package vip.bitcove.nexus.web.component;

public class KeyFormatter {

    public static String userAccessKey(String pubkey) {
        return String.format("user_access_key_v1:%s", pubkey);
    }

    public static String userCredential() {
        return "user_credential";
    }
}
