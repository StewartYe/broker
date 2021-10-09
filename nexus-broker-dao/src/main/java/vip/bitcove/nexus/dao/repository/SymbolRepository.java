package vip.bitcove.nexus.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vip.bitcove.nexus.core.dto.Symbol;

/**
 * @author mac
 */
@Repository
public interface SymbolRepository extends JpaRepository<Symbol, Long> {
}
