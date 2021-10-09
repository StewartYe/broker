package vip.bitcove.nexus.web.data;

import com.google.common.base.Strings;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Locale;

@Data
@AllArgsConstructor
@Accessors(chain = true)
public class UserContext implements Serializable {

    private static final long serialVersionUID = 172195079927220467L;

    private Locale locale;

    private String pubkey;

    public static UserContext of(String pubkey) {
        if (Strings.isNullOrEmpty(pubkey)) {
            return null;
        }
        return new UserContext(Locale.ENGLISH, pubkey);
    }
}
