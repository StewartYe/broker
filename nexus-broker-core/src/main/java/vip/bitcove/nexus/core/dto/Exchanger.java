package vip.bitcove.nexus.core.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.persistence.*;
import java.util.Date;

@Data
@Accessors(chain = true)
@Entity
@Table(name = "t_exchanger")
public class Exchanger {

    @Id
    @Column(name = "f_address")
    public String address;

    @Column(name = "f_secret_key")
    public String appSecret;

    @Column(name = "f_expire_at")
    public Date expireAt;

}
