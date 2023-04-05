package vip.bitcove.nexus.dao.repository;

import org.apache.ibatis.annotations.InsertProvider;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface InviterRepository {

    @InsertProvider(value = SqlProvider.class, method = "insert")
    void saveIfAbsent(@Param("inviter") String inviter, @Param("invitee") String invitee);

    class SqlProvider {
        public static String insert() {
            return "INSERT IGNORE INTO t_inviter(f_inviter, f_invitee)  values(#{inviter}, #{invitee});";
        }
    }

}
