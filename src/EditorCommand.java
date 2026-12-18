import java.time.LocalDateTime;

public abstract class EditorCommand {

    private final LocalDateTime timestamp;

    protected EditorCommand() {
        this.timestamp = LocalDateTime.now();
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public abstract void execute();

    public abstract void undo();
}