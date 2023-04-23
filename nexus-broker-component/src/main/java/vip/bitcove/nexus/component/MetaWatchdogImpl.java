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
        refreshCurrencies();
        refreshSymbols();
    }

    private void refreshCurrencies() {

        List<Currency> currency = currencyRepos.findAll();
        currency.forEach(c -> currencies.put(c.getName(), c));
        log.debug("refresh currencies {}", currencies.values());

    }

    private void refreshSymbols() {

        List<Symbol> symbolList = symbolRepos.findAll();
        for (Symbol symbol : symbolList) {
            if (symbol.getOpenning()) {
                if (!symbols.containsKey(symbol.name())) {
                    symbols.put(symbol.name(), symbol);
                }
            } else {
                symbols.remove(symbol.name());
            }
        }
        log.debug("refresh symbols {}", symbols.values());
    }


    @Override
    public Optional<Symbol> symbol(int base, int quote) {
        try {
            lock.readLock().lock();
            for (Symbol symbol : symbols.values()) {
                if (symbol.getQuote() == quote && symbol.getBase() == base) {
                    return Optional.of(symbol);
                }
            }
            return Optional.empty();
        } finally {
            lock.readLock().unlock();
        }


    }

    @Override
    public Optional<Symbol> symbolbykey(String key) {

        try {
            String[] bq = key.split("_");
            Integer base  = Integer.parseInt(bq[0]);
            Integer quote = Integer.parseInt(bq[1]);
            return symbol(base, quote);
        }catch (Exception e) {
            return Optional.empty();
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

    @Override
    public Optional<Currency> currency(int currencyId) {
        try {
            lock.readLock().lock();
            for (Currency currency : currencies.values()) {
                if (currency.getId().equals(currencyId)) {
                    return Optional.of(currency);
                }
            }
            return Optional.empty();
        } finally {
            lock.readLock().unlock();
        }
    }

    @Scheduled(initialDelay = 1, fixedDelay = 100000)
    public void refresh() {
        load();
    }
}
