package vip.bitcove.nexus.web.data.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;
import lombok.experimental.Accessors;
import vip.bitcove.nexus.core.dto.ClearingResult;
import vip.bitcove.nexus.core.dto.Symbol;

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

    private String price;

    private String amount;

    @JsonProperty("quote_fee")
    private String quoteFee;

    @JsonProperty("base_fee")
    private String baseFee;

    @JsonProperty("quote_amount")
    private String quoteAmount;

    private Long timestamp;

    public TradeVO(ClearingResult cr, Symbol symbol) {
        base = cr.getBase();
        quote = cr.getQuote();
        askOrBid = cr.getAskOrBid();
        price = cr.getPrice().setScale(symbol.getQuoteScale()).toPlainString();
        amount = cr.getBaseDelta().abs().setScale(symbol.getBaseScale()).toPlainString();
        quoteAmount = cr.getPrice().multiply(cr.getBaseDelta()).setScale(symbol.getQuoteScale()).toPlainString();

        quoteFee = cr.getQuoteCharge().toPlainString();
        baseFee = cr.getBaseCharge().toPlainString();
        timestamp = cr.getTimestamp().getTime() / 1000;
    }

    public String key() {
        return String.format("%d_%d", base, quote);
    }
}
