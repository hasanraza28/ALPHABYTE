public class InsertCommand extends EditorCommand {

    protected TextEditor editor;
    protected int position;
    protected String insertedText;

    public InsertCommand(
            TextEditor editor,
            int position,
            String insertedText
    ) {

        if (editor == null || insertedText == null) {
            throw new IllegalArgumentException(
                    "Arguments cannot be null."
            );
        }

        if (position < 0 ||
                position > editor.getText().length()) {

            throw new IndexOutOfBoundsException(
                    "Invalid insertion position."
            );
        }

        this.editor = editor;
        this.position = position;
        this.insertedText = insertedText;
    }

    @Override
    public void execute() {

        String text = editor.getText();

        text = text.substring(0, position)
                + insertedText
                + text.substring(position);

        editor.setText(text);
    }

    @Override
    public void undo() {

        String text = editor.getText();

        text = text.substring(0, position)
                + text.substring(
                position + insertedText.length()
        );

        editor.setText(text);
    }
}