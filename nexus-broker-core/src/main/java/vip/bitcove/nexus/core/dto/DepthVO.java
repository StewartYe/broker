package vip.bitcove.nexus.core.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@Data
@Accessors(chain = true)
public class DepthVO {
    int depth =32;
    List<String[]> asks = new ArrayList<>();
    List<String[]> bids = new ArrayList<>();
    String symbol;

    public static DepthVO  from(Depth depth, Symbol symbol) {
        DepthVO vo = new DepthVO();
        vo.setSymbol(symbol.toString())
                .setDepth(depth.getDepth())
                .setAsks(depth.getAsks())
                .setBids(depth.getBids());
        return vo;
    }

    public static DepthVO defaultVo(Symbol symbol) {
        return new DepthVO().setSymbol(symbol.name());
    }
}
