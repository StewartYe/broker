package vip.bitcove.nexus.web.data;

import com.google.common.base.Strings;
import lombok.Getter;

import java.io.Serializable;
import java.util.Locale;

@Getter
public class UserContext implements Serializable {

    private static final long serialVersionUID = 172195079927220467L;

    private Locale locale;

    private String pubkey;

    private UserContext() {
    }

    public static UserContext of(Locale locale) {
        UserContext uc = new UserContext();
        uc.locale = locale;
        return uc;
    }

    public void auth(String pubkey) {
        this.pubkey = pubkey;
    }

    public boolean isAuthenticated() {
        return !Strings.isNullOrEmpty(pubkey);
    }
}
