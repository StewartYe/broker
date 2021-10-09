package vip.bitcove.nexus.component;

import com.google.common.collect.ImmutableMap;
import vip.bitcove.nexus.core.dto.Currency;
import vip.bitcove.nexus.core.dto.Symbol;

import java.util.Optional;

public interface MetaWatchdog {

    ImmutableMap<String, Symbol> symbols();

    ImmutableMap<String, Currency> currencies();

    Optional<Symbol> symbol(String name);

    Optional<Currency> currency(String name);
}
