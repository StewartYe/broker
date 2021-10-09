package vip.bitcove.nexus.web.data.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.beans.BeanUtils;
import vip.bitcove.nexus.core.dto.CoreBalance;
import vip.bitcove.nexus.core.dto.Currency;

import java.math.BigDecimal;

@Data
@Accessors(chain = true)
@ApiModel("账户模型")
public class AccountVO {

    @ApiModelProperty("币种编号")
    private Integer currencyCode;

    @ApiModelProperty("币符号")
    private String currencySymbol;

    @ApiModelProperty("账户余额")
    private BigDecimal available;

    @ApiModelProperty("冻结金额")
    private BigDecimal frozen;

    public static AccountVO from(CoreBalance balance, Currency currency) {
        AccountVO vo = new AccountVO();
        BeanUtils.copyProperties(balance, vo);
        vo.setCurrencyCode(currency.getId());
        vo.setCurrencySymbol(currency.getName());
        return vo;
    }
}
