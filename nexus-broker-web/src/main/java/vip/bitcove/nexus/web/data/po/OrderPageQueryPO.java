package vip.bitcove.nexus.web.data.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

@ApiModel("订单分页查询参数")
@Data
@Accessors(chain = true)
public class OrderPageQueryPO extends PagePO {

    @ApiModelProperty("基础币编号")
    private Long baseCode;

    @ApiModelProperty("计价币编号")
    private Long quoteCode;

}
