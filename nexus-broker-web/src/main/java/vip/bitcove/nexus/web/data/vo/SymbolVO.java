package vip.bitcove.nexus.web.data.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.beans.BeanUtils;
import vip.bitcove.nexus.core.dto.Symbol;

import java.math.BigDecimal;

@Data
@Accessors(chain = true)
@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.SnakeCaseStrategy.class)
@ApiModel("交易币对数据")
public class SymbolVO {

    @ApiModelProperty("基础币编码")
    Integer base;

    @ApiModelProperty("计价币编码")
    Integer quote;

    @ApiModelProperty(value = "基础币名称", name = "base_name")
    @JsonProperty("base_name")
    String baseName;

    @ApiModelProperty(value = "计价币名称", name = "quote_name")
    @JsonProperty("quote_name")
    String quoteName;

    @ApiModelProperty(value = "基础币显示名称", name = "base_display_name")
    @JsonProperty("base_display_name")
    String baseDisplayName;

    @ApiModelProperty(value = "计价币显示名称", name = "quote_display_name")
    @JsonProperty("quote_display_name")
    String quoteDisplayName;

    @ApiModelProperty(value = "基础币精度", name = "quote_scale")
    @JsonProperty("base_scale")
    Integer baseScale;

    @ApiModelProperty(value = "计价币精度", name = "quote_scale")
    @JsonProperty("quote_scale")
    Integer quoteScale;

    @ApiModelProperty(value = "maker交易费率", name = "maker_fee")
    @JsonProperty("maker_fee")
    BigDecimal makerFee;

    @ApiModelProperty(value = "taker交易费率", name = "taker_fee")
    @JsonProperty("taker_fee")
    BigDecimal takerFee;

    @ApiModelProperty(value = "最小挂单量", name = "min_amount")
    @JsonProperty("min_amount")
    BigDecimal minAmount;

    @ApiModelProperty(value = "最小价值[市价单使用]", name = "min_vol")
    @JsonProperty("min_vol")
    BigDecimal minVol;

    @ApiModelProperty(value = "是否支持市价单", name = "enable_market_order")
    @JsonProperty("enable_market_order")
    boolean enableMarketOrder;

    public static SymbolVO from(Symbol symbol) {
        SymbolVO vo = new SymbolVO();
        BeanUtils.copyProperties(symbol, vo);
        return vo;
    }
}
