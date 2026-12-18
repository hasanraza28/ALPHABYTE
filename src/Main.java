import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter your text: ");
        String inputText = scanner.nextLine();

        TextEditor editor = new TextEditor(inputText);

        System.out.println(
                "Original: " + editor.getText()
        );

        // INSERT
        System.out.print("Enter insertion position: ");
        int insertPosition = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter text to insert: ");
        String insertedText = scanner.nextLine();

        editor.insert(insertPosition, insertedText);

        System.out.println(
                "After Insert: " + editor.getText()
        );

        // UNDO INSERT
        editor.undo();

        System.out.println(
                "Undo Insert: " + editor.getText()
        );

        // REDO INSERT
        editor.redo();

        System.out.println(
                "Redo Insert: " + editor.getText()
        );

        // DELETE
        System.out.print("Enter deletion position: ");
        int deletePosition = scanner.nextInt();

        System.out.print("Enter deletion length: ");
        int deleteLength = scanner.nextInt();

        editor.delete(deletePosition, deleteLength);

        System.out.println(
                "After Delete: " + editor.getText()
        );

        // UNDO DELETE
        editor.undo();

        System.out.println(
                "Undo Delete: " + editor.getText()
        );

        // REDO DELETE
        editor.redo();

        System.out.println(
                "Redo Delete: " + editor.getText()
        );

        // REPLACE
        System.out.print("Enter replacement position: ");
        int replacePosition = scanner.nextInt();

        System.out.print("Enter replacement length: ");
        int replaceLength = scanner.nextInt();

        scanner.nextLine();

        System.out.print("Enter new text: ");
        String newText = scanner.nextLine();

        editor.replace(
                replacePosition,
                replaceLength,
                newText
        );

        System.out.println(
                "After Replace: " + editor.getText()
        );

        // UNDO REPLACE
        editor.undo();

        System.out.println(
                "Undo Replace: " + editor.getText()
        );

        // REDO REPLACE
        editor.redo();

        System.out.println(
                "Redo Replace: " + editor.getText()
        );

        scanner.close();
    }
}