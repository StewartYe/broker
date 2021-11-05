package vip.bitcove.nexus.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import vip.bitcove.nexus.core.dto.Currency;
import vip.bitcove.nexus.core.dto.SysCurrentState;

@Repository
public interface SysCurrentStateRepository extends JpaRepository<SysCurrentState, Long> {

    @Query(value = "select * from t_sys_current_state where f_state_key=?1", nativeQuery = true)
    SysCurrentState findByKey(String key);

}
