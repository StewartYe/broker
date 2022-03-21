package vip.bitcove.nexus.component;

import vip.bitcove.nexus.core.dto.ClearingResult;
import vip.bitcove.nexus.core.dto.Symbol;

import java.util.List;

public interface ClearingService {

    List<ClearingResult> queryGreaterThanId(Symbol symbol, Long id, int size);

    List<ClearingResult> queryByOrderId(Symbol symbol, Long orderId);

    List<ClearingResult> queryByEventId(Symbol symbol, Long eventId);

}
