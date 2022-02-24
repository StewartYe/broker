package vip.bitcove.nexus.component;

import vip.bitcove.nexus.core.dto.ClearingResult;
import vip.bitcove.nexus.core.dto.Symbol;

import java.util.List;

public interface NewestTradesCache {

    void offer(List<ClearingResult> clearingResults, Symbol symbol);


}
