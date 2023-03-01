package vip.bitcove.nexus.web.data.po;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel("签名结果")
@Data
public class SignPO {

    @ApiModelProperty(value = "nonce", example = "129304")
    public String nonce;

    @ApiModelProperty(value = "base64(signature), signature=sr25519(nonce:bigendian_bytes)")
    public String signature;

    @ApiModelProperty(value = "base58公钥")
    public String pubkey;

    @ApiModelProperty(value = "邀请人地址")
    public String inviter;

    public String wallet = "substrate";
}
