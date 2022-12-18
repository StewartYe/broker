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
@Table(name = "t_currency")
public class Currency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "f_id")
    private Integer id;

    @Column(name = "f_name")
    private String name;

    @Column(name = "f_display_name")
    private String displayName;

    @Column(name = "f_full_name")
    private String fullName;

    @Column(name = "f_contract_type")
    private String contractType;

    @Column(name = "f_contract_decimals")
    private Integer contractDecimals;

    @Column(name = "f_contract")
    private String contract;

    @Column(name = "f_logo")
    private String logo;
}
