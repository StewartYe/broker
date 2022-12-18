package vip.bitcove.nexus.core.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.persistence.*;
import java.math.BigDecimal;

@Data
@Accessors(chain = true)
@Entity
@Table(name = "t_symbol")
public class Symbol {

    @Id
    @Column(name = "f_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "f_base")
    Integer base;

    @Column(name = "f_quote")
    Integer quote;

    @Column(name = "f_base_name")
    String baseName;

    @Column(name = "f_quote_name")
    String quoteName;

    @Column(name = "f_base_display_name")
    String baseDisplayName;

    @Column(name = "f_quote_display_name")
    String quoteDisplayName;

    @Column(name = "f_base_scale")
    int baseScale;

    @Column(name = "f_quote_scale")
    int quoteScale;

    @Column(name = "f_maker_fee")
    BigDecimal makerFee;

    @Column(name = "f_taker_fee")
    BigDecimal takerFee;

    @Column(name = "f_min_amount")
    BigDecimal minAmount;

    @Column(name = "f_min_vol")
    BigDecimal minVol;

    @Column(name = "f_openning")
    Boolean openning;

    @Column(name = "f_enable_market_order")
    boolean enableMarketOrder;

    public String key() {
        return String.format("%d_%d", base, quote);
    }

    public String name() {
        return String.format("%s%s", baseName, quoteName).toLowerCase();
    }
}
