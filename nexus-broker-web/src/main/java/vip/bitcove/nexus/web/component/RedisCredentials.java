package vip.bitcove.nexus.web.component;

import net.bytebuddy.utility.RandomString;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import vip.bitcove.nexus.core.exception.CodeFormattedException;
import vip.bitcove.nexus.core.exception.ErrorMsg;

import javax.annotation.PostConstruct;
import java.time.Duration;
import java.util.Optional;
import java.util.Random;

@Component
public class RedisCredentials implements Credentials {

    @Autowired
    private RedisTemplate<String, String> redis;

    @Override
    public String initToken(String pubkey) {
        String token = RandomString.make(16);
        redis.opsForValue().set(KeyFormatter.userAccessKey(token), pubkey, Duration.ofMinutes(60));
        redis.opsForValue().set(KeyFormatter.userAccessKey(pubkey), token, Duration.ofMinutes(60));
        return token;
    }


    @Override
    public Optional<String> verify(String token) {
        return Optional.ofNullable(redis.opsForValue().get(KeyFormatter.userAccessKey(token)));
    }


    @Override
    public void remove(String token) {
        var pubkey = verify(token);
        redis.delete(KeyFormatter.userAccessKey(token));
        pubkey.ifPresent(t -> redis.delete(KeyFormatter.userAccessKey(t)));
    }

    @Override
    public String nonce() {
        for (int i = 0; i < 3; i++) {
            String n = RandomString.make(8);
            if(redis.opsForValue().setIfAbsent(KeyFormatter.nonceKey(n), n, Duration.ofSeconds(60))) {
                return n;
            }
        }
        throw new CodeFormattedException(ErrorMsg.NETWORK_ERROR);
    }

    @Override
    public Optional<String> consume(String i) {
        if (redis.delete(KeyFormatter.nonceKey(i))) {
            return Optional.of(i);
        }
        return Optional.empty();
    }
}
