package exceptions;

public class RegexSyntaxException extends RuntimeException {

    private final String errorType;
    private final int position;

    public RegexSyntaxException(String message, String errorType, int position) {
        super(message);
        this.errorType = errorType;
        this.position = position;
    }

    public String getErrorType() {
        return errorType;
    }

    public int getPosition() {
        return position;
    }
}
