package vip.bitcove.nexus.component;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import vip.bitcove.nexus.core.dto.OrderStatus;
import vip.bitcove.nexus.core.dto.PersistentOrder;
import vip.bitcove.nexus.dao.repository.PersistentOrderRepository;
import vip.bitcove.nexus.web.component.Blowfish;
import vip.bitcove.nexus.web.config.ExChannelConfig;
import vip.bitcove.nexus.web.controller.ExchangeV2Controller;

import java.math.BigDecimal;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

//@RunWith(SpringJUnit4ClassRunner.class)
//@ComponentScan(excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = ExChannelConfig.class))
//@SpringBootTest(webEnvironment = RANDOM_PORT)
public class OrderTest {

    @Autowired
    private Orders orders;

    @Autowired
    private PersistentOrderRepository orderRepository;

    @Autowired
    private Blowfish blowfish;

    @Autowired
    private ExchangeV2Controller controller;

//    @Test
//    @Rollback
    public void testCancelAllOrder() {
    }

//    @Test
//    @Rollback
    public void testBatchCancelOrder() {
        PersistentOrder order = new PersistentOrder()
                .setOrderType(1)
//                .setDirection(1)
                .setAmount(new BigDecimal("10"))
                .setPrice(new BigDecimal("10"))
                .setQuote(1000)
                .setBase(1002)
                .setUserId("0x478b20ac90")
                .setTimestamp(new Date())
                .setBaseFee(BigDecimal.ZERO)
                .setQuoteFee(BigDecimal.ZERO)
                .setMatchedBaseAmount(BigDecimal.ZERO)
                .setMatchedQuoteAmount(BigDecimal.ZERO)
                .setStatus(OrderStatus.PLACED.getCode());

        orderRepository.create(order);
        Long id = order.getId();
        List<String> ids = new LinkedList<>();
        ids.add(blowfish.encryptLong(id));
        assert id.compareTo(blowfish.decryptToLong(blowfish.encryptLong(id))) == 0;
//        controller.batchCancel(new BatchCancelOrderPO().setOrderIds(ids));
    }
}

