package vip.bitcove.nexus.core.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.persistence.Column;
import java.math.BigDecimal;
import java.math.RoundingMode;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
@Accessors(chain = true)
public class Market {

    // @ApiModelProperty(value = "当前价格", name = "current_price")
    @JsonProperty("current_price")
    private String currentPrice = "0.0";

    //@ApiModelProperty("交易对")
    private String symbol;

    // @ApiModelProperty(value = "涨跌幅", name = "rate")
    private String rate = "0.0";

    //  @ApiModelProperty("24h成交量")
    private String amount = "0.0";

    @Column(name = "24h成交额")
    private String vol = "0.0";

    @Column(name = "24小时开盘价")
    private String open = "0.0";

    @Column(name = "24小时最低价")
    private String low = "0.0";

    @Column(name = "24h最高价")
    private String high = "0.0";


    public static Market defaultObj(Symbol symbol) {
        return new Market().setSymbol(symbol.name());
    }


    public static Market valueOf(Stick stick, Symbol symbol) {
        Market vo = new Market();
        vo.setHigh(stick.getHigh().setScale(symbol.getQuoteScale()).toPlainString())
                .setCurrentPrice(stick.getClose().setScale(symbol.getQuoteScale()).toPlainString())
                .setAmount(stick.getAmount().setScale(symbol.getBaseScale()).toPlainString())
                .setLow(stick.getLow().setScale(symbol.getQuoteScale()).toPlainString())
                .setOpen(stick.getOpen().setScale(symbol.getQuoteScale()).toPlainString())
                .setVol(stick.getVol().setScale(symbol.getQuoteScale(), RoundingMode.HALF_UP).toPlainString()).setRate(getRate(stick));

        return vo;
    }

    private static String getRate(Stick stick) {
        if (BigDecimal.ZERO.compareTo(stick.getOpen()) == 0) {
            return BigDecimal.ZERO.setScale(2).toPlainString();
        }
        return stick.getClose().divide(stick.getOpen(), 4, RoundingMode.CEILING).subtract(BigDecimal.ONE).multiply(BigDecimal.valueOf(100L)).setScale(2).toPlainString();
    }
}
