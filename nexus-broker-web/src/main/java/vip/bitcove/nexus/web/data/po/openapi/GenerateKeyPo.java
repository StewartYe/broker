package vip.bitcove.nexus.web.data.po.openapi;

import io.swagger.annotations.ApiModelProperty;
import vip.bitcove.nexus.web.data.po.SignPO;

public class GenerateKeyPo  extends SignPO {
    @ApiModelProperty(value = "有效天数，默认30天,永久填-1", example = "90")
    public int effectiveDays = 30;
}
