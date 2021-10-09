package vip.bitcove.nexus.dao.repository;

import org.apache.ibatis.annotations.*;
import vip.bitcove.nexus.core.dto.Stick;

import java.util.List;

@Mapper
public interface StickRepository {

    @ResultType(Stick.class)
    @Select("select * from t_stick_${base}_${quote}")
    List<Stick> findAll(@Param("base") int base, @Param("quote") int quote);

    @InsertProvider(value = SqlProvider.class, method = "insert")
    void saveIfAbsent(@Param("s") Stick s);

    class SqlProvider {
        public static String insert() {
            return "INSERT IGNORE INTO t_stick_${s.base}_${s.quote} (f_id,f_open,f_close,f_high,f_low,f_amount,f_vol,f_last_cr)" +
                    " VALUES(#{s.id},#{s.open},#{s.close},#{s.high},#{s.low},#{s.amount},#{s.vol},#{s.lastCr})";
        }
    }
}
