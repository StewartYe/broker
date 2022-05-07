package vip.bitcove.nexus.component.clearinghandlers;

import vip.bitcove.nexus.core.dto.ClearingResult;
import vip.bitcove.nexus.core.dto.Symbol;

import java.util.List;

public abstract class ClearingResultHandler implements Comparable<ClearingResultHandler> {
    public abstract int order();
    public abstract void handle(List<ClearingResult> crs, Symbol symbol);

    @Override
    public int compareTo(ClearingResultHandler o) {
        if( order() < o.order()){
            return -1;
        }else if( order() > o.order()){
            return 1;
        }else {
            return 0;
        }
    }
}
