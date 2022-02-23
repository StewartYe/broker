package vip.bitcove.nexus.web.data;

public enum PredefineHeaders {

    Token("X-Access-Token"),
    Address("X-Address"),
    Locale("X-Locale"),
    Signature("X-SR25519-Signature"),
    Nonce("X-Nonce"),
    Sha1Signature("X-Signature"),
    Timestamp("X-Timestamp")
    ;

    private final String header;

    PredefineHeaders(String s) {
        header = s;
    }

    public String getHeader() {
        return header;
    }
}
