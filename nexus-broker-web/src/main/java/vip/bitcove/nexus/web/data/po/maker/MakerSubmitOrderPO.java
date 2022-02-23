package vip.bitcove.nexus.web.data.po.maker;

import com.google.common.base.Strings;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import vip.bitcove.nexus.core.exception.CodeFormattedException;
import vip.bitcove.nexus.core.exception.ErrorMsg;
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

    public SubmitOrderPO toSubmitOrderPO(){
        return new SubmitOrderPO()
                .setAmount(amount)
                .setNonce(0)
                .setPrice(price)
                .setSymbol(symbol)
                .setSignature("1")
                .setType(type);
    }
}
