package vip.bitcove.nexus.component;

import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import vip.bitcove.nexus.component.channel.ExChannel;
import vip.bitcove.nexus.core.dto.*;

import java.util.Optional;

@Component
@Slf4j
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

    @SneakyThrows
    public Optional<CoreOrder> getOrder(long orderId, Symbol s) {
        try {
            var coreOrder = channel.request(Command.buildQueryOrder(orderId,s)).thenApply(e ->e.decode(CoreOrder.class)).get();
            return Optional.ofNullable(coreOrder);
        }catch (Exception e) {
            log.error("查询订单状态错误",e);
            return Optional.empty();
        }
    }

    @SneakyThrows
    public CoreScanedInfo getScanedInfo() {
        return channel.request(Command.buildQueryScanedHeight())
                .thenApply(e ->{
                    System.out.println("------"+JSONObject.toJSONString(e));
                    return e.decode(CoreScanedInfo.class);
                } ).get();
    }
}

