package vip.bitcove.nexus.core.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
public class CodeFormattedException extends RuntimeException {

    private static final long serialVersionUID = -3320159863324656211L;

    private ErrorMsg errorMsg;
    private List<String> params;

    public CodeFormattedException() {

    }

    public CodeFormattedException(ErrorMsg errorMsg) {
        this(errorMsg, null);
    }

    public CodeFormattedException(ErrorMsg errorMsg, List<String> params) {
        super(errorMsg.name());
        this.errorMsg = errorMsg;
        this.params = params;
    }
}
