public class ReplaceCommand extends EditorCommand {

    protected TextEditor editor;
    protected int position;
    protected int length;
    protected String newText;
    protected String oldText;

    public ReplaceCommand(
            TextEditor editor,
            int position,
            int length,
            String newText
    ) {

        if (editor == null || newText == null) {
            throw new IllegalArgumentException(
                    "Arguments cannot be null."
            );
        }

        if (position < 0 ||
                position > editor.getText().length()) {

            throw new IndexOutOfBoundsException(
                    "Invalid replacement position."
            );
        }

        if (length < 0 ||
                length > editor.getText().length() - position) {

            throw new IndexOutOfBoundsException(
                    "Invalid replacement length."
            );
        }

        this.editor = editor;
        this.position = position;
        this.length = length;
        this.newText = newText;
        this.oldText = "";
    }

    @Override
    public void execute() {

        String text = editor.getText();

        oldText = text.substring(
                position,
                position + length
        );

        text = text.substring(0, position)
                + newText
                + text.substring(position + length);

        editor.setText(text);
    }

    @Override
    public void undo() {

        String text = editor.getText();

        text = text.substring(0, position)
                + oldText
                + text.substring(position + newText.length());

        editor.setText(text);
    }
}