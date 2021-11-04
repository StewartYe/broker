package vip.bitcove.nexus.web.data.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import vip.bitcove.nexus.core.dto.Stick;
import vip.bitcove.nexus.core.dto.Symbol;

import javax.persistence.Column;
import javax.persistence.Id;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@ApiModel("市场信息返回对象")
@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
@Accessors(chain = true)
public class MarketVO {

    @ApiModelProperty(value = "当前价格", name = "current_price")
    @JsonProperty("currency_price")
    private String currentPrice;

    @ApiModelProperty("交易对")
    private String symbol;

    @ApiModelProperty(value = "涨跌幅", name = "rate")
    private String rate;

    @ApiModelProperty("24h成交量")
    private String amount;

    @Column(name = "24h成交额")
    private String vol;

    @Column(name = "24小时开盘价")
    private String open;

    @Column(name = "24小时最低价")
    private String low;

    @Column(name = "24h最高价")
    private String high;


    public static MarketVO valueOf(Stick stick, Symbol symbol) {
        MarketVO vo = new MarketVO();
        vo.setHigh(stick.getHigh().setScale(symbol.getQuoteScale()).toPlainString())
                .setCurrentPrice(stick.getClose().setScale(symbol.getQuoteScale()).toPlainString())
                .setAmount(stick.getAmount().setScale(symbol.getBaseScale()).toPlainString())
                .setLow(stick.getLow().setScale(symbol.getQuoteScale()).toPlainString())
                .setOpen(stick.getOpen().setScale(symbol.getQuoteScale()).toPlainString())
                .setVol(stick.getVol().setScale(symbol.getQuoteScale(), RoundingMode.HALF_UP).toPlainString()).setRate(getRate(stick));

        return vo;
    }

    private static String getRate(Stick stick) {
        if(BigDecimal.ZERO.compareTo(stick.getOpen()) == 0 ){
            return BigDecimal.ZERO.setScale(2).toPlainString();
        }

        return stick.getClose().divide(stick.getOpen(),4,RoundingMode.CEILING).subtract(BigDecimal.ONE).multiply(BigDecimal.valueOf(100L)).setScale(2).toPlainString();

    }
}
