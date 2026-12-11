package cl.duoc.andescamp.exception;

/** Se incumple una regla de negocio de AndesCamp. */
public class ReglaNegocioException extends Exception {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
