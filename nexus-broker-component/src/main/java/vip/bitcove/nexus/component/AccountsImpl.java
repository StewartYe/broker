package vip.bitcove.nexus.component;

import com.fasterxml.jackson.core.type.TypeReference;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import vip.bitcove.nexus.component.channel.ExChannel;
import vip.bitcove.nexus.core.dto.Command;
import vip.bitcove.nexus.core.dto.CoreBalance;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Component
@Slf4j
public class AccountsImpl implements Accounts {

    @Autowired(required = false)
    private ExChannel channel;

    @SneakyThrows
    @Override
    public CompletableFuture<CoreBalance> retrieve(String userId, Integer currency) {
        return channel.request(Command.buildQueryBalance(userId, currency))
                .thenApply(e -> e.decode(CoreBalance.class));
    }

    @SneakyThrows
    @Override
    public Map<Integer, CoreBalance> retrieveAll(String userId) {
        return channel.request(Command.buildQueryAccounts(userId))
                .thenApply(e -> e.decode(new TypeReference<HashMap<Integer, CoreBalance>>() {
                }))
                .get();
    }
}
