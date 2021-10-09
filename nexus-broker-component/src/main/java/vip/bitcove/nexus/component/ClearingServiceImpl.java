package vip.bitcove.nexus.component;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.bitcove.nexus.core.dto.ClearingResult;
import vip.bitcove.nexus.core.dto.Symbol;
import vip.bitcove.nexus.dao.repository.ClearingResultRepository;

import java.util.List;

@Service
@Transactional
public class ClearingServiceImpl implements ClearingService {

    @Autowired
    private ClearingResultRepository repo;

    @Override
    public List<ClearingResult> queryGreaterThanId(Symbol symbol, Long id, int size) {
//        PartitionContext.prepare(new ClearingResult().setBase(symbol.getBase()).setQuote(symbol.getQuote()));
//        var crs = new DefaultMapperHandler<ClearingResult>();
        var crs = repo.selectAfter(symbol.getBase(), symbol.getQuote(), id, size);
        crs.forEach(cr -> cr.setBase(symbol.getBase()).setQuote(symbol.getQuote()));
        return crs;
    }

    @Override
    public List<ClearingResult> queryByOrderId(Symbol symbol, Long orderId) {
//        PartitionContext.prepare(new ClearingResult().setBase(symbol.getBase()).setQuote(symbol.getQuote()));
//        var crs = new DefaultMapperHandler<ClearingResult>();
        var crs = repo.findByOrderId(symbol.getBase(), symbol.getQuote(), orderId);
        crs.forEach(cr -> cr.setBase(symbol.getBase()).setQuote(symbol.getQuote()));
        return crs;
    }
}
