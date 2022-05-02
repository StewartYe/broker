package vip.bitcove.nexus.dao.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultType;
import org.apache.ibatis.annotations.Select;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import vip.bitcove.nexus.core.dto.Exchanger;
import vip.bitcove.nexus.core.dto.Maker;

@Repository
public interface ExchangerRepository extends JpaRepository<Exchanger, String> {

    @Query(value = "select * from t_exchanger where f_address=?1", nativeQuery = true)
    Exchanger findByAddress(String address);


    @Query(value = "select * from t_exchanger where f_secret_key=?1", nativeQuery = true)
    Exchanger findBySecretKey(String secret);
}
