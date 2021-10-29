package vip.bitcove.nexus.core.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.persistence.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

@Data
@Accessors(chain = true)
@Entity
@Table(name = "t_clearing_result")
public class ClearingResult implements PartitionedEntity {

    @Id
    @Column(name = "f_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "f_event_id")
    private Long eventId;

    @Column(name = "f_order_id")
    private Long orderId;

    @Column(name = "f_user_id")
    private String userId;

    @Column(name = "f_status")
    private Integer status;

    @Column(name = "f_role")
    private Integer role;

    @Column(name = "f_ask_or_bid")
    private Integer askOrBid;

    @Column(name = "f_price")
    private BigDecimal price;

    @Column(name = "f_quote_delta")
    private BigDecimal quoteDelta;

    @Column(name = "f_base_delta")
    private BigDecimal baseDelta;

    @Column(name = "f_quote_charge")
    private BigDecimal quoteCharge;

    @Column(name = "f_base_charge")
    private BigDecimal baseCharge;

    @Column(name = "f_timestamp")
    private Timestamp timestamp;

    @Transient
    private int base;

    @Transient
    private int quote;

    @Override
    public String originTable() {
        return "t_clearing_result";
    }

    @Override
    public String partitionTable() {
        return String.format("t_clearing_result_%d_%d", base, quote);
    }

    @Override
    public String key() {
        return String.format("%d_%d", base, quote);
    }
}