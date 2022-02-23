package vip.bitcove.nexus.core.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

@Data
@Accessors(chain = true)
@Entity
@Table(name = "t_maker")
public class Maker {

    @Id
    @Column(name = "f_address")
    public String address;

    @Column()
    public String appSecret;

    @Column(name = "f_timestamp")
    public Date timestamp;

}
