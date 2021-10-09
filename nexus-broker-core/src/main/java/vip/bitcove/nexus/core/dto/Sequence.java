package vip.bitcove.nexus.core.dto;


import lombok.Data;
import lombok.experimental.Accessors;

import javax.persistence.*;
import java.util.Date;

@Data
@Accessors(chain = true)
@Entity
@Table(name = "t_sequence")
public class Sequence {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "f_id")
    private Long id;

    @Column(name = "f_status")
    private Integer status;

    @Column(name = "f_timestamp")
    private Date timestamp;

    @Column(name = "f_cmd")
    private String cmd;

}