package vip.bitcove.nexus.core.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import vip.bitcove.nexus.core.exception.ErrorMsg;

@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
public class CodeFormattedException extends RuntimeException {

    private static final long serialVersionUID = -3320159863324656211L;

    private ErrorMsg errorMsg;

    public CodeFormattedException() {

    }

    public CodeFormattedException(ErrorMsg errorMsg) {
        super(errorMsg.name());
        this.errorMsg = errorMsg;
    }
}
