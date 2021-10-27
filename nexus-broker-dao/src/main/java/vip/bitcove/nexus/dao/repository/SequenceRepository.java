package vip.bitcove.nexus.dao.repository;

import org.apache.ibatis.annotations.*;
import vip.bitcove.nexus.core.dto.PersistentOrder;
import vip.bitcove.nexus.core.dto.Sequence;

import java.util.List;

@Mapper
public interface SequenceRepository {

    @Options(useGeneratedKeys = true, keyColumn = "f_id", keyProperty = "id")
    @Insert("insert into t_sequence(f_cmd) values(#{s.cmd})")
    int create(@Param("s") Sequence s);


    @ResultType(Sequence.class)
    @Select("select * from t_sequence where f_id>#{lastId} and f_status=2 limit #{count}")
    List<Sequence> findFailed(@Param("lastId") Long lastId, @Param("count") int count);

}
