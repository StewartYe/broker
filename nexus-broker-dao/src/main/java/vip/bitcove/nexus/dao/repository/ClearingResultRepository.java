package vip.bitcove.nexus.dao.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultType;
import org.apache.ibatis.annotations.Select;
import vip.bitcove.nexus.core.dto.ClearingResult;

import java.util.List;

@Mapper
public interface ClearingResultRepository {

    @ResultType(ClearingResult.class)
    @Select("select * from t_clearing_result_${base}_${quote} where f_id>#{id} limit #{size}")
    List<ClearingResult> selectAfter(@Param("base") int base, @Param("quote") int quote, @Param("id") Long id, @Param("size") int size);

    @ResultType(ClearingResult.class)
    @Select("select * from t_clearing_result_${base}_${quote} where f_order_id=#{order_id}")
    List<ClearingResult> findByOrderId(@Param("base") int base, @Param("quote") int quote, @Param("order_id") Long orderId);

    @ResultType(ClearingResult.class)
    @Select("select * from t_clearing_result_${base}_${quote} where f_event_id=#{event_id} order by f_id")
    List<ClearingResult> findByEventId(@Param("base") int base, @Param("quote") int quote, @Param("event_id") Long eventId);

    @ResultType(ClearingResult.class)
    @Select("select * from t_clearing_result_${base}_${quote} where f_role=0 and f_base_delta!=0 order by f_id desc limit 100")
    List<ClearingResult> findLastTrades(@Param("base") int base, @Param("quote") int quote);
}
