# ALPHABYTE – Undo / Redo Simulator

A Java-based Text Editor and Undo/Redo Simulator built using JavaFX, demonstrating the **Command Design Pattern**, **Generic Stack Data Structure**, and **LIFO (Last In, First Out)** principle.

## Overview

ALPHABYTE is a desktop-based text editor application that demonstrates how undo and redo functionality works internally in text-editing software.

The application allows users to perform three fundamental text-editing operations:

- Insert
- Delete
- Replace

Every editing operation is stored as a command object. Two custom stacks maintain the operation history, allowing users to undo previous changes and redo operations that have been undone.

The application also provides a graphical visualization of both stacks and an interactive timeline to help users understand how editing history changes over time.

## Features

### 1. Text Editing Operations

- **Insert:** Insert new text at a specified position.
- **Delete:** Remove a specified number of characters from a given position.
- **Replace:** Replace existing text with new text.
- **Undo:** Reverse the most recently executed operation.
- **Redo:** Reapply the most recently undone operation.

### 2. Custom Generic Stack

The project implements its own generic stack using a dynamically resizing array.

Features include:

- Push
- Pop
- Peek
- isEmpty
- isFull
- Size
- Clear
- Display
- Automatic capacity expansion

The stack automatically doubles its capacity when it becomes full.

### 3. Undo and Redo Visualization

The application displays two separate stacks:

- **Undo Stack:** Contains commands that have been executed and can be undone.
- **Redo Stack:** Contains commands that have been undone and can be executed again.

The most recent command appears at the top of each stack.

### 4. Interactive Timeline

An interactive timeline displays the editing history.

Users can click on previous timeline positions to navigate directly to a particular editing state.

### 5. Document Statistics

The application displays:

- Character count
- Word count
- Line count
- Selected character count
- Last performed action

### 6. Additional Features

- Keyboard shortcuts.
- Text selection support.
- Manual position and length input.
- Command timestamps.
- Success and error notifications.
- Dynamic stack visualization.
- Custom JavaFX interface with a green-themed design.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java | Core programming language |
| JavaFX | Graphical User Interface |
| Object-Oriented Programming | Application architecture |
| Generic Programming | Implementation of a reusable stack |
| Arrays | Internal stack storage |
| Command Design Pattern | Implementation of undo and redo |
| Java Time API | Recording command timestamps |

## Project Architecture

The project is divided into backend and frontend components.

### Backend

The backend contains the main application logic and data structures.

| Class | Responsibility |
|---|---|
| CustomStack<T> | Implements a dynamically resizing generic stack. |
| EditorCommand | Abstract parent class for editing commands. |
| InsertCommand | Executes and reverses text insertion. |
| DeleteCommand | Executes and reverses text deletion. |
| ReplaceCommand | Executes and reverses text replacement. |
| TextEditor | Maintains document text and manages undo/redo operations. |

### Frontend

| Class | Responsibility |
|---|---|
| Frontend | Implements the JavaFX graphical interface and connects user interactions to the backend. |

The frontend includes the document editor, operation buttons, undo and redo stack visualizations, editing timeline, status messages, and document statistics.

## Design Patterns Used

### Command Design Pattern

The project implements the Command Design Pattern.

The Command Pattern encapsulates each editing operation inside a separate command object.

The abstract `EditorCommand` class defines two essential methods:

- `execute()` – Performs the operation.
- `undo()` – Reverses the operation.

The following classes extend `EditorCommand`:

- `InsertCommand`
- `DeleteCommand`
- `ReplaceCommand`

Each command stores the information required to perform and reverse its corresponding operation.

For example:

- InsertCommand stores the inserted text and its position.
- DeleteCommand stores the deleted text and its position.
- ReplaceCommand stores both the original and replacement text.

This approach separates editing operations from the undo/redo management logic.

## How Undo and Redo Work

The application uses two stacks to maintain editing history.

### Undo Operation

1. Check whether the undo stack is empty.
2. Pop the most recent command from the undo stack.
3. Call its `undo()` method.
4. Push the command onto the redo stack.

### Redo Operation

