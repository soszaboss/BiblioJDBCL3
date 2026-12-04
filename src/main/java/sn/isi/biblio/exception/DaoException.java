package sn.isi.biblio.exception;

/**
 * Exception technique non vérifiée encapsulant les erreurs SQL / JDBC de la couche DAO.
 */
public class DaoException extends RuntimeException {

    public DaoException(String message) {
        super(message);
    }

    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }
}
