package vip.bitcove.nexus.component;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import vip.bitcove.nexus.core.dto.ClearingResult;
import vip.bitcove.nexus.core.dto.Role;
import vip.bitcove.nexus.core.dto.Scale;
import vip.bitcove.nexus.core.dto.Stick;
import vip.bitcove.nexus.dao.repository.StickRepository;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.*;

@RunWith(SpringJUnit4ClassRunner.class)
public class MarketsTest {

    @Test
    public void loadEmpty() {
        MarketsImpl mock = new MarketsImpl();
        mock.sticks = new MockStickRepository();
        Map<String, List<Stick>> loaded = Map.of("0_1", new LinkedList<>());
        var now = System.currentTimeMillis() - System.currentTimeMillis() % 300_000;
        mock.init(loaded, now);
        mock.applyOnTrade(new ClearingResult()
                .setId(1L)
                .setTimestamp(new Timestamp(now))
                .setBase(0)
                .setQuote(1)
                .setBaseDelta(BigDecimal.ONE)
                .setRole(Role.MAKER.getCode())
                .setQuoteDelta(new BigDecimal("100"))
                .setPrice(new BigDecimal("100")));
        var m1 = mock.getSticks("0_1", Scale.MINUTE);
        var m5 = mock.getSticks("0_1", Scale.MINUTE_5);
        var m15 = mock.getSticks("0_1", Scale.MINUTE_15);
        var m30 = mock.getSticks("0_1", Scale.MINUTE_30);
        var h1 = mock.getSticks("0_1", Scale.HOUR);
        var h4 = mock.getSticks("0_1", Scale.HOUR_4);
        var d1 = mock.getSticks("0_1", Scale.DAY);
        var w1 = mock.getSticks("0_1", Scale.WEEK);
        Assertions.assertThat(m1).hasSize(1);
        Assertions.assertThat(m5).hasSize(1);
        Assertions.assertThat(m15).hasSize(1);
        Assertions.assertThat(m30).hasSize(1);
        Assertions.assertThat(h1).hasSize(1);
        Assertions.assertThat(h4).hasSize(1);
        Assertions.assertThat(d1).hasSize(1);
        Assertions.assertThat(w1).hasSize(1);
        mock.applyOnTrade(new ClearingResult()
                .setId(2L)
                .setTimestamp(new Timestamp(now + 61_000))
                .setBase(0)
                .setQuote(1)
                .setBaseDelta(BigDecimal.ONE)
                .setRole(Role.MAKER.getCode())
                .setQuoteDelta(new BigDecimal("200"))
                .setPrice(new BigDecimal("200")));
        Assertions.assertThat(mock.getSticks("0_1", Scale.MINUTE)).hasSize(2);
        Assertions.assertThat(mock.getSticks("0_1", Scale.MINUTE_5)).hasSize(1);
        var m50 = mock.getSticks("0_1", Scale.MINUTE_5).get(0);
        Assertions.assertThat(m50.getVol()).isEqualTo(new BigDecimal("300"));
        Assertions.assertThat(m50.getAmount()).isEqualTo(new BigDecimal("2"));
        Assertions.assertThat(m50.getOpen()).isEqualTo(new BigDecimal("100"));
        Assertions.assertThat(m50.getHigh()).isEqualTo(new BigDecimal("200"));
        Assertions.assertThat(m50.getLow()).isEqualTo(new BigDecimal("100"));
        Assertions.assertThat(m50.getClose()).isEqualTo(new BigDecimal("200"));
    }

