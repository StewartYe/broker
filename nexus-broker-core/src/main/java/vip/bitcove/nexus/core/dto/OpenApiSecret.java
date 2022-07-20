package vip.bitcove.nexus.core.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.persistence.*;
import java.util.Date;

@Data
@Accessors(chain = true)
@Entity
@Table(name = "t_openapi_secret")
public class OpenApiSecret {

    @Id
    @Column(name = "f_address")
    public String address;

    @Column(name = "f_secret_key")
    public String appSecret;

    @Column(name = "f_expire_at")
    public Date expireAt;

    public boolean notExpired() {
        return expireAt == null ||expireAt.after(new Date());
    }

    public boolean expired() {
        return !notExpired();
    }
}
