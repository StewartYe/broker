package vip.bitcove.nexus.dao.repository;

import org.apache.ibatis.annotations.*;
import vip.bitcove.nexus.core.dto.PersistentOrder;

import java.util.List;

@Mapper
public interface PersistentOrderRepository {

    @Options(useGeneratedKeys = true, keyColumn = "f_id", keyProperty = "id")
    @Insert("insert into t_order_${o.base}_${o.quote}(f_user_id,f_order_type,f_amount,f_price) values(#{o.userId},#{o.orderType},#{o.amount},#{o.price})")
    int create(@Param("o") PersistentOrder o);

    @Update("update t_order_${o.base}_${o.quote} set f_version=f_version+1,f_status=#{o.status},f_matched_quote_amount=#{o.matchedQuoteAmount},f_matched_base_amount=#{o.matchedBaseAmount},f_last_cr=#{o.lastCr}, f_base_fee=#{o.baseFee}, f_quote_fee=#{o.quoteFee} where f_id=#{o.id} and f_version=#{o.version} and f_last_cr<#{o.lastCr}")
    int update(@Param("o") PersistentOrder o);

    @ResultType(PersistentOrder.class)
    @Select("select * from t_order_${base}_${quote} where f_user_id=#{userId} and f_status in (0,3) and f_id<#{from} order by f_id desc limit #{count}")
    List<PersistentOrder> findActiveOrders(@Param("base") int base, @Param("quote") int quote, @Param("userId") String userId, @Param("from") long from, @Param("count") int count);

    @ResultType(PersistentOrder.class)
    @Select("select * from t_order_${base}_${quote} where f_user_id=#{userId} and f_status in (0,3)")
    List<PersistentOrder> findActiveOrdersNoPage(@Param("base") int base, @Param("quote") int quote, @Param("userId") String userId);

    @ResultType(PersistentOrder.class)
    @Select("select * from t_order_${base}_${quote} where f_user_id=#{userId} and f_id<#{from} order by f_id desc limit #{count}")
    List<PersistentOrder> findOrders(@Param("base") int base, @Param("quote") int quote, @Param("userId") String userId, @Param("from") long from, @Param("count") int count);

    @ResultType(PersistentOrder.class)
    @Select("select * from t_order_${base}_${quote} where f_id=#{id}")
    PersistentOrder retrieve(@Param("base") int base, @Param("quote") int quote, @Param("id") long id);

    @Delete("delete from t_order_${base}_${quote} where f_id=#{id}")
    int delete(@Param("base") int base, @Param("quote") int quote, @Param("id") long id);
}
