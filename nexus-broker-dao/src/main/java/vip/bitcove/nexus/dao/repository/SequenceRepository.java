package vip.bitcove.nexus.dao.repository;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import vip.bitcove.nexus.core.dto.Sequence;

@Mapper
public interface SequenceRepository {

    @Options(useGeneratedKeys = true, keyColumn = "f_id", keyProperty = "id")
    @Insert("insert into t_sequence(f_cmd) values(#{s.cmd})")
    int create(@Param("s") Sequence s);
}
