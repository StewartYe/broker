package vip.bitcove.nexus.web.data.vo;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import vip.bitcove.nexus.core.dto.OrderType;
import vip.bitcove.nexus.core.dto.PersistentOrder;
import vip.bitcove.nexus.core.dto.Symbol;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@ApiModel("订单返回对象")
@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
@Accessors(chain = true)
@Slf4j
public class OrderVO {

    @ApiModelProperty(value = "订单编号", name = "order_id")
    @JsonProperty("order_id")
    private String orderId;

    @ApiModelProperty("交易对")
    private String symbol;

    @ApiModelProperty(value = "订单类型：0：限价单，1:市价单", name = "order_type")
    @JsonProperty("order_type")
    private Integer orderType;

    @ApiModelProperty("方向：0:卖出(ask),1:买入(bid)")
    private Integer direction;

    @ApiModelProperty(value = "订单创建时间", name = "create_timestamp")
    @JsonProperty("create_timestamp")
    private Long createTimestamp;

    @ApiModelProperty("挂单数量")
    private String amount;

    @ApiModelProperty("价格")
    private String price;

    @ApiModelProperty("订单状态:未成交(0), 已取消(1), 已成交完(2), 部分成交(3)")
    private Integer status;

    @ApiModelProperty(value = "已成交计价币数量", name = "filled_quote")
    @JsonProperty("filled_quote")
    private String matchedQuoteAmount;

    @ApiModelProperty(value = "已成交基本币数量", name = "filled_base")
    @JsonProperty("filled_base")
    private String matchedBaseAmount;

    @ApiModelProperty(value = "成交均价", name = "avg_price")
    @JsonProperty("avg_price")
    private String avgPrice;

    @ApiModelProperty("成交详情")
    private List<TradeVO> trades = new ArrayList<>();

    @ApiModelProperty("手续费")
    private String fee;

    @ApiModelProperty("手续费单位")
    private String feeUnit;


    public static OrderVO valueOf(PersistentOrder order, Symbol symbol) {


        OrderVO vo = new OrderVO();

        try {
            vo.setOrderType(order.getOrderType())
                    .setAmount(order.getAmount().setScale(symbol.getBaseScale()).toPlainString())
                    .setMatchedBaseAmount(order.getMatchedBaseAmount().setScale(symbol.getBaseScale()).toPlainString())
                    .setMatchedQuoteAmount(order.getMatchedQuoteAmount().setScale(symbol.getQuoteScale() + symbol.getQuoteScale()).toPlainString())
                    .setPrice(order.getPrice().setScale(symbol.getQuoteScale()).toPlainString())
                    .setStatus(order.getStatus())
                    .setCreateTimestamp(order.getTimestamp().getTime() / 1000)
                    .setSymbol(order.getSymbol());
        } catch (Exception e) {
            log.error("create OrderVO error: order = {}, symbol = {}", JSONObject.toJSONString(order), JSONObject.toJSONString(symbol));
        }

        if (order.getOrderType() == OrderType.ASK_LIMIT.askOrBid()) {
            vo.setFee(order.getQuoteFee().stripTrailingZeros().toPlainString());
            vo.setFeeUnit(symbol.getQuoteName());
        } else {
            vo.setFee(order.getBaseFee().stripTrailingZeros().toPlainString());
            vo.setFeeUnit(symbol.getBaseName());
        }

        if (order.getMatchedBaseAmount().compareTo(BigDecimal.ZERO) != 0) {
            vo.setAvgPrice(order.getMatchedQuoteAmount().divide(order.getMatchedBaseAmount(), symbol.getBaseScale(), RoundingMode.HALF_DOWN).abs().toPlainString());
        } else {
            vo.setAvgPrice(BigDecimal.ONE.setScale(symbol.getQuoteScale()).toPlainString());
        }
        return vo;
    }


}
