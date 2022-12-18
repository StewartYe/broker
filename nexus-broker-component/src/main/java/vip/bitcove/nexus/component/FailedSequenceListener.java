package vip.bitcove.nexus.component;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vip.bitcove.nexus.core.dto.*;
import vip.bitcove.nexus.dao.repository.PersistentOrderRepository;
import vip.bitcove.nexus.dao.repository.SequenceRepository;
import vip.bitcove.nexus.dao.repository.SysCurrentStateRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
@Component
public class FailedSequenceListener {


    @Autowired
    private SequenceRepository sequenceRepository;

    @Autowired
    private PersistentOrderRepository persistentOrderRepository;

    @Autowired
    private SysCurrentStateRepository sysCurrentStateRepository;

    @Autowired
    MessageBroker<?> messageBroker;

    private SysCurrentState sysCurrentState;

    private final int pageSize = 1000;

    @Scheduled(initialDelay = 1000, fixedDelay = 10000)
    private void handle() {

        Long lastSeqId = getLastFailedSequenceId();
        List<Sequence> sequences = sequenceRepository.findFailed(lastSeqId, pageSize);

        if (!sequences.isEmpty()) {
            var handleSuccess = handleOrderReject(sequences);
            if (handleSuccess) {
                updateLastFailedSequenceId(sequences.get(sequences.size() - 1).getId());
            }
        }
    }

    private void updateLastFailedSequenceId(Long lastFailedSequenceId) {
        sysCurrentState.setValue(lastFailedSequenceId + "");
        sysCurrentStateRepository.save(sysCurrentState);

    }

    private Long getLastFailedSequenceId() {

        sysCurrentState = sysCurrentStateRepository.findByKey("last_failed_sequence_id");
        if (sysCurrentState == null) {
            throw new RuntimeException("当前系统状态数据未初始化");
        }
        return Long.valueOf(sysCurrentState.getValue());
    }

    private boolean handleOrderReject(List<Sequence> sequences) {
        try {
            sequences.stream().filter(s -> s.getStatus().equals(SequenceStatus.REJECT.getCode())).forEach(sequence -> {
                Command command = Command.fromJson(sequence.getCmd());
                if (command.getCmd() == Command.ASK_LIMIT || command.getCmd() == Command.BID_LIMIT) {
                    //挂单失败处理
                    PersistentOrder order = new PersistentOrder().setUserId(command.getUserId())
                            .setAmount(BigDecimal.ZERO)
                            .setMatchedBaseAmount(BigDecimal.ZERO)
                            .setMatchedQuoteAmount(BigDecimal.ZERO)
                            .setPrice(BigDecimal.ZERO)
                            .setId(command.getOrderId())
                            .setStatus(OrderStatus.REJECT.getCode())
                            .setBase(command.getBase())
                            .setTimestamp(new Date())
                            .setQuote(command.getQuote());
                    persistentOrderRepository.delete(command.getBase(), command.getQuote(), command.getOrderId());
                    messageBroker.onOrderUpdate(order, null, new ArrayList<ClearingResult>());
                }
            });
            return true;
        } catch (Exception e) {
            log.error("处理订单拒绝发生异常", e);
            return false;
        }
    }
}
