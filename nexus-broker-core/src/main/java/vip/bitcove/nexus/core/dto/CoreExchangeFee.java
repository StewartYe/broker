package vip.bitcove.nexus.core.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Accessors(chain = true)
public class CoreExchangeFee {

    BigDecimal maker_fee = BigDecimal.ZERO;

    BigDecimal taker_fee = BigDecimal.ZERO;
}