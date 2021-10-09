package vip.bitcove.nexus.web.data.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

@ApiModel("从交易核心查单接口参数")
@Data
@Accessors(chain = true)
public class QueryOrderFromExPO {

    @ApiModelProperty("计价币编号")
    private Long quoteCode;

    @ApiModelProperty("基础币编号")
    private Long baseCode;

    @ApiModelProperty("订单编号")
    private String orderId;

}
