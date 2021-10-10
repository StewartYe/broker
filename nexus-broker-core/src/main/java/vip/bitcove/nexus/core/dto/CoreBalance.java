package vip.bitcove.nexus.core.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @author yehuan
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Accessors(chain = true)
public class CoreBalance {

    BigDecimal available = BigDecimal.ZERO;

    BigDecimal frozen = BigDecimal.ZERO;
}
