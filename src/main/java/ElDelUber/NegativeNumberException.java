package ElDelUber;

public class NegativeNumberException extends Exception {
    private static final long serialVersionUID = 1L; // Para evitar warning

    public NegativeNumberException(String message) {
        super(message);
    }
}