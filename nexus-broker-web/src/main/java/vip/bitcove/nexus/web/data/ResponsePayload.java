package vip.bitcove.nexus.web.data;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@ApiModel("http响应结果")
public class ResponsePayload<T> {

    @ApiModelProperty(value = "响应码", notes = "200成功，非200失败")
    int code;

    @ApiModelProperty(value = "错误信息", notes = "失败时不为空")
    String error;

    @ApiModelProperty("数据")
    T data;

    public static <T> ResponsePayload<T> ok(T data) {
        return new ResponsePayload<T>().setCode(200).setData(data);
    }

    public static <T> ResponsePayload<T> fail(String msg, int code) {
        return new ResponsePayload<T>().setCode(code).setError(msg);
    }
}
