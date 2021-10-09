package vip.bitcove.nexus.web.data.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * @author mac
 */
@ApiModel("用户总资产")
@Data
@Accessors(chain = true)
public class TotalAssetVO {

    @ApiModelProperty("用户总资产(折合美元)")
    private BigDecimal totalAssetUsdt;
}
