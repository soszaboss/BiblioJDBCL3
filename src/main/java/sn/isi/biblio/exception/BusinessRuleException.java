package sn.isi.biblio.exception;

/**
 * Exception métier non vérifiée levée lorsqu'une règle de gestion est violée
 * (ex: stock insuffisant, limite de 3 emprunts, emprunt en retard, suppression refusée).
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
