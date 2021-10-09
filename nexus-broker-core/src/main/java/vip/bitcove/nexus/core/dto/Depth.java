package vip.bitcove.nexus.core.dto;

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
}
