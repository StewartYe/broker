package vip.bitcove.nexus.web.data.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

@ApiModel("分页查询参数")
@Data
@Accessors
public class PagePO {

    @ApiModelProperty("页数")
    private int pageNumber;

    @ApiModelProperty("每页条数")
    private int size;
}
