package vip.bitcove.nexus.web.data;

public enum PredefineHeaders {

    Token("X-Access-Token"),
    Locale("X-Locale"),
    ;

    private final String header;

    PredefineHeaders(String s) {
        header = s;
    }

    public String getHeader() {
        return header;
    }
}
