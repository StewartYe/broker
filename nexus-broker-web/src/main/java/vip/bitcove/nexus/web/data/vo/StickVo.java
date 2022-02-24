package vip.bitcove.nexus.web.data.vo;

import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.beans.BeanUtils;
import vip.bitcove.nexus.core.dto.Stick;

import java.math.BigDecimal;

@Data
@Accessors(chain = true)
public class StickVo {

    private Long id;

    private BigDecimal open;

    private BigDecimal close;

    private BigDecimal high;

    private BigDecimal low;

    private BigDecimal amount;

    private BigDecimal vol;

    public static StickVo from(Stick s) {
        StickVo vo = new StickVo();
        BeanUtils.copyProperties(s, vo);
        return vo;
    }

}
