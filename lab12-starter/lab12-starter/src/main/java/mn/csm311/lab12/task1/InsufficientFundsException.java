package mn.csm311.lab12.task1;
 
/**
 * Дансны үлдэгдэл хүрэлцэхгүй үед шидэгдэх exception.
 * RuntimeException-аас удамшина — checked exception шаардахгүй.
 */
public class InsufficientFundsException extends RuntimeException {
 
    private static final long serialVersionUID = 1L;
 
    public InsufficientFundsException(String message) {
        super(message);
    }
 
    public InsufficientFundsException(String message, Throwable cause) {
        super(message, cause);
    }
}
 