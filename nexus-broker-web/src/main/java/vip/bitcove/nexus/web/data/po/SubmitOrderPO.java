package vip.bitcove.nexus.web.data.po;

import com.google.common.base.Strings;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import vip.bitcove.nexus.core.dto.Symbol;
import vip.bitcove.nexus.core.exception.CodeFormattedException;
import vip.bitcove.nexus.core.exception.ErrorMsg;

import java.math.BigDecimal;
import java.util.Optional;

@Data
@Accessors(chain = true)
@ApiModel("挂单参数")
public class SubmitOrderPO {

    @ApiModelProperty(value = "订单类型:ASK_LIMIT(0),BID_LIMIT(1)", example = "1")
    Integer type;

    @ApiModelProperty(value = "交易对符号", example = "btcusdt")
    String symbol;

    @ApiModelProperty(value = "价格", example = "100.11")
    BigDecimal price;

    @ApiModelProperty(value = "基础币数量", example = "122.2")
    BigDecimal amount;

    @ApiModelProperty(value = "SR25519签名hex编码", example = "0x....")
    String signature;

    @ApiModelProperty(value = "nonce", example = "1234")
    int nonce;

    public void check(Symbol s) {

        if (Strings.isNullOrEmpty(symbol)) {
            throw new CodeFormattedException(ErrorMsg.DATA_IMPERFECT);
        }
        if (type == null || price == null || amount == null) {
            throw new CodeFormattedException(ErrorMsg.DATA_IMPERFECT);
        }
        if (price.compareTo(BigDecimal.ZERO) <= 0 || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CodeFormattedException(ErrorMsg.DATA_IMPERFECT);
        }

        if( amount.scale() > s.getBaseScale() || price.scale() > s.getQuoteScale() || amount.multiply(price).scale() > (s.getQuoteScale() + s.getBaseScale())) {
            throw new CodeFormattedException(ErrorMsg.SCALE_ERROR);
        }

        if( amount.compareTo(s.getMinAmount()) < 0 ) {
            throw  new CodeFormattedException(ErrorMsg.MIN_AMOUNT_ERROR);
        }

    }

    private void checkSignature() {
        String letter = type
                + symbol
                + price.stripTrailingZeros().toPlainString()
                + amount.stripTrailingZeros().toPlainString()
                + nonce;
        byte[] content = letter.getBytes();

    }
}
