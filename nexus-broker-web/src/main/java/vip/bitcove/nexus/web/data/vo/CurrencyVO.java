package vip.bitcove.nexus.web.data.vo;

import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.beans.BeanUtils;
import vip.bitcove.nexus.core.dto.Currency;

@ApiModel("币种响应参数")
@Data
@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
@Accessors(chain = true)
public class CurrencyVO {

    @ApiModelProperty("币种编码")
    private Integer code;

    @ApiModelProperty("币种名称")
    private String name;

    @ApiModelProperty("logo 图片地址")
    private String logo;

    public static CurrencyVO from(Currency currency) {
        var vo = new CurrencyVO();
        BeanUtils.copyProperties(currency, vo);
        vo.setCode(currency.getId());
        return vo;
    }
}
