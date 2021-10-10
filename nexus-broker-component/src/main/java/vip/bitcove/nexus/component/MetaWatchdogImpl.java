package vip.bitcove.nexus.component;

import com.google.common.collect.ImmutableSet;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vip.bitcove.nexus.core.dto.Currency;
import vip.bitcove.nexus.core.dto.Symbol;
import vip.bitcove.nexus.dao.repository.CurrencyRepository;
import vip.bitcove.nexus.dao.repository.SymbolRepository;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Slf4j
@Component
public class MetaWatchdogImpl implements MetaWatchdog {

    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    private final Map<String, Symbol> symbols = new ConcurrentHashMap<>();

    private final Map<String, Currency> currencies = new ConcurrentHashMap<>();

    @Autowired
    private SymbolRepository symbolRepos;

    @Autowired
    private CurrencyRepository currencyRepos;

    @PostConstruct
    public void init() {
        load();
    }

    private void load() {
        List<Symbol> symbol = symbolRepos.findAll();
        List<Currency> currency = currencyRepos.findAll();
        try {
            lock.writeLock().lock();
            symbols.clear();
            currencies.clear();
            currency.forEach(c -> currencies.put(c.getName(), c));
            log.debug("refresh currencies {}", currencies.values());
            symbol.forEach(s -> symbols.put(s.name(), s));
            log.debug("refresh symbols {}", symbols.values());
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public ImmutableSet<Symbol> symbols() {
        try {
            lock.readLock().lock();
            return ImmutableSet.copyOf(symbols.values());
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public ImmutableSet<Currency> currencies() {
        try {
            lock.readLock().lock();
            return ImmutableSet.copyOf(currencies.values());
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public Optional<Symbol> symbol(String name) {
        try {
            lock.readLock().lock();
            return Optional.ofNullable(symbols.get(name));
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public Optional<Currency> currency(String name) {
        try {
            lock.readLock().lock();
            return Optional.ofNullable(currencies.get(name));
        } finally {
            lock.readLock().unlock();
        }
    }

    @Scheduled(initialDelay = 5000, fixedDelay = 10000)
    public void refresh() {
        load();
    }
}
