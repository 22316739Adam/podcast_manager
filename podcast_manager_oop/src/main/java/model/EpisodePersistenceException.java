package model;

public class EpisodePersistenceException extends Exception {
    public EpisodePersistenceException(String message) {
        super(message);
    }

    public EpisodePersistenceException(Throwable cause) {
        super("An error occured reading/writing to the episode file", cause);
    }
}
