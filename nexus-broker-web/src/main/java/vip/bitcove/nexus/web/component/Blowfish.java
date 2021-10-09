package vip.bitcove.nexus.web.component;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import vip.bitcove.nexus.core.exception.CodeFormattedException;
import vip.bitcove.nexus.core.exception.ErrorMsg;
import vip.bitcove.nexus.core.utils.Base58;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

@Slf4j
@Component
public class Blowfish {

    // 8 bytes at least
    @Value("${order.decorate.key}")
    private String key;

    // must be 8 bytes
    @Value("${order.decorate.iv}")
    private String ivPlain;

    public String encryptLong(Long id) {
        try {
            var secretKey = new SecretKeySpec(key.getBytes(), "Blowfish");
            var cipher = Cipher.getInstance("Blowfish/CFB/NoPadding");
            var iv = new IvParameterSpec(ivPlain.getBytes());
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, iv);
            var encrypted = cipher.doFinal(String.valueOf(id).getBytes());
            return Base58.encode(encrypted);
        } catch (Exception e) {
            log.error("", e);
            throw new CodeFormattedException(ErrorMsg.SYSTEM_ERROR);
        }
    }

    public Long decryptToLong(String base64) {
        try {
            var secretKey = new SecretKeySpec(key.getBytes(), "Blowfish");
            var cipher = Cipher.getInstance("Blowfish/CFB/NoPadding");
            var iv = new IvParameterSpec(ivPlain.getBytes());
            cipher.init(Cipher.DECRYPT_MODE, secretKey, iv);
            var data = cipher.doFinal(Base58.decode(base64));
            return Long.valueOf(new String(data));
        } catch (Exception e) {
            log.error("", e);
            throw new CodeFormattedException(ErrorMsg.PARAMETER_ERROR);
        }
    }
}
