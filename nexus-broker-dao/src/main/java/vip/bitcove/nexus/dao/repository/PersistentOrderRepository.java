package vip.bitcove.nexus.dao.repository;

import org.apache.ibatis.annotations.*;
import vip.bitcove.nexus.core.dto.PersistentOrder;

import java.util.List;

@Mapper
public interface PersistentOrderRepository {

    @Options(useGeneratedKeys = true, keyColumn = "f_id", keyProperty = "id")
    @Insert("insert into t_order_${o.base}_${o.quote}(f_user_id,f_order_type,f_amount,f_price) values(#{o.userId},#{o.orderType},#{o.amount},#{o.price})")
    int create(PersistentOrder o);

    @Update("update t_order_${o.base}_${o.quote} set f_version=f_version+1,f_status=#{o.status},f_matched_quote_amount=#{o.matchedQuoteAmount},f_matched_base_amount=#{o.matchedBaseAmount},f_last_cr=#{o.lastCr} where f_id=#{o.id} and f_version=#{o.version} and f_last_cr<#{o.lastCr}")
    int update(PersistentOrder o);

    @ResultType(PersistentOrder.class)
    @Select("select * from t_order_${base}_${quote} where f_user_id=#{userId} and f_status in (0,3) and f_id<#{from} order by f_id desc limit #{count}")
    List<PersistentOrder> findActiveOrders(int base, int quote, String userId, long from, int count);

    @ResultType(PersistentOrder.class)
    @Select("select * from t_order_${base}_${quote} where f_user_id=#{userId} and f_id<#{from} order by f_id desc limit #{count}")
    List<PersistentOrder> findOrders(int base, int quote, String userId, long from, int count);

    @ResultType(PersistentOrder.class)
    @Select("select * from t_order_${base}_${quote} where f_id=#{id}")
    PersistentOrder retrieve(int base, int quote, long id);
}
