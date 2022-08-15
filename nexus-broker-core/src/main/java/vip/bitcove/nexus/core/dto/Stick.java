package vip.bitcove.nexus.core.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

@Data
@Accessors(chain = true)
@Entity
@Table(name = "t_stick")
public class Stick implements PartitionedEntity {

    @Id
    @Column(name = "f_id")
    private Long id;

    @Column(name = "f_open")
    private BigDecimal open;

    @Column(name = "f_close")
    private BigDecimal close;

    @Column(name = "f_high")
    private BigDecimal high;

    @Column(name = "f_low")
    private BigDecimal low;

    @Column(name = "f_amount")
    private BigDecimal amount;

    @Column(name = "f_vol")
    private BigDecimal vol;

    @Column(name = "f_last_cr")
    private Long lastCr;

    @Transient
    private int base;

    @Transient
    private int quote;

    @Transient
    private long scale;

    public Stick() {
    }

    public Stick(ClearingResult r, long scale) {
        this(r.getTimestamp().getTime(), scale, r.getPrice(), r.getBaseDelta().abs(), r.getBase(), r.getQuote(), r.getId());
    }

    public Stick(long id, long scale, BigDecimal open, BigDecimal amount, int base, int quote, long lastCr) {
        this.id = getRescaleId(scale, id);
        this.scale = scale;
        this.open = open;
        this.amount = amount;
        close = open;
        high = open;
        low = open;
        vol = amount.multiply(open);
        this.base = base;
        this.quote = quote;
        this.lastCr = lastCr;
    }

    public Stick rescale(long scale) {

        return new Stick().setId(getRescaleId(scale))
                .setScale(scale)
                .setOpen(open)
                .setClose(close)
                .setHigh(high)
                .setLow(low)
                .setAmount(amount)
                .setVol(vol)
                .setBase(base)
                .setQuote(quote)
                .setLastCr(lastCr);
    }

    public Optional<Stick> fold(Stick stick) {
        if (stick.scale > scale || stick.id < id) {
            throw new IllegalArgumentException();
        }
        if (getRescaleId(scale) == stick.getRescaleId(scale)) {
            close = stick.close;
            high = high.max(stick.high);
            low = low.min(stick.low);
            amount = amount.add(stick.amount);
            vol = vol.add(stick.vol);
            lastCr = stick.lastCr;
            return Optional.empty();
        }
        return Optional.of(stick.rescale(scale));
    }

    private long getRescaleId(long scale) {
        return getRescaleId(scale, this.id);
    }

    public static long getRescaleId(long scale, long sid) {
        long temp_id = 0;
        if (Scale.WEEK.getMillis() == scale) {
            long offset = sid % scale;
            if (offset < Scale.DAY.getMillis() * 4) {
                temp_id = sid - offset - Scale.DAY.getMillis() * 3;
            } else {
                temp_id = sid - offset + Scale.DAY.getMillis() * 4;
            }
        } else {
            temp_id = sid - sid % scale;
        }
        return temp_id;
    }

    public Optional<Stick> apply(ClearingResult trade) {
        if (getRescaleId(scale, trade.getTimestamp().getTime()) == getRescaleId(scale)) {
            close = trade.getPrice();
            high = high.max(trade.getPrice());
            low = low.min(trade.getPrice());
            amount = amount.add(trade.getBaseDelta().abs());
            vol = vol.add(trade.getQuoteDelta().abs());
            lastCr = trade.getId();
            return Optional.empty();
        } else {
            return Optional.of(new Stick(trade, scale));
        }
    }

    public List<Stick> applyNop(long currentTime) {
        if (getRescaleId(scale, currentTime) == getRescaleId(scale)) {
            return Collections.emptyList();
        } else {
            LinkedList<Stick> nops = new LinkedList<>();
            var last = this;
            long currentId = getRescaleId(scale, currentTime);
            while (last.getId() + scale <= currentId) {
                nops.add(new Stick(last.getId() + scale,
                        last.getScale(),
                        last.getClose(),
                        BigDecimal.ZERO,
                        last.getBase(),
                        last.getQuote(),
                        last.getLastCr()));
                last = nops.peekLast();
            }
            return nops;
        }
    }

    @Override
    public String originTable() {
        return "t_stick";
    }

    @Override
    public String partitionTable() {
        return String.format("t_stick_%d_%d", base, quote);
    }

    @Override
    public String key() {
        return String.format("%d_%d", base, quote);
    }

    public static void main(String[] args) {
        System.out.println(Stick.getRescaleId(Scale.WEEK.getMillis(), 1658102400000L));
    }

}

