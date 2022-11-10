package vip.bitcove.nexus.component;

import org.springframework.data.util.Pair;
import vip.bitcove.nexus.core.dto.ClearingResult;
import vip.bitcove.nexus.core.dto.Scale;
import vip.bitcove.nexus.core.dto.Stick;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface Markets {

    void init(Map<String, List<Stick>> loaded, Long timestamp);

    boolean isLoaded();

    Map<String, Stick> getDailyIndex();

    List<Stick> getSticks(String symbol, Scale scale);

    Pair<List<Stick>, List<Stick>> applyOnTimeout(String symbol, Long timestamp);

    Pair<List<Stick>, List<Stick>> applyOnTrade(ClearingResult cr);

    Optional<Long> getRecentId(String symbol);


}
