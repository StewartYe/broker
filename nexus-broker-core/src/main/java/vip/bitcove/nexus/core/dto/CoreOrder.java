package vip.bitcove.nexus.core.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * @author yehuan
 */
@Data
@Accessors(chain = true)
public class CoreOrder {

    private Long id;
    private byte[] user;
    private BigDecimal price;
    private BigDecimal unfilled;
}