1. Check whether the redo stack is empty.
2. Pop the most recent command from the redo stack.
3. Call its `execute()` method.
4. Push the command back onto the undo stack.

### New Operation

Whenever a new editing operation is performed:

1. Execute the command.
2. Push it onto the undo stack.
3. Clear the redo stack.

Clearing the redo stack ensures that previously undone operations cannot be reapplied after a new operation changes the document history.

### Example

Suppose the initial document is:

`Hello`

The following operations are performed:

| Operation | Document |
|---|---|
| Initial State | Hello |
| Insert " World" | Hello World |
| Replace "World" with "Java" | Hello Java |
| Delete "Hello " | Java |
| Undo | Hello Java |
| Undo | Hello World |
| Redo | Hello Java |

This demonstrates how the two stacks maintain editing history.

## Stack Data Structure

The project uses the LIFO principle:

**Last In, First Out**

The most recently added command is always the first command removed.

The custom stack uses:

- An `Object[]` array for storing elements.
- A `top_of_stack` variable to track the top element.
- Dynamic resizing when the stack becomes full.

The initial capacity is provided through the constructor.

When the stack reaches its maximum capacity, its size is doubled automatically.

### Time Complexity

| Operation | Time Complexity |
|---|---|
| Push | O(1) amortized |
| Pop | O(1) |
| Peek | O(1) |
| isEmpty | O(1) |
| isFull | O(1) |
| Size | O(1) |
| Clear | O(n) |
| Increase Capacity | O(n) |

## Keyboard Shortcuts

| Shortcut | Action |
|---|---|
| Ctrl + Z | Undo |
| Ctrl + Y | Redo |
| Ctrl + Enter | Insert |

## How to Use

### Insert Text

1. Click inside the document area.
2. Type the desired text.
3. Click the **Insert** button.
4. The operation is saved in the undo stack.

Alternatively, use Ctrl + Enter.

### Delete Text

There are two ways to delete text:

**Method 1: Text Selection**

1. Select the text you want to delete.
2. Click the Delete button.

**Method 2: Manual Position and Length**

1. Enter the starting position.
2. Enter the number of characters to delete.
3. Click Delete.

### Replace Text

1. Select the text you want to replace.
2. Type the replacement text over the selection.
3. Click Replace.

### Undo

Click the Undo button or press Ctrl + Z to reverse the most recent operation.

### Redo

Click the Redo button or press Ctrl + Y to reapply an undone operation.

### View Editing History

The Undo Stack and Redo Stack display the stored commands.

The timeline at the bottom allows users to navigate between previous editing states.

## Installation and Execution

### Prerequisites

- Java Development Kit (JDK)
- JavaFX SDK
- An IDE such as IntelliJ IDEA, Eclipse, or NetBeans

### Setup

1. Clone or download this repository.
2. Open the project in your preferred Java IDE.
3. Configure the JDK.
4. Configure JavaFX libraries in your project.
5. Ensure all backend classes and the frontend class are included in the same project.
6. Run the `Frontend` class.

The application launches through:

```java
public static void main(String[] args) {
    launch(args);
}
```

### Running with JavaFX

If JavaFX is not configured as part of your project, configure the JavaFX SDK as a library and provide the appropriate VM options.

Example:

```bash
--module-path "PATH_TO_FX/lib" --add-modules javafx.controls
```

## Learning Objectives

This project demonstrates practical applications of:

- Object-Oriented Programming.
- Abstraction and Inheritance.
- Polymorphism.
- Generic Classes.
- Stack Data Structures.
- Dynamic Array Resizing.
- LIFO Operations.
- Command Design Pattern.
- JavaFX GUI Development.
- Exception Handling.
- Time Complexity Analysis.

## Future Improvements

Possible future enhancements include:

- File opening and saving functionality.
- Multiple document support.
- Persistent editing history.
- Additional text formatting features.
- More advanced editing operations.
- Customizable themes.

## Author

**Muhammad Hasan Raza** – Project Author  
**Anum Imran** – Contributor

**ALPHABYTE**

A Java-based academic project demonstrating the implementation of undo and redo functionality using stacks and the Command Design Pattern.

---

*Built with Java and JavaFX.*
