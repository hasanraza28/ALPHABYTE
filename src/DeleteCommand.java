public class DeleteCommand extends EditorCommand {

    protected TextEditor editor;
    protected int position;
    protected int length;
    protected String deletedText;

    public DeleteCommand(
            TextEditor editor,
            int position,
            int length
    ) {

        if (editor == null) {
            throw new IllegalArgumentException(
                    "Editor cannot be null."
            );
        }

        if (position < 0 ||
                position > editor.getText().length()) {

            throw new IndexOutOfBoundsException(
                    "Invalid deletion position."
            );
        }

        if (length < 0 ||
                length > editor.getText().length() - position) {

            throw new IndexOutOfBoundsException(
                    "Invalid deletion length."
            );
        }

        this.editor = editor;
        this.position = position;
        this.length = length;
        this.deletedText = "";
    }

    @Override
    public void execute() {

        String text = editor.getText();

        deletedText = text.substring(
                position,
                position + length
        );

        text = text.substring(0, position)
                + text.substring(position + length);

        editor.setText(text);
    }

    @Override
    public void undo() {

        String text = editor.getText();

        text = text.substring(0, position)
                + deletedText
                + text.substring(position);

        editor.setText(text);
    }
}
