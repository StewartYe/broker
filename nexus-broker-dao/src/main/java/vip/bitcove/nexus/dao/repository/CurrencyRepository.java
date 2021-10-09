package vip.bitcove.nexus.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vip.bitcove.nexus.core.dto.Currency;

@Repository
public interface CurrencyRepository extends JpaRepository<Currency, Long> {
}
