package ElDelUber;

public class CustomException extends Exception {
    private static final long serialVersionUID = 1L; // Para evitar warning

    public CustomException(String message) {
        super(message);
    }
}