package vip.bitcove.nexus.web.data;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.data.util.Pair;
import vip.bitcove.nexus.core.dto.Scale;
import vip.bitcove.nexus.web.component.WsMessageDeserializer;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Accessors(chain = true)
public class WsIncomingMessage {

    int cmd;

    String symbol;

    String scale;

    String credential;

    /**
     * 订阅行情，重复订阅会覆盖topic
     * {
     * "cmd": 1,
     * "data": {
     * "symbol": "btc_usdt",
     * "scale": 60000
     * }
     * }
     * 推送内容
     * 1. 初始化返回历史k线，根据scale；
     * 2. 最近成交
     * 3. stick close
     * 4. stick open
     * 5. 深度
     * <p>
     * 验证
     * {
     * "cmd": 2,
     * "data": {
     * "credential": "$token"
     * }
     * }
     * 推送内容
     * 1. 订单更新
     *
     * @throws IllegalArgumentException if payload invalid
     */
    public static Pair<Class<?>, Object> parse(String payload) {
        try {
            WsIncomingMessage msg = WsMessageDeserializer.deserialize(payload, WsIncomingMessage.class);

            if (msg.getCmd() == 0) {
                return Pair.of(Ping.class, new Ping());
            }
            if (msg.getCmd() == 1) {
                return Pair.of(Marketing.class, new Marketing(msg.symbol, Scale.valueOf(msg.scale.toUpperCase())));
            }
            if (msg.getCmd() == 2) {
                return Pair.of(Auth.class, new Auth(msg.credential));
            }
            if (msg.getCmd() == 3) {
                return Pair.of(Ping.class, new Ping());
            }

            throw new RuntimeException("Invalid websocket cmd");
        } catch (Exception e) {
            throw new IllegalArgumentException(e.getMessage());
        }
    }

    @Data
    @AllArgsConstructor
    public static class Marketing {
        String symbol;
        Scale scale;
    }


    @Data
    @AllArgsConstructor
    public static class Auth {
        String credential;
    }

    @Data
    @AllArgsConstructor
    public static class Ping {

    }
}
