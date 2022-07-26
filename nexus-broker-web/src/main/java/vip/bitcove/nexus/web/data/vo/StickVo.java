package vip.bitcove.nexus.web.data.vo;

import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.beans.BeanUtils;
import vip.bitcove.nexus.component.MetaWatchdog;
import vip.bitcove.nexus.core.dto.Scale;
import vip.bitcove.nexus.core.dto.Stick;
import vip.bitcove.nexus.core.dto.Symbol;
import vip.bitcove.nexus.dao.repository.SymbolRepository;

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

    private String scale;

    private String symbol;

    public static StickVo from(Stick s, MetaWatchdog watchdog) {
        StickVo vo = new StickVo();
        BeanUtils.copyProperties(s, vo);
        var symbol = watchdog.symbol(s.getBase(), s.getQuote());
        if (symbol.isPresent()) {
            vo.symbol = symbol.get().name();
        }
        vo.scale = Scale.findByMillis(s.getScale());
        return vo;
    }

}
