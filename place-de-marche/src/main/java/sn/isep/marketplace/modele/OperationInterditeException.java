package sn.isep.marketplace.modele;

/** Levée quand on tente une action interdite dans l'état actuel (ex. valider une boutique déjà validée). */
public class OperationInterditeException extends RuntimeException {
    public OperationInterditeException(String message) {
        super(message);
    }
}