package vip.bitcove.nexus.component;

import vip.bitcove.nexus.core.dto.CoreBalance;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

public interface Accounts {

    CompletableFuture<CoreBalance> retrieve(String userId, Integer currency);

    Map<String, CoreBalance> retrieveAll(String userId);
}
