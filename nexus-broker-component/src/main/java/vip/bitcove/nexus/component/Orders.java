package vip.bitcove.nexus.component;

import org.springframework.data.util.Pair;
import vip.bitcove.nexus.core.dto.*;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

public interface Orders extends Function<ClearingResult, Optional<PersistentOrder>> {

    Pair<PersistentOrder, Sequence> place(Command command);

    void cancel(Command command);

    Optional<PersistentOrder> find(Symbol symbol, Long id);

    List<PersistentOrder> findAll(Symbol symbol, String userId, long from, int count);

    List<PersistentOrder> findActive(Symbol symbol, String userId, long from, int count);

    public List<PersistentOrder> findActiveOrdersBySymbol(Symbol symbol, String userId);

    CompletableFuture<CoreOrder> retrieve(Command command);
}
