package vip.bitcove.nexus.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import vip.bitcove.nexus.core.dto.OpenApiSecret;

import javax.transaction.Transactional;

@Repository
public interface OpenApiSecretRepository extends JpaRepository<OpenApiSecret, String> {

    @Query(value = "select * from t_openapi_secret where f_address=?1", nativeQuery = true)
    OpenApiSecret findByAddress(String address);


    @Query(value = "select * from t_openapi_secret where f_secret_key=?1", nativeQuery = true)
    OpenApiSecret findBySecretKey(String secret);

    @Modifying
    @Transactional
    @Query(nativeQuery = true, value = "delete from t_openapi_secret where f_address=?1")
    int deleteByAddress(String address);
}
