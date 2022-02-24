package vip.bitcove.nexus.core.dto;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;
import lombok.SneakyThrows;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Optional;

@Data
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
public class Command {
    public static final int ASK_LIMIT = 0;
    public static final int BID_LIMIT = 1;
    public static final int ASK_MARKET = 2;
    public static final int BID_MARKET = 3;
    public static final int CANCEL = 4;
    public static final int CANCEL_ALL = 5;
    public static final int OPEN = 6;
    public static final int CLOSE = 7;
    public static final int OPEN_ALL = 8;
    public static final int CLOSE_ALL = 9;
    public static final int TRANSFER_OUT = 10;
    public static final int TRANSFER_IN = 11;
    public static final int UPDATE_SYMBOL = 13;
    public static final int QUERY_ORDER = 14;
    public static final int QUERY_BALANCE = 15;
    public static final int QUERY_ACCOUNTS = 16;
    public static final int QUERY_EXCHANGE_FEE = 21;
    public static final int QUERY_PROVING_PERF_INDEX = 22;

    private static final ObjectMapper mapper = new ObjectMapper();

    private Command() {
    }

    int cmd;

    Long orderId;

    String userId;

    Integer base;

    Integer quote;

    Integer currency;

    String vol;

    String amount;

    String price;

    String signature;

    int nonce;

    public boolean validate() {

        return false;
    }

    public static Command buildQueryBalance(String userId, Integer currency) {
        return new Command().setCmd(QUERY_BALANCE)
                .setUserId(userId)
                .setCurrency(currency);
    }

    public static Command buildQueryExchangeFee(int base, int quote) {
        return new Command().setCmd(QUERY_EXCHANGE_FEE).setBase(base).setQuote(quote);
    }

    public static Command buildQuerySystemBusy() {
        return new Command().setCmd(QUERY_PROVING_PERF_INDEX);
    }

    public static Command buildQueryAccounts(String userId) {
        return new Command()
                .setCmd(QUERY_ACCOUNTS)
                .setUserId(userId);
    }

    public static Command buildQueryOrder(Long orderId, Symbol symbol) {
        return new Command()
                .setCmd(QUERY_ORDER)
                .setOrderId(orderId)
                .setBase(symbol.getBase())
                .setQuote(symbol.getQuote());
    }

    public static Optional<Command> buildOrder(OrderType cmd,
                                               String userId,
                                               Symbol symbol,
                                               BigDecimal price,
                                               BigDecimal amount,
                                               String signature,
                                               int nonce) {
        boolean validate = amount.scale() <= symbol.getBaseScale() &&
                amount.compareTo(symbol.getMinAmount()) >= 0 &&
                price.scale() <= symbol.getQuoteScale() &&
                amount.multiply(price).scale() <= (symbol.getQuoteScale() + symbol.getBaseScale());
        if (!validate) {
            return Optional.empty();
        }
        return Optional.of(new Command()
                .setCmd(cmd.getCode())
                .setSignature(signature)
                .setNonce(nonce)
                .setUserId(userId)
                .setBase(symbol.getBase())
                .setQuote(symbol.getQuote())
                .setAmount(amount.stripTrailingZeros().toPlainString())
                .setPrice(price.stripTrailingZeros().toPlainString()));
    }

    public static Command buildCancelOrder(Long orderId, String userId, Symbol symbol, String signature, int nonce) {
        return new Command()
                .setCmd(CANCEL)
                .setOrderId(orderId)
                .setUserId(userId)
                .setSignature(signature)
                .setNonce(nonce)
                .setBase(symbol.getBase())
                .setQuote(symbol.getQuote());
    }

    @SneakyThrows
    public String toJson() {
        return mapper.writeValueAsString(this);
    }

    @SneakyThrows
    public static Command fromJson(String commandStr) {
        return JSONObject.parseObject(commandStr, Command.class);
    }
}
