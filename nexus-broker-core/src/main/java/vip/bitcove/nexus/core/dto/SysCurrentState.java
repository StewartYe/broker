package vip.bitcove.nexus.core.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.persistence.*;

/**
 * @author yehuan
 */
@Data
@Accessors(chain = true)
@Entity
@Table(name = "t_sys_current_state")
public class SysCurrentState {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "f_id")
    private Long id;

    @Column(name = "f_state_key")
    private String key;

    @Column(name = "f_value")
    private String value;


}
