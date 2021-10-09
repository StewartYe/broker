package vip.bitcove.nexus.web.component;

import net.bytebuddy.utility.RandomString;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import vip.bitcove.nexus.web.data.UserContext;

import java.time.Duration;
import java.util.Optional;

@Component
public class RedisCredentials implements Credentials {

    @Autowired
    private RedisTemplate<String, String> redis;

    @Override
    public String gen(UserContext up) {
        String token = RandomString.make(16);
        redis.opsForValue().set(KeyFormatter.userAccessKey(token), up.getPubkey(), Duration.ofMinutes(60));
        redis.opsForValue().set(KeyFormatter.userAccessKey(up.getPubkey()), token, Duration.ofMinutes(60));
        return token;
    }

    @Override
    public Optional<UserContext> verify(String token) {
        return Optional.ofNullable(redis.opsForValue().get(KeyFormatter.userAccessKey(token))).map(k -> UserContext.of(k));
    }

    @Override
    public Optional<String> verify(UserContext up) {
        return Optional.ofNullable(redis.opsForValue().get(KeyFormatter.userAccessKey(up.getPubkey())));
    }

    @Override
    public void remove(String token) {
        var up = verify(token);
        redis.delete(KeyFormatter.userAccessKey(token));
        up.ifPresent(t -> redis.delete(KeyFormatter.userAccessKey(t.getPubkey())));
    }
}
