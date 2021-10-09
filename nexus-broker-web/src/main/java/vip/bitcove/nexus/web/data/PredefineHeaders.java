package vip.bitcove.nexus.web.data;

/**
 * @author yehuan
 */
public enum PredefineHeaders {

    Token("X-Access-Token"),
    Signature("X-Sr25519-Signature"),
    Locale("X-Locale"),
    Nonce("X-Nonce"),
    ;

    private String header;

    PredefineHeaders(String s) {
        header = s;
    }

    public String getHeader() {
        return header;
    }
}
