package vip.bitcove.nexus.web.data.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author: yehuan
 * @create: 2020-09-25 16:11
 */
@ApiModel("app版本信息")
@Data
@Accessors(chain = true)
public class AppVersionVO {

    @ApiModelProperty("版本安装地址(http链接)")
    private String downloadUrl;

    @ApiModelProperty("最新版本编号")
    private Integer currentVersionNumber;

    @ApiModelProperty("最新版本名称")
    private String currentVersionName;


    @ApiModelProperty("最小兼容版本编号")
    private Integer minCompatibleVersionNumber;

    @ApiModelProperty("最小兼容版本名称")
    private String minCompatibleVersionName;


    @ApiModelProperty("版本描述(中文)")
    private String versionDescCh;

    @ApiModelProperty("版本描述(英文)")
    private String versionDescEn;

}
