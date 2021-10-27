package vip.bitcove.nexus.core.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

@Data
@Accessors(chain = true)
@Entity
@Table(name = "t_order")
public class PersistentOrder implements PartitionedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "f_id")
    private Long id;

    @Version
    @Column(name = "f_version")
    private Long version = 0L;

    @Column(name = "f_order_type")
    private Integer orderType;

    @Column(name = "f_user_id")
    private String userId;

    @Column(name = "f_timestamp")
    private Date timestamp;

    @Column(name = "f_amount")
    private BigDecimal amount;

    @Column(name = "f_price")
    private BigDecimal price;

    @Column(name = "f_status")
    private Integer status;

    @Column(name = "f_base_fee")
    private BigDecimal baseFee;

    @Column(name = "f_quote_fee")
    private BigDecimal quoteFee;

    @Column(name = "f_matched_quote_amount")
    private BigDecimal matchedQuoteAmount;

    @Column(name = "f_matched_base_amount")
    private BigDecimal matchedBaseAmount;

    @Column(name = "f_last_cr")
    private Long lastCr;

    @Transient
    private int base;

    @Transient
    private int quote;

    @Transient
    private String symbol;

    @Override
    public String originTable() {
        return "t_order";
    }

    @Override
    public String partitionTable() {
        return String.format("t_order_%d_%d", base, quote);
    }

    @Override
    public String key() {
        return String.format("%d_%d", base, quote);
    }



}
