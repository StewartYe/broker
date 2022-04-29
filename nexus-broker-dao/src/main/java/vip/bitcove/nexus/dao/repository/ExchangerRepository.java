package vip.bitcove.nexus.dao.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultType;
import org.apache.ibatis.annotations.Select;
import vip.bitcove.nexus.core.dto.Exchanger;
import vip.bitcove.nexus.core.dto.Maker;

@Mapper
public interface ExchangerRepository {

    @ResultType(Exchanger.class)
    @Select("select * from t_exchanger where f_address=#{address}")
    Exchanger findByAddress(@Param("address") String address);


    @ResultType(Maker.class)
    @Select("select * from t_exchange where f_secret_key=#{secret}")
    Exchanger findBySecretKey(@Param("secret") String secret);
}
