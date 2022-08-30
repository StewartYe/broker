package vip.bitcove.nexus.core.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.HashMap;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Accessors(chain = true)
public class CoreScanedInfo {
    private long scaned_height;
    private long chain_height;

    public HashMap<String, Long> toMap() {
        var map = new HashMap<String, Long>();
        map.put("scaned_height", scaned_height);
        map.put("chain_height", chain_height);
        map.put("diff", chain_height - scaned_height);
        return map;
    }

}