package vip.bitcove.nexus.dao.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultType;
import org.apache.ibatis.annotations.Select;
import vip.bitcove.nexus.core.dto.Maker;

import java.util.List;

@Mapper
public interface MakerRepository {

    @ResultType(Maker.class)
    @Select("select * from t_maker")
    List<Maker> findAll();

    @ResultType(Maker.class)
    @Select("select * from t_maker where f_address=#{address}")
    Maker findByAddress(@Param("address") String address);


}
