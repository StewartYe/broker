package vip.bitcove.nexus.component;

import com.google.common.collect.ImmutableSet;
import vip.bitcove.nexus.core.dto.Currency;
import vip.bitcove.nexus.core.dto.Symbol;

import java.util.Optional;

public interface MetaWatchdog {

    ImmutableSet<Symbol> symbols();

    ImmutableSet<Currency> currencies();

    Optional<Symbol> symbol(String name);

    Optional<Symbol> symbol(int base, int quote);

    Optional<Symbol> symbolbykey(String key);

    Optional<Currency> currency(String name);

    Optional<Currency> currency(int currencyId);
}
