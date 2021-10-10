package vip.bitcove.nexus.web.component;

import net.bytebuddy.utility.RandomString;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.time.Duration;
import java.util.Optional;
import java.util.Random;

@Component
public class RedisCredentials implements Credentials {

    @Autowired
    private RedisTemplate<String, String> redis;

    @PostConstruct
    public void init() {
        redis.opsForValue().set(KeyFormatter.nonceKey(), String.valueOf(new Random().nextInt(987654321)));
    }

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
    public int nonce() {
        Long n = redis.opsForValue().increment(KeyFormatter.nonceKey());
        int i = (int) (n % Integer.MAX_VALUE);
        redis.opsForValue().set(KeyFormatter.nonceKey(i), String.valueOf(i), Duration.ofSeconds(180));
        return i;
    }

    @Override
    public Optional<Integer> consume(int i) {
        if (redis.delete(KeyFormatter.nonceKey(i))) {
            return Optional.of(i);
        }
        return Optional.empty();
    }
}
