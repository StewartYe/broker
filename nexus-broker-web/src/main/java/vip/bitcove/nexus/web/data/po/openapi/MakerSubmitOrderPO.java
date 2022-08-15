package vip.bitcove.nexus.web.data.po.openapi;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import vip.bitcove.nexus.web.data.po.SubmitOrderPO;

import java.math.BigDecimal;

@Data
@Accessors(chain = true)
@ApiModel("挂单参数")
public class MakerSubmitOrderPO {

    @ApiModelProperty(value = "订单类型:ASK_LIMIT(0),BID_LIMIT(1)", example = "1")
    Integer type;

    @ApiModelProperty(value = "交易对符号", example = "btcusdt")
    String symbol;

    @ApiModelProperty(value = "价格", example = "100.11")
    BigDecimal price;

    @ApiModelProperty(value = "基础币数量", example = "122.2")
    BigDecimal amount;

    public SubmitOrderPO toSubmitOrderPO() {
        return new SubmitOrderPO()
                .setAmount(amount)
                .setNonce(40020)
                .setPrice(price)
                .setSymbol(symbol)
                .setSignature("169d796416023558ef5c2580ef38c1c4f43f3c06f76ceab2412e6fc5d486a36eb0a9cb808dd4eb72f6264b4113c1a722479be205edc84d6ac5403d33d09b0087")
                .setType(type);
    }

    @Override
    public String toString() {
        return this.amount.stripTrailingZeros().toPlainString() + "," +
                this.price.stripTrailingZeros().toPlainString() + "," +
                this.symbol + "," +
                this.type.toString();
    }
}