    @Test
    public void loadDiscontinuous() {
        MarketsImpl mock = new MarketsImpl();
        mock.sticks = new MockStickRepository();
        var now = System.currentTimeMillis() - System.currentTimeMillis() % 300_000;
        Map<String, List<Stick>> loaded = Map.of("0_1", List.of(
                new Stick(now,
                        Scale.MINUTE.getMillis(),
                        new BigDecimal("100"),
                        BigDecimal.ONE,
                        0,
                        1,
                        0),
                // now + 60_000 is missing
                new Stick(now + 120_000,
                        Scale.MINUTE.getMillis(),
                        new BigDecimal("150"),
                        BigDecimal.ONE,
                        0,
                        1,
                        1)));
        mock.init(loaded, now + 120_000);
        var m1 = mock.getSticks("0_1", Scale.MINUTE);
        var m5 = mock.getSticks("0_1", Scale.MINUTE_5);
        var m15 = mock.getSticks("0_1", Scale.MINUTE_15);
        var m30 = mock.getSticks("0_1", Scale.MINUTE_30);
        var h1 = mock.getSticks("0_1", Scale.HOUR);
        var h4 = mock.getSticks("0_1", Scale.HOUR_4);
        var d1 = mock.getSticks("0_1", Scale.DAY);
        var w1 = mock.getSticks("0_1", Scale.WEEK);
        Assertions.assertThat(m1).hasSize(3);
        Assertions.assertThat(m5).hasSize(1);
        Assertions.assertThat(m15).hasSize(1);
        Assertions.assertThat(m30).hasSize(1);
        Assertions.assertThat(h1).hasSize(1);
        Assertions.assertThat(h4).hasSize(1);
        Assertions.assertThat(d1).hasSize(1);
        Assertions.assertThat(w1).hasSize(1);
        var m50 = mock.getSticks("0_1", Scale.MINUTE_5).get(0);
        Assertions.assertThat(m50.getVol()).isEqualTo(new BigDecimal("250"));
        Assertions.assertThat(m50.getAmount()).isEqualTo(new BigDecimal("2"));
        Assertions.assertThat(m50.getOpen()).isEqualTo(new BigDecimal("100"));
        Assertions.assertThat(m50.getHigh()).isEqualTo(new BigDecimal("150"));
        Assertions.assertThat(m50.getLow()).isEqualTo(new BigDecimal("100"));
        Assertions.assertThat(m50.getClose()).isEqualTo(new BigDecimal("150"));
    }

    @Test
    public void applyOnTimeout() {
        MarketsImpl mock = new MarketsImpl();
        mock.sticks = new MockStickRepository();
        var now = System.currentTimeMillis() - System.currentTimeMillis() % 300_000;
        Map<String, List<Stick>> loaded = Map.of("0_1", List.of(
                new Stick(now,
                        Scale.MINUTE.getMillis(),
                        new BigDecimal("100"),
                        BigDecimal.ONE,
                        0,
                        1,
                        0),
                new Stick(now + 120_000,
                        Scale.MINUTE.getMillis(),
                        new BigDecimal("150"),
                        BigDecimal.ONE,
                        0,
                        1,
                        1)));
        mock.init(loaded, now + 120_000);
        mock.applyOnTimeout("0_1", now + 180_000);
        var m1 = mock.getSticks("0_1", Scale.MINUTE);
        var m5 = mock.getSticks("0_1", Scale.MINUTE_5);
        var m15 = mock.getSticks("0_1", Scale.MINUTE_15);
        var m30 = mock.getSticks("0_1", Scale.MINUTE_30);
        var h1 = mock.getSticks("0_1", Scale.HOUR);
        var h4 = mock.getSticks("0_1", Scale.HOUR_4);
        var d1 = mock.getSticks("0_1", Scale.DAY);
        var w1 = mock.getSticks("0_1", Scale.WEEK);
        Assertions.assertThat(m1).hasSize(4);
        Assertions.assertThat(m1.get(3).getVol()).isEqualTo(BigDecimal.ZERO);
        Assertions.assertThat(m1.get(3).getAmount()).isEqualTo(BigDecimal.ZERO);
        Assertions.assertThat(m1.get(3).getOpen()).isEqualTo(m1.get(2).getClose());
        Assertions.assertThat(m5).hasSize(1);
    }

    static class MockStickRepository implements StickRepository {

        final LinkedHashMap<Long, Stick> storage = new LinkedHashMap<>();

        @Override
        public List<Stick> findAll(int base, int quote) {
            return new ArrayList<>(storage.values());
        }

        @Override
        public void saveIfAbsent(Stick s) {
            storage.putIfAbsent(s.getId(), s);
        }
    }
}
