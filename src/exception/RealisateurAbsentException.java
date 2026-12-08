package exception;

public class RealisateurAbsentException extends Exception{

    public RealisateurAbsentException() {
        super("Le réalisateur est absent");
    }
}
