package vip.bitcove.nexus.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vip.bitcove.nexus.core.dto.Currency;
import vip.bitcove.nexus.core.dto.SysCurrentState;

@Repository
public interface SysCurrentStateRepository extends JpaRepository<SysCurrentState, Long> {

}
