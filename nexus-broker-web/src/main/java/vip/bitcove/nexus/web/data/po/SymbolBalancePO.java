package vip.bitcove.nexus.web.data.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

@ApiModel("币对查询参数")
@Data
@Accessors(chain = true)
public class SymbolBalancePO {

    @ApiModelProperty("基础币编号")
    Long base;

    @ApiModelProperty("计价币编号")
    Long quote;
}
