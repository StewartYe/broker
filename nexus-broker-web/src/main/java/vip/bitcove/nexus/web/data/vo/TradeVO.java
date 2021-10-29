package vip.bitcove.nexus.web.data.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;
import lombok.experimental.Accessors;
import vip.bitcove.nexus.core.dto.ClearingResult;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;

@Data
@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
@Accessors(chain = true)
public class TradeVO {

    @JsonIgnore
    private int base;

    @JsonIgnore
    private int quote;

    @JsonProperty("ask_or_bid")
    private Integer askOrBid;

    private BigDecimal price;

    private BigDecimal amount;

    @JsonProperty("quote_fee")
    private BigDecimal quoteFee;

    @JsonProperty("base_fee")
    private BigDecimal baseFee;

    private Long timestamp;

    public TradeVO(ClearingResult cr) {
        base = cr.getBase();
        quote = cr.getQuote();
        askOrBid = cr.getAskOrBid();
        price = cr.getPrice();
        amount = cr.getBaseDelta().abs();
        quoteFee = cr.getQuoteCharge();
        baseFee = cr.getBaseCharge();
        timestamp = cr.getTimestamp().getTime();
    }

    public String key() {
        return String.format("%d_%d", base, quote);
    }
}
