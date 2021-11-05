package vip.bitcove.nexus.component;

import lombok.extern.slf4j.Slf4j;
import vip.bitcove.nexus.core.dto.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public interface NewestTradesCache {

    void offer(List<ClearingResult> clearingResults, Symbol symbol);


}
