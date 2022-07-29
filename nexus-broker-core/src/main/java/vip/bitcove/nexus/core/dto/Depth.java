package vip.bitcove.nexus.core.dto;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
public class Depth {

    int depth;

    List<String[]> asks;

    List<String[]> bids;

    Long[] symbol;

    public String key() {
        return String.format("%d_%d", symbol[0], symbol[1]);
    }
}