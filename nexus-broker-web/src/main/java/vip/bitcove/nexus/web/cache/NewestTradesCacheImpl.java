package vip.bitcove.nexus.web.cache;

import org.apache.commons.collections4.queue.CircularFifoQueue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import vip.bitcove.nexus.component.NewestTradesCache;
import vip.bitcove.nexus.core.dto.ClearingResult;
import vip.bitcove.nexus.core.dto.Role;
import vip.bitcove.nexus.core.dto.Symbol;
import vip.bitcove.nexus.dao.repository.ClearingResultRepository;
import vip.bitcove.nexus.dao.repository.SymbolRepository;
import vip.bitcove.nexus.web.data.vo.TradeVO;

import javax.annotation.PostConstruct;
import java.awt.print.Printable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class NewestTradesCacheImpl implements NewestTradesCache {


    @Autowired
    private ClearingResultRepository clearingResultRepository;

    @Autowired
    private SymbolRepository symbolRepository;

    private ConcurrentHashMap<String, CircularFifoQueue<TradeVO>> map = new ConcurrentHashMap<>();

    public List<TradeVO> getVos(String s) {
        return new ArrayList<>(map.getOrDefault(s, new CircularFifoQueue<>(1)));
    }
    @Override
    public void offer(List<ClearingResult> clearingResult, Symbol symbol) {

        clearingResult.stream().filter(c-> c.getRole() == Role.MAKER.getCode())
                .filter(c->c.getBaseDelta().compareTo(BigDecimal.ZERO)!=0).forEach(c->{
            CircularFifoQueue<TradeVO> queue = map.get(symbol.name());
            if(queue == null) {
                queue = new CircularFifoQueue<>(100);
                map.put(symbol.name(), queue);
            }
            map.get(symbol.name()).offer(new TradeVO(c, symbol));
        });

    }

    @PostConstruct
    private void init() {
        List<Symbol> symbolList = symbolRepository.findAll();

        symbolList.forEach(s->{
            CircularFifoQueue<TradeVO> queue = new CircularFifoQueue<>(100);
            map.put(s.name(), queue);
            List<ClearingResult> results = clearingResultRepository.findLastTrades(s.getBase(), s.getQuote());
            Collections.reverse(results);
            results.forEach(r->{
                TradeVO vo = new TradeVO(r, s);
                map.get(s.name()).offer(vo);
            });
        });

    }
}
