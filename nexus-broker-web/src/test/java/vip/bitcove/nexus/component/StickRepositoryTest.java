package vip.bitcove.nexus.component;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import vip.bitcove.nexus.component.TradingListener;
import vip.bitcove.nexus.component.MetaWatchdogImpl;
import vip.bitcove.nexus.core.dto.Stick;
import vip.bitcove.nexus.dao.repository.StickRepository;
import vip.bitcove.nexus.web.config.ExChannelConfig;

import javax.persistence.EntityManager;
import java.math.BigDecimal;

@RunWith(SpringJUnit4ClassRunner.class)
@ComponentScan(excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = {
        ExChannelConfig.class,
        TradingListener.class,
        MetaWatchdogImpl.class,
}))
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class StickRepositoryTest {

    @Autowired
    StickRepository repo;

    @Qualifier("entityManager")
    @Autowired
    EntityManager sessions;

    @Test
//    @Rollback
    public void testPartition() {
//        Session session = sessions.unwrap(Session.class);
        var stick = new Stick()
                .setQuote(1)
                .setBase(0)
                .setOpen(BigDecimal.ONE)
                .setClose(BigDecimal.ONE)
                .setHigh(BigDecimal.ONE)
                .setLow(BigDecimal.ONE)
                .setId(1L)
                .setLastCr(1L)
                .setAmount(BigDecimal.ONE)
                .setVol(BigDecimal.ONE);
//        PartitionContext.prepare(stick);
//        var s = repo.save(stick);
//        Assertions.assertThat(s.setBase(0).setQuote(1)).isEqualTo(stick);
//        PartitionContext.prepare(stick);
//        var s = session.find(Stick.class, 1L);
//        var ss = repo.getOne(1L);
//        Assertions.assertThat(ss.setBase(0).setQuote(1)).isEqualTo(stick);
//        PartitionContext.prepare(stick);
//        Assertions.assertThat(repo.findAll()).hasSize(1);
//        session.close();
    }

}
