package vip.bitcove.nexus.component;

import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import vip.bitcove.nexus.component.channel.ExChannel;
import vip.bitcove.nexus.core.dto.Command;
import vip.bitcove.nexus.core.dto.CoreExchangeFee;
import vip.bitcove.nexus.core.dto.CoreProvingPerfIndex;

@Component
public class GaloisSystem {

    @Autowired(required = false)
    ExChannel channel;

    @SneakyThrows
    public CoreExchangeFee getExchangeFee(int base, int quote) {
        return channel.request(Command.buildQueryExchangeFee(base, quote))
                .thenApply(e -> e.decode(CoreExchangeFee.class)).get();
    }

    @SneakyThrows
    public CoreProvingPerfIndex getPPI() {
        return channel.request(Command.buildQuerySystemBusy())
                .thenApply(e -> e.decode(CoreProvingPerfIndex.class)).get();
    }

}

