package vip.bitcove.nexus.component;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vip.bitcove.nexus.component.channel.ExChannel;
import vip.bitcove.nexus.core.dto.*;
import vip.bitcove.nexus.core.exception.CodeFormattedException;
import vip.bitcove.nexus.core.exception.ErrorMsg;
import vip.bitcove.nexus.dao.repository.PersistentOrderRepository;
import vip.bitcove.nexus.dao.repository.SequenceRepository;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
public class OrdersImpl implements Orders {

    @Autowired
    private SequenceRepository sequenceRepository;

    @Autowired
    private PersistentOrderRepository orderRepository;

    @Autowired
    private ExChannel exChannel;

    @Autowired
    GaloisSystem galoisSystem;

    @Autowired
    MetaWatchdog watchdog;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Pair<PersistentOrder, Sequence> place(Command command) {
        PersistentOrder order = new PersistentOrder()
                .setOrderType(command.getCmd())
                .setAmount(new BigDecimal(command.getAmount()))
                .setPrice(new BigDecimal(command.getPrice()))
                .setQuote(command.getQuote())
                .setBase(command.getBase())
                .setUserId(command.getUserId())
                .setStatus(OrderStatus.PLACED.getCode());
        if (orderRepository.create(order) == 0) {
            throw new DataIntegrityViolationException("place order failed");
        }
        Sequence sequence = new Sequence()
                .setCmd(command.setOrderId(order.getId()).toJson())
                .setTimestamp(new Date())
                .setStatus(SequenceStatus.PENDING.getCode());
        sequenceRepository.create(sequence);
        return Pair.of(order, sequence);
    }

    @Override
    public void cancel(Command command) {
        PersistentOrder order = orderRepository.retrieve(command.getBase(), command.getQuote(), command.getOrderId());
        if (order == null) {
            throw new CodeFormattedException(ErrorMsg.ORDER_NOT_FOUND);
        }
        if (order.getStatus() == OrderStatus.CANCELED.getCode() || order.getStatus() == OrderStatus.FILLED.getCode()) {
            throw new CodeFormattedException(ErrorMsg.ORDER_STATUS_ERROR);
        }
        Symbol symbol = watchdog.symbol(command.getBase(), command.getQuote()).orElseThrow(() -> new CodeFormattedException(ErrorMsg.SYMBOL_NOT_OPENING));
        var coreOrder = galoisSystem.getOrder(command.getOrderId(), symbol);
        if (coreOrder.isEmpty()) {
            throw new CodeFormattedException(ErrorMsg.ORDER_STATUS_ERROR);
        }
        Sequence sequence = new Sequence()
                .setCmd(command.toJson())
                .setTimestamp(new Date())
                .setStatus(SequenceStatus.PENDING.getCode());
        if (sequenceRepository.create(sequence) == 0) {
            throw new DataIntegrityViolationException("cancel order failed");
        }
    }

    @Override
    public Optional<PersistentOrder> find(Symbol symbol, Long id) {
        return Optional.ofNullable(orderRepository.retrieve(symbol.getBase(), symbol.getQuote(), id))
                .map(o -> o.setBase(symbol.getBase()).setQuote(symbol.getQuote()).setSymbol(symbol.name()));
    }

    @Override
    public List<PersistentOrder> findAll(Symbol symbol, String userId, long from, int count) {
        var r = orderRepository.findOrders(symbol.getBase(), symbol.getQuote(), userId, from, count);
        r.forEach(k -> k.setBase(symbol.getBase()).setQuote(symbol.getQuote()).setSymbol(symbol.name()));
        return r;
    }

    @Override
    public List<PersistentOrder> findActive(Symbol symbol, String userId, long from, int count) {
        var r = orderRepository.findActiveOrders(symbol.getBase(), symbol.getQuote(), userId, from, count);
        r.forEach(k -> k.setBase(symbol.getBase()).setQuote(symbol.getQuote()).setSymbol(symbol.name()));
        return r;
    }

    @Override
    public List<PersistentOrder> findActiveOrdersBySymbol(Symbol symbol, String userId) {
        var r = orderRepository.findActiveOrdersNoPage(symbol.getBase(), symbol.getQuote(), userId);
        r.forEach(k -> k.setBase(symbol.getBase()).setQuote(symbol.getQuote()).setSymbol(symbol.name()));
        return r;
    }

    @Override
    public CompletableFuture<CoreOrder> retrieve(Command command) {
        return exChannel.request(command).thenApply(e -> e.decode(CoreOrder.class));
    }

    @Override
    public Optional<PersistentOrder> apply(ClearingResult cr) {
        var order = orderRepository.retrieve(cr.getBase(), cr.getQuote(), cr.getOrderId());
        if (order == null) {
            return Optional.empty();
        }
        order.setBase(cr.getBase()).setQuote(cr.getQuote());
        var oldLastCr = order.getLastCr();
        int records = 0;
        if (oldLastCr < cr.getId()) {
            order.setMatchedBaseAmount(order.getMatchedBaseAmount().add(cr.getBaseDelta().abs()))
                    .setMatchedQuoteAmount(order.getMatchedQuoteAmount().add(cr.getQuoteDelta().abs()))
                    .setStatus(cr.getStatus())
                    .setLastCr(cr.getId())
                    .setBaseFee(order.getBaseFee().add(cr.getBaseCharge()))
                    .setQuoteFee(order.getQuoteFee().add(cr.getQuoteCharge()));
           /* records = orderRepository.update(order);
            if (records == 0) {
                return apply(cr);
            }*/
        }

        return Optional.of(order);
    }
}
