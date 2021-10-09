package vip.bitcove.nexus.web.data.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.beans.BeanUtils;
import vip.bitcove.nexus.core.dto.Symbol;

import java.math.BigDecimal;

@Data
@Accessors(chain = true)
@ApiModel("交易币对数据")
public class SymbolVO {

    @ApiModelProperty("基础币编码")
    Integer base;

    @ApiModelProperty("计价币编码")
    Integer quote;

    @ApiModelProperty("基础币名称")
    String baseName;

    @ApiModelProperty("计价币名称")
    String quoteName;

    @ApiModelProperty("基础币精度")
    Integer basePrecision;

    @ApiModelProperty("计价币精度")
    Integer quotePrecision;

    @ApiModelProperty("maker交易费率")
    BigDecimal makerFee;

    @ApiModelProperty("taker交易费率")
    BigDecimal takerFee;

    @ApiModelProperty("最小挂单量")
    BigDecimal minAmount;

    @ApiModelProperty("最小价值[市价单使用]")
    BigDecimal minVol;

    @ApiModelProperty("是否支持市价单")
    boolean enableMarketOrder;

    @ApiModelProperty("风险等级")
    Integer riskLevel;

    public static SymbolVO from(Symbol symbol) {
        SymbolVO vo = new SymbolVO();
        BeanUtils.copyProperties(symbol, vo);
        return vo;
    }
}
