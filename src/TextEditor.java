public class TextEditor {

    protected String text;

    CustomStack<EditorCommand> undoStack;
    CustomStack<EditorCommand> redoStack;

    public TextEditor(String text) {

        if (text == null) {
            throw new IllegalArgumentException(
                    "Text cannot be null."
            );
        }

        this.text = text;

        undoStack = new CustomStack<>(10);
        redoStack = new CustomStack<>(10);
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    // Execute command and store it in undo stack
    public void executeCommand(EditorCommand command) {

        if (command == null) {
            throw new IllegalArgumentException(
                    "Command cannot be null."
            );
        }

        command.execute();

        undoStack.push(command);

        // New operation clears redo history
        redoStack.clear();
    }

    // Undo operation
    public void undo() {

        if (undoStack.isEmpty()) {
            System.out.println("Nothing to undo.");
            return;
        }

        EditorCommand command = undoStack.pop();

        command.undo();

        redoStack.push(command);
    }

    // Redo operation
    public void redo() {

        if (redoStack.isEmpty()) {
            System.out.println("Nothing to redo.");
            return;
        }

        EditorCommand command = redoStack.pop();

        command.execute();

        undoStack.push(command);
    }

    // Insert operation
    public void insert(int position, String text) {

        EditorCommand command =
                new InsertCommand(this, position, text);

        executeCommand(command);
    }

    // Delete operation
    public void delete(int position, int length) {

        EditorCommand command =
                new DeleteCommand(this, position, length);

        executeCommand(command);
    }

    // Replace operation
    public void replace(
            int position,
            int length,
            String newText
    ) {

        EditorCommand command =
                new ReplaceCommand(
                        this,
                        position,
                        length,
                        newText
                );

        executeCommand(command);
    }
}