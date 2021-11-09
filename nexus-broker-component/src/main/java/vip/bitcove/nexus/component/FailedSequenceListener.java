package vip.bitcove.nexus.component;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import vip.bitcove.nexus.core.dto.*;
import vip.bitcove.nexus.dao.repository.PersistentOrderRepository;
import vip.bitcove.nexus.dao.repository.SequenceRepository;
import vip.bitcove.nexus.dao.repository.SysCurrentStateRepository;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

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

    @Scheduled(initialDelay = 100, fixedDelay = 1000)
    private void handle() {


        while(true) {

            Long lastSeqId = getLastFailedSequenceId();
            List<Sequence> sequences = sequenceRepository.findFailed(lastSeqId, pageSize);

            if(!sequences.isEmpty()) {
                handleOrderReject(sequences);
                updateLastFailedSequenceId(sequences.get(sequences.size()-1).getId());
            }

            if(sequences.size() < pageSize) {
                return;
            }

        }


    }

    private void updateLastFailedSequenceId(Long lastFailedSequenceId) {
        sysCurrentState.setValue(lastFailedSequenceId+"");
        sysCurrentStateRepository.save(sysCurrentState);

    }
    private Long getLastFailedSequenceId() {

        if(sysCurrentState == null) {
            SysCurrentState currentState = sysCurrentStateRepository.findByKey("last_failed_sequence_id");
            if(currentState == null) {
                throw new RuntimeException("当前系统状态数据未初始化");
            }
            sysCurrentState = currentState;
        }
        return Long.valueOf(sysCurrentState.getValue());
    }
    private void handleOrderReject(List<Sequence> sequences) {
        try {

            sequences.stream().filter(s-> s.getStatus().equals(SequenceStatus.REJECT.getCode())).forEach( sequence ->  {
                Command command = Command.fromJson(sequence.getCmd());
                if(command.getCmd() == Command.ASK_LIMIT || command.getCmd() == Command.BID_LIMIT) {

                    //挂单失败处理
                    PersistentOrder order = new PersistentOrder().setUserId(command.getUserId())
                            .setId(command.getOrderId())
                            .setStatus(OrderStatus.REJECT.getCode());

                    persistentOrderRepository.delete(command.getBase(), command.getQuote(), command.getOrderId());
                    messageBroker.onOrderUpdate(order);
                }
            });
        }catch (Exception e) {
            log.error("处理订单拒绝发生异常", e);
        }
    }
}
