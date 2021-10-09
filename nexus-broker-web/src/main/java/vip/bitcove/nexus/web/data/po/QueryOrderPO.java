package vip.bitcove.nexus.web.data.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@ApiModel("订单条件查询参数")
public class QueryOrderPO extends PagePO {


    @ApiModelProperty("计价币编号")
    int quote;

    @ApiModelProperty("基础币编号")
    int base;

    @ApiModelProperty("方向：0：all ，1:卖出， 2买入")
    int direction;

    @ApiModelProperty("状态：0, 全部 1， 已完成，2，已撤销")
    int status;

    public static class ParameterEnum {

        public final static Integer DIRECTION_ALL = 0;
        public final static Integer DIRECTION_ASK = 1;
        public final static Integer DIRECTION_BID = 2;

        public final static Integer STATUS_ALL = 0;
        public final static Integer STATUS_FINISHED = 1;
        public final static Integer STATUS_CANCELED = 2;


    }
}
