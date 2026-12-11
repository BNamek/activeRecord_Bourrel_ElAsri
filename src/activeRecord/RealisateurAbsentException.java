package activeRecord;

public class RealisateurAbsentException extends Exception {
    public RealisateurAbsentException() {
        super("Le réalisateur doit être enregistré avant le film");
    }
}