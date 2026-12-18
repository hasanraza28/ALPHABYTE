import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.TextAlignment;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.time.format.DateTimeFormatter;

public class Frontend extends Application {

    private final TextEditor editor = new TextEditor("");

    private TextArea documentArea;
    private Label pendingLabel;
    private int caretAfter = -1;
    private TextField positionField, lengthField;
    private Button undoButton, redoButton;
    private ListView<String> undoList, redoList;
    private Label undoTitle, redoTitle;
    private Label docCountLabel, charsLabel, wordsLabel, linesLabel;
    private Label selectionLabel, lastActionLabel, statusLabel;
    private Circle statusDot;
    private HBox statusBox;
    private HBox timelineBox;
    private PauseTransition statusTimer;
    private Label toast;
    private PauseTransition toastAnimation;
    private String lastAction = "None";
    private boolean refreshing = false;
    // True when the user is supplying Position/Length manually rather than using a document selection.
    private boolean manualRangeMode = false;

    private static final double STACK_ROW_HEIGHT = 68;

    // =====================================================
    // THEME  (one colour: indigo, in light / medium / deep shades)
    // =====================================================
    private static final String PRIMARY = "#2E9C77";        // main theme colour
    private static final String PRIMARY_DEEP = "#1F7A5C";   // deeper shade (hover text, delete)
    private static final String PRIMARY_LIGHT = "#52B894";  // lighter shade (redo, replace)
    private static final String PRIMARY_SOFT = "#DDF1E8";   // soft tint for chips / highlights
    private static final String PRIMARY_FAINT = "#F0F8F4";  // faintest tint for hovers
    private static final String LINE_COLOR = "#BFE0D0";     // borders and divider lines

    private static final String BG_COLOR = "#E4F2EB";
    private static final String PANEL_COLOR = "#FFFFFF";
    private static final String EDITOR_COLOR = "#FFFFFF";
    private static final String FIELD_COLOR = "#FFFFFF";
    private static final String TEXT_COLOR = "#1E3A30";
    private static final String EDITOR_TEXT = "#1E3A30";
    private static final String MUTED_TEXT = "#5F7F72";

    // Command colours are three shades of the same theme colour.
    private static final String INSERT_COLOR = PRIMARY;
    private static final String DELETE_COLOR = PRIMARY_DEEP;
    private static final String REPLACE_COLOR = "#45AB87";
    private static final String UNDO_COLOR = PRIMARY;
    private static final String REDO_COLOR = PRIMARY_LIGHT;

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("hh:mm:ss a");

    // ICONS
    private static final String ICON_PLUS =
            "M7 0 H9 V7 H16 V9 H9 V16 H7 V9 H0 V7 H7 Z";

    private static final String ICON_TRASH =
            "M5 0 H11 V2 H15 V4 H1 V2 H5 Z M2.5 5 H13.5 L12.5 16 H3.5 Z";

    private static final String ICON_SWAP =
            "M0 2 H10 V0 L16 3.5 L10 7 V5 H0 Z M16 10 H6 V8 L0 11.5 L6 15 V13 H16 Z";

    private static final String ICON_UNDO =
            "M6 1 L2 5 L6 9 M2 5 H10 A4 4 0 0 1 10 13 H5";

    private static final String ICON_REDO =
            "M10 1 L14 5 L10 9 M14 5 H6 A4 4 0 0 0 6 13 H11";

    private static final String ICON_DOC =
            "M2 0 H9 L13 4 V16 H2 Z M9 0 V4 H13 M5 8 H10 M5 11 H10";

    // CSS
    private static final String STYLE_SHEET = buildStyleSheet();

    private static String solidButtonCss(
            String cls, String top, String bottom,
            String hoverTop, String hoverBottom, String shadow
    ) {
        return "." + cls + " { -fx-background-color: linear-gradient(to bottom, " + top + ", " + bottom + ");"
                + " -fx-effect: dropshadow(gaussian, " + shadow + ", 10, 0.1, 0, 4); }\n"
                + "." + cls + ":hover { -fx-background-color: linear-gradient(to bottom, " + hoverTop + ", " + hoverBottom + ");"
                + " -fx-effect: dropshadow(gaussian, " + shadow + ", 20, 0.25, 0, 8); }\n"
                + "." + cls + ":pressed { -fx-background-color: " + bottom + ";"
                + " -fx-effect: dropshadow(gaussian, " + shadow + ", 4, 0.1, 0, 1); }\n";
    }

    private static String buildStyleSheet() {

        StringBuilder css = new StringBuilder();

        // Scroll bars
        css.append(".scroll-bar { -fx-background-color: transparent; }\n");
        css.append(".scroll-bar .track { -fx-background-color: transparent; }\n");
        css.append(".scroll-bar .thumb { -fx-background-color: " + PRIMARY_LIGHT + "; -fx-background-radius: 6; -fx-background-insets: 2; -fx-opacity: 0.55; }\n");
        css.append(".scroll-bar .thumb:hover { -fx-background-color: " + PRIMARY + "; -fx-opacity: 1; }\n");
        css.append(".scroll-bar > .increment-button, .scroll-bar > .decrement-button { -fx-padding: 0; -fx-background-color: transparent; }\n");
        css.append(".scroll-bar > .increment-button > .increment-arrow, .scroll-bar > .decrement-button > .decrement-arrow { -fx-padding: 0; -fx-shape: \" \"; }\n");

        // Cards
        css.append(".card { -fx-background-color: " + PANEL_COLOR + "; -fx-background-radius: 18;"
                + " -fx-border-color: #D3EBDF; -fx-border-radius: 18; -fx-border-width: 1;"
                + " -fx-effect: dropshadow(gaussian, rgba(46,156,119,0.16), 16, 0, 0, 5); }\n");
        css.append(".card:hover { -fx-border-color: " + LINE_COLOR + ";"
                + " -fx-effect: dropshadow(gaussian, rgba(46,156,119,0.30), 24, 0, 0, 8); }\n");

        // Text fields
        css.append(".input-field { -fx-background-color: " + FIELD_COLOR + "; -fx-background-insets: 0; -fx-background-radius: 10;"
                + " -fx-border-color: " + LINE_COLOR + "; -fx-border-width: 1.5; -fx-border-radius: 10;"
                + " -fx-text-fill: " + TEXT_COLOR + "; -fx-prompt-text-fill: " + MUTED_TEXT + ";"
                + " -fx-font-size: 14px; -fx-padding: 9 10 9 10;"
                + " -fx-highlight-fill: " + PRIMARY + "; -fx-highlight-text-fill: white;"
                + " -fx-faint-focus-color: transparent; -fx-focus-color: transparent; }\n");
        css.append(".input-field:hover { -fx-border-color: " + PRIMARY_LIGHT + "; }\n");
        css.append(".input-field:focused { -fx-background-color: " + FIELD_COLOR + "; -fx-background-insets: 0;"
                + " -fx-border-color: " + PRIMARY + ";"
                + " -fx-effect: dropshadow(gaussian, rgba(46,156,119,0.50), 10, 0.25, 0, 0); }\n");

        // Action buttons
        css.append(".action-button { -fx-font-family: 'Segoe UI'; -fx-font-weight: bold; -fx-font-size: 14px;"
                + " -fx-text-fill: white; -fx-background-radius: 12; -fx-background-insets: 0;"
                + " -fx-border-radius: 12; -fx-border-width: 0; -fx-padding: 10 14 10 14; -fx-cursor: hand;"
                + " -fx-faint-focus-color: transparent; -fx-focus-color: transparent; }\n");
        css.append(solidButtonCss("btn-insert", "#3DAA85", "#2E9C77", "#4BB892", "#38A47F", "rgba(31,122,92,0.45)"));
        css.append(solidButtonCss("btn-delete", "#2A8E6C", "#1F7A5C", "#359E7A", "#27876A", "rgba(20,95,70,0.45)"));
        css.append(solidButtonCss("btn-replace", "#5CBD99", "#47AE89", "#6DC9A7", "#55B792", "rgba(40,130,100,0.40)"));

        css.append(".btn-tonal { -fx-background-color: " + PRIMARY_SOFT + "; -fx-text-fill: " + PRIMARY_DEEP + ";"
                + " -fx-border-color: " + PRIMARY_LIGHT + "; -fx-border-width: 1.5;"
                + " -fx-effect: dropshadow(gaussian, rgba(46,156,119,0.20), 8, 0, 0, 3); }\n");
        css.append(".btn-tonal:hover { -fx-background-color: linear-gradient(to bottom, " + PRIMARY_LIGHT + ", " + PRIMARY + ");"
                + " -fx-text-fill: white; -fx-border-color: " + PRIMARY + ";"
                + " -fx-effect: dropshadow(gaussian, rgba(31,122,92,0.45), 18, 0.2, 0, 7); }\n");
        css.append(".btn-tonal:pressed { -fx-background-color: " + PRIMARY + "; -fx-text-fill: white;"
                + " -fx-effect: dropshadow(gaussian, rgba(31,122,92,0.45), 4, 0, 0, 1); }\n");
        css.append(".action-button:disabled { -fx-opacity: 0.42; -fx-effect: none; -fx-cursor: default; }\n");

        // Document editor
        css.append(".doc-area { -fx-background-color: transparent; -fx-background-insets: 0; -fx-background-radius: 0;"
                + " -fx-faint-focus-color: transparent; -fx-focus-color: transparent;"
                + " -fx-control-inner-background: " + EDITOR_COLOR + "; }\n");
        css.append(".doc-area:focused { -fx-background-color: transparent; -fx-background-insets: 0;"
                + " -fx-faint-focus-color: transparent; -fx-focus-color: transparent; }\n");
        css.append(".doc-area .scroll-pane { -fx-background-color: transparent; -fx-background-insets: 0; -fx-padding: 0; }\n");
        css.append(".doc-area .viewport { -fx-background-color: " + EDITOR_COLOR + "; }\n");
        css.append(".doc-area .content { -fx-background-color: " + EDITOR_COLOR + "; -fx-background-insets: 0; -fx-background-radius: 0; }\n");

        // Stack lists
        css.append(".stack-list { -fx-background-color: transparent; -fx-background-insets: 0; -fx-padding: 0;"
                + " -fx-faint-focus-color: transparent; -fx-focus-color: transparent; }\n");
        css.append(".stack-list:focused { -fx-background-color: transparent; -fx-background-insets: 0; }\n");
        css.append(".stack-cell, .stack-cell:odd, .stack-cell:even, .stack-cell:filled:selected,"
                + " .stack-cell:filled:selected:focused { -fx-background-color: transparent; -fx-text-fill: " + TEXT_COLOR + "; }\n");
        css.append(".stack-cell:filled:hover { -fx-background-color: " + PRIMARY_FAINT + "; }\n");
        css.append(".stack-cell.top-cell, .stack-cell.top-cell:odd, .stack-cell.top-cell:even,"
                + " .stack-cell.top-cell:filled:selected { -fx-background-color: " + PRIMARY_SOFT + "; }\n");
        css.append(".stack-cell.top-cell:filled:hover { -fx-background-color: #C8E7D8; }\n");

        // Tooltips
        css.append(".tooltip { -fx-background-color: " + PRIMARY_DEEP + "; -fx-text-fill: white; -fx-background-radius: 8;"
                + " -fx-font-size: 12px; -fx-padding: 6 10 6 10; }\n");

        return css.toString();
    }

    // =====================================================
    // START
    // =====================================================

    @Override
    public void start(Stage stage) {

        StackPane header = buildHeader();
        VBox controls = buildControls();

        VBox top = new VBox(12, header, controls);
        top.setPadding(new Insets(14, 16, 6, 16));

        HBox center = buildCenter();
        BorderPane.setMargin(center, new Insets(6, 16, 12, 16));

        VBox bottom = new VBox(buildTimeline(), buildStatusBar());

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(center);
        root.setBottom(bottom);

        // Floating message that slides up from the bottom
        toast = new Label();
        toast.setVisible(false);
        toast.setMouseTransparent(true);
        toast.setWrapText(true);
        toast.setMaxWidth(560);

        StackPane sceneRoot = new StackPane(root, toast);
        StackPane.setAlignment(toast, Pos.BOTTOM_CENTER);
        StackPane.setMargin(toast, new Insets(0, 0, 118, 0));

        sceneRoot.setStyle(
                "-fx-base: " + PANEL_COLOR + ";" +
                        "-fx-font-family: 'Segoe UI';" +
                        "-fx-control-inner-background: " + FIELD_COLOR + ";" +
                        "-fx-control-inner-background-alt: " + PANEL_COLOR + ";" +
                        "-fx-accent: " + PRIMARY + ";" +
                        "-fx-focus-color: " + PRIMARY + ";" +
                        "-fx-faint-focus-color: transparent;" +
                        "-fx-background-color: linear-gradient(to bottom, " + BG_COLOR + ", #F2F9F5);"
        );

        Rectangle2D screen = Screen.getPrimary().getVisualBounds();

        double width = Math.min(1050, screen.getWidth() * 0.94);
        double height = Math.min(760, screen.getHeight() * 0.92);

        Scene scene = new Scene(sceneRoot, width, height);

        loadStyles(scene);

        stage.setX(screen.getMinX() + (screen.getWidth() - width) / 2);
        stage.setY(screen.getMinY() + (screen.getHeight() - height) / 2);

        stage.setMinWidth(Math.min(940, screen.getWidth() * 0.92));
        stage.setMinHeight(Math.min(600, screen.getHeight() * 0.80));

        addShortcuts(scene);

        stage.setTitle(" Text Editor - Undo / Redo Simulator");
        stage.setScene(scene);

        stage.show();

        refresh();
    }

    private void loadStyles(Scene scene) {
        try {
            File css = File.createTempFile("text-editor-", ".css");
            css.deleteOnExit();

            Files.write(
                    css.toPath(),
                    STYLE_SHEET.getBytes(StandardCharsets.UTF_8)
            );

            scene.getStylesheets().add(css.toURI().toString());

        } catch (IOException e) {
            System.out.println("Could not load styles: " + e.getMessage());
        }
    }

    // =====================================================
    // HEADER
    // =====================================================

    private StackPane buildHeader() {

        StackPane badge = new StackPane(buildLogo());

        badge.setPrefSize(48, 48);
        badge.setMinSize(48, 48);
        badge.setMaxSize(48, 48);

        badge.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 14;" +
                        "-fx-effect: dropshadow(gaussian, rgba(15,70,50,0.35), 10, 0, 0, 3);"
        );

        Label title = new Label("ALPHABYTE");

        title.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 27px;" +
                        "-fx-font-weight: bold;"
        );

        Label subtitle = new Label("Undo / Redo Simulator");

        subtitle.setStyle(
                "-fx-text-fill: rgba(255,255,255,0.85);" +
                        "-fx-font-size: 12px;"
        );

        VBox texts = new VBox(1, title, subtitle);
        texts.setAlignment(Pos.CENTER_LEFT);

        Region grow = new Region();
        HBox.setHgrow(grow, Priority.ALWAYS);

        Label chip = new Label("STACK  \u2022  LIFO");

        chip.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-color: rgba(255,255,255,0.18);" +
                        "-fx-border-color: rgba(255,255,255,0.45);" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-radius: 14;" +
                        "-fx-padding: 5 14 5 14;"
        );

        HBox content = new HBox(14, badge, texts, grow, chip);

        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(10, 20, 10, 16));

        // Soft decorative circles behind the title (static)
        Circle bubbleOne = new Circle(78, Color.rgb(255, 255, 255, 0.10));
        Circle bubbleTwo = new Circle(44, Color.rgb(255, 255, 255, 0.10));

        bubbleOne.setManaged(false);
        bubbleTwo.setManaged(false);
        bubbleOne.setMouseTransparent(true);
        bubbleTwo.setMouseTransparent(true);

        StackPane header = new StackPane(bubbleOne, bubbleTwo, content);

        bubbleOne.layoutXProperty().bind(header.widthProperty().multiply(0.80));
        bubbleOne.setLayoutY(10);
        bubbleTwo.layoutXProperty().bind(header.widthProperty().multiply(0.55));
        bubbleTwo.setLayoutY(70);

        header.setStyle(
                "-fx-background-color: linear-gradient(to right, #278A68, #35A07C 60%, #52B894);" +
                        "-fx-background-radius: 18;" +
                        "-fx-effect: dropshadow(gaussian, rgba(31,122,92,0.40), 20, 0, 0, 8);"
        );

        Rectangle clip = new Rectangle();
        clip.setArcWidth(36);
        clip.setArcHeight(36);
        clip.widthProperty().bind(header.widthProperty());
        clip.heightProperty().bind(header.heightProperty());
        header.setClip(clip);

        return header;
    }

    // =====================================================
    // CONTROLS
    // =====================================================

    private VBox buildControls() {

        positionField = new TextField("0");
        positionField.setPrefWidth(86);
        positionField.setMinWidth(86);
        styleInput(positionField);

        lengthField = new TextField("0");
        lengthField.setPrefWidth(86);
        lengthField.setMinWidth(86);
        styleInput(lengthField);

        positionField.setTooltip(new Tooltip("Where the edit starts (0 = beginning of the document)"));
        lengthField.setTooltip(new Tooltip("How many characters to delete or replace"));

        // Focusing either range field explicitly chooses manual Position/Length mode.
        positionField.focusedProperty().addListener((obs, wasFocused, isFocused) -> {
            if (isFocused) manualRangeMode = true;
        });
        lengthField.focusedProperty().addListener((obs, wasFocused, isFocused) -> {
            if (isFocused) manualRangeMode = true;
        });

        Button insertButton = makeButton(
                "Insert", filled(ICON_PLUS, "white"), "btn-insert"
        );

        Button deleteButton = makeButton(
                "Delete", filled(ICON_TRASH, "white"), "btn-delete"
        );

        Button replaceButton = makeButton(
                "Replace", filled(ICON_SWAP, "white"), "btn-replace"
        );

        undoButton = makeButton(
                "Undo", stroke(ICON_UNDO, PRIMARY_DEEP, 2), "btn-tonal"
        );

        redoButton = makeButton(
                "Redo", stroke(ICON_REDO, PRIMARY_DEEP, 2), "btn-tonal"
        );

        insertButton.setTooltip(
                new Tooltip("Save the text you typed in the document")
        );

        deleteButton.setTooltip(
                new Tooltip("Delete selected text, or use Position and Length")
        );

        replaceButton.setTooltip(
                new Tooltip("Select text, type the new text over it, then press Replace")
        );

        undoButton.setTooltip(
                new Tooltip("Undo the last change (Ctrl+Z)")
        );

        redoButton.setTooltip(
                new Tooltip("Redo the change you undid (Ctrl+Y)")
        );

        insertButton.setOnAction(e -> doInsert());
        deleteButton.setOnAction(e -> doDelete());
        replaceButton.setOnAction(e -> doReplace());
        undoButton.setOnAction(e -> doUndo());
        redoButton.setOnAction(e -> doRedo());

        statusDot = new Circle(6, Color.web(PRIMARY_LIGHT));

        statusLabel = new Label("Ready");
        statusLabel.setMaxWidth(190);

        statusBox = new HBox(8, statusDot, statusLabel);

        statusBox.setAlignment(Pos.CENTER_LEFT);
        statusBox.setPadding(new Insets(8, 16, 8, 14));
        // Steady width normally; it is the first thing to shrink in a narrow window.
        statusBox.setPrefWidth(140);
        statusBox.setMinWidth(0);
        statusBox.setPrefHeight(44);
        statusBox.setMaxHeight(44);

        applyStatus("Ready", 0);

        statusTimer = new PauseTransition(Duration.seconds(3));

        statusTimer.setOnFinished(e -> applyStatus("Ready", 0));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox buttonsRow = new HBox(
                8,
                labeled("Position", positionField),
                labeled("Length", lengthField),
                insertButton,
                deleteButton,
                replaceButton,
                vline(),
                undoButton,
                redoButton,
                spacer,
                statusBox
        );

        buttonsRow.setAlignment(Pos.BOTTOM_LEFT);

        return panel(buttonsRow);
    }

    // =====================================================
    // DOCUMENT AND STACKS
    // =====================================================

    private HBox buildCenter() {

        documentArea = new TextArea();

        documentArea.setEditable(true);
        documentArea.setWrapText(true);
        documentArea.getStyleClass().add("doc-area");

        documentArea.setStyle(
                "-fx-text-fill: " + EDITOR_TEXT + ";" +
                        "-fx-highlight-fill: #BFE3D1;" +
                        "-fx-highlight-text-fill: " + TEXT_COLOR + ";" +
                        "-fx-font-family: 'Consolas', 'Monospaced';" +
                        "-fx-font-size: 15px;"
        );

        documentArea.selectionProperty().addListener(
                (obs, oldSel, newSel) -> {

                    updateSelectionLabel();

                    if (refreshing) return;

                    // A non-empty document selection switches to selection mode
                    // and supplies its range to the operation fields.
                    if (documentArea.isFocused() && newSel.getLength() > 0) {
                        manualRangeMode = false;
                        positionField.setText(String.valueOf(newSel.getStart()));
                        lengthField.setText(String.valueOf(newSel.getLength()));
                    }
                }
        );

        // Empty-document hint
        SVGPath emptyIcon = stroke(ICON_DOC, PRIMARY, 1.6);
        emptyIcon.setScaleX(2.0);
        emptyIcon.setScaleY(2.0);

        Circle emptyCircle = new Circle(38, Color.web(PRIMARY_SOFT));

        StackPane emptyBadge = new StackPane(emptyCircle, new Group(emptyIcon));

        Label hintTitle = new Label("Your document is empty");

        hintTitle.setStyle(
                "-fx-text-fill: " + PRIMARY + ";" +
                        "-fx-font-family: 'Segoe UI';" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;"
        );

        Label hintText = new Label(
                "Click here and start typing, then press Insert."
        );

        hintText.setStyle(
                "-fx-text-fill: " + MUTED_TEXT + ";" +
                        "-fx-font-family: 'Segoe UI';" +
                        "-fx-font-size: 13px;"
        );

        hintText.setWrapText(true);
        hintText.setTextAlignment(TextAlignment.CENTER);

        VBox emptyHint = new VBox(8, emptyBadge, hintTitle, hintText);

        emptyHint.setAlignment(Pos.CENTER);
        emptyHint.setMouseTransparent(true);
        emptyHint.setMaxSize(
                Region.USE_PREF_SIZE,
                Region.USE_PREF_SIZE
        );

        emptyHint.visibleProperty().bind(
                documentArea.textProperty().isEmpty()
        );

        StackPane documentStack = new StackPane(
                documentArea,
                emptyHint
        );

        VBox.setVgrow(documentStack, Priority.ALWAYS);

        VBox docCard = new VBox(documentStack);

        docCard.setStyle(docCardStyle(false));
        docCard.setMaxHeight(Double.MAX_VALUE);

        VBox.setVgrow(docCard, Priority.ALWAYS);

        Rectangle documentClip = new Rectangle();

        documentClip.setArcWidth(24);
        documentClip.setArcHeight(24);

        documentClip.widthProperty().bind(docCard.widthProperty());
        documentClip.heightProperty().bind(docCard.heightProperty());

        docCard.setClip(documentClip);

        // The glow sits on a wrapper because the card itself is clipped.
        StackPane docWrap = new StackPane(docCard);

        VBox.setVgrow(docWrap, Priority.ALWAYS);

        documentArea.focusedProperty().addListener((obs, was, focused) -> {

            docCard.setStyle(docCardStyle(focused));

            docWrap.setStyle(
                    focused
                            ? "-fx-background-radius: 12;" +
                            "-fx-effect: dropshadow(gaussian, rgba(46,156,119,0.45), 16, 0.15, 0, 0);"
                            : ""
            );
        });

        SVGPath docIcon = stroke(ICON_DOC, PRIMARY, 1.5);
        docIcon.setScaleX(0.9);
        docIcon.setScaleY(0.9);

        Label docTitle = new Label("DOCUMENT");

        docTitle.setStyle(
                "-fx-text-fill: " + TEXT_COLOR + ";" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;"
        );

        HBox docTitleBox = new HBox(8, new Group(docIcon), docTitle);
        docTitleBox.setAlignment(Pos.CENTER_LEFT);

        docCountLabel = new Label("0 chars");

        docCountLabel.setStyle(
                "-fx-text-fill: " + PRIMARY_DEEP + ";" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-color: " + PRIMARY_SOFT + ";" +
                        "-fx-background-radius: 12;" +
                        "-fx-padding: 3 12 3 12;"
        );

        Region grow = new Region();
        HBox.setHgrow(grow, Priority.ALWAYS);

        pendingLabel = new Label("\u25CF Typed, not saved yet. Press Insert.");

        pendingLabel.setStyle(
                "-fx-text-fill: " + PRIMARY_DEEP + ";" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-color: " + PRIMARY_SOFT + ";" +
                        "-fx-border-color: " + PRIMARY_LIGHT + ";" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-radius: 12;" +
                        "-fx-padding: 3 12 3 12;"
        );

        pendingLabel.setVisible(false);
        pendingLabel.setManaged(false);

        documentArea.textProperty().addListener(
                (obs, oldText, newText) -> updatePendingLabel()
        );

        HBox docHeader = new HBox(
                12,
                docTitleBox,
                pendingLabel,
                grow,
                docCountLabel
        );

        docHeader.setAlignment(Pos.CENTER_LEFT);

        Label tip = new Label(
                "Tip: type straight into the document and press Insert. Select text to Delete or Replace it."
        );

        tip.setStyle(
                "-fx-text-fill: " + MUTED_TEXT + ";" +
                        "-fx-font-style: italic;" +
                        "-fx-font-size: 12px;"
        );

        VBox documentPanel = panel(
                docHeader,
                docWrap,
                tip
        );

        HBox.setHgrow(documentPanel, Priority.ALWAYS);

        // STACK LISTS

        undoList = new ListView<>();
        redoList = new ListView<>();

        setupStackList(undoList, UNDO_COLOR, "\u2190 HEAD");
        setupStackList(redoList, REDO_COLOR, "NEXT \u2192");

        undoList.setPlaceholder(mutedLabel("No actions yet"));
        redoList.setPlaceholder(mutedLabel("Nothing to redo"));

        VBox.setVgrow(undoList, Priority.ALWAYS);
        VBox.setVgrow(redoList, Priority.ALWAYS);

        undoTitle = sectionTitle("UNDO STACK (0)");
        redoTitle = sectionTitle("REDO STACK (0)");

        SVGPath undoStackIcon = filled(
                "M12 2 A10 10 0 0 0 2 12 H5 A7 7 0 0 1 17.2 7.1 L14 10 H22 V2 L19.3 4.7 A10 10 0 0 0 12 2 Z "
                        + "M12 22 A10 10 0 0 0 22 12 H19 A7 7 0 0 1 6.8 16.9 L10 14 H2 V22 L4.7 19.3 A10 10 0 0 0 12 22 Z",
                "white"
        );
        SVGPath redoStackIcon = filled(
                "M3 2 L13 12 L3 22 Z M11 2 L21 12 L11 22 Z",
                "white"
        );

        undoStackIcon.setScaleX(0.85);
        undoStackIcon.setScaleY(0.85);
        redoStackIcon.setScaleX(0.85);
        redoStackIcon.setScaleY(0.85);

        undoTitle.setGraphic(undoStackIcon);
        redoTitle.setGraphic(redoStackIcon);
        undoTitle.setGraphicTextGap(10);
        redoTitle.setGraphicTextGap(10);
        undoTitle.setStyle(stackTitleStyle("#2E9C77", "#45AB87"));
        redoTitle.setStyle(stackTitleStyle("#52B894", "#74C7A8"));

        // Redesigned stack panels
        VBox undoPanel = new VBox(0, undoTitle, undoList, bottomPad());
        VBox redoPanel = new VBox(0, redoTitle, redoList, bottomPad());

        styleStackPanel(undoPanel);
        styleStackPanel(redoPanel);


        HBox stacksColumn = new HBox(
                14,
                undoPanel,
                redoPanel
        );

        HBox.setHgrow(undoPanel, Priority.ALWAYS);
        HBox.setHgrow(redoPanel, Priority.ALWAYS);
        undoPanel.setMinWidth(0);
        redoPanel.setMinWidth(0);

        // Stacks start small and grow with their content, up to the available height.
        stacksColumn.setAlignment(Pos.TOP_LEFT);
        stacksColumn.setFillHeight(false);

        undoPanel.maxHeightProperty().bind(stacksColumn.heightProperty());
        redoPanel.maxHeightProperty().bind(stacksColumn.heightProperty());

        stacksColumn.setPrefWidth(520);
        stacksColumn.setMinWidth(420);
        stacksColumn.setMaxWidth(620);

        return new HBox(14, documentPanel, stacksColumn);
    }

    private String docCardStyle(boolean focused) {

        return "-fx-background-color: " + EDITOR_COLOR + ";" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + (focused ? PRIMARY : LINE_COLOR) + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 12;";
    }

    // =====================================================
    // STATUS BAR
    // =====================================================

    private HBox buildStatusBar() {

        charsLabel = new Label("Characters: 0");
        wordsLabel = new Label("Words: 0");
        linesLabel = new Label("Lines: 1");
        selectionLabel = new Label("Selected: 0");
        lastActionLabel = new Label("Last Action: None");

        for (Label label : new Label[]{
                charsLabel,
                wordsLabel,
                linesLabel,
                selectionLabel,
                lastActionLabel
        }) {
            label.setStyle(
                    "-fx-text-fill: " + TEXT_COLOR + ";" +
                            "-fx-font-size: 13px;"
            );
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(
                10,
                chip(
                        stroke("M2 0 H8 L12 4 V14 H2 Z", PRIMARY, 1.4),
                        charsLabel
                ),
                chip(
                        stroke("M0 1 H11 M5.5 1 V12", PRIMARY, 1.6),
                        wordsLabel
                ),
                chip(
                        stroke("M0 1 H12 M0 6 H12 M0 11 H8", PRIMARY, 1.4),
                        linesLabel
                ),
                chip(
                        stroke("M1 1 H11 V10 H1 Z", PRIMARY, 1.4),
                        selectionLabel
                ),
                spacer,
                chip(
                        stroke(
                                "M7 0 A7 7 0 1 0 7 14 A7 7 0 1 0 7 0 M7 3 V7 L10 9",
                                PRIMARY,
                                1.4
                        ),
                        lastActionLabel
                )
        );

        bar.setPadding(new Insets(8, 16, 10, 16));
        bar.setAlignment(Pos.CENTER_LEFT);

        bar.setStyle("-fx-background-color: " + PANEL_COLOR + ";");

        return bar;
    }

    // Small rounded pill that holds an icon and a label; it lights up on hover.
    private HBox chip(Node icon, Label label) {

        HBox box = new HBox(8, new Group(icon), label);

        box.setAlignment(Pos.CENTER_LEFT);

        String normal =
                "-fx-background-color: " + PRIMARY_FAINT + ";" +
                        "-fx-background-radius: 14;" +
                        "-fx-padding: 5 12 5 12;";

        String hover =
                "-fx-background-color: " + PRIMARY_SOFT + ";" +
                        "-fx-background-radius: 14;" +
                        "-fx-padding: 5 12 5 12;";

        box.setStyle(normal);

        box.setOnMouseEntered(e -> box.setStyle(hover));
        box.setOnMouseExited(e -> box.setStyle(normal));

        return box;
    }

    // =====================================================
    // BUTTON ACTIONS
    // =====================================================

    private void doInsert() {

        PendingEdit edit = pendingEdit();

        if (edit == null) {
            setStatus("Type in the document first, then press Insert.", false);
            return;
        }

        if (!edit.removed.isEmpty()) {
            setStatus("You changed existing text. Use Replace or Delete.", false);
            return;
        }

        boolean inserted = runAction(
                "Insert",
                () -> editor.insert(edit.pos, edit.added)
        );

        if (inserted) {
            caretAfter = edit.pos + edit.added.length();
            documentArea.positionCaret(caretAfter);
            documentArea.requestFocus();
            positionField.setText(String.valueOf(editor.getText().length()));
            lengthField.setText(String.valueOf(edit.added.length()));
        }
    }

    private void doDelete() {

        PendingEdit edit = pendingEdit();

        // Text removed by typing (Backspace or Delete key) is saved as a Delete command.
        if (edit != null) {

            if (edit.added.isEmpty() && !edit.removed.isEmpty()) {

                boolean deleted = runAction(
                        "Delete",
                        () -> editor.delete(edit.pos, edit.removed.length())
                );

                if (deleted) {
                    caretAfter = edit.pos;
                    documentArea.positionCaret(caretAfter);
                    documentArea.requestFocus();
                }

            } else {
                setStatus("Press Insert or Replace to save your typing first.", false);
            }

            return;
        }

        int selectedStart = documentArea.getSelection().getStart();
        int selectedLength = documentArea.getSelection().getLength();

        // Use the selected range only when the user selected text in the document.
        // If Position/Length was focused, honor those manually entered values even
        // when an older document selection is still highlighted.
        boolean useSelection = selectedLength > 0 && !manualRangeMode;
        int position = useSelection ? selectedStart : readInt(positionField);
        int length = useSelection ? selectedLength : readInt(lengthField);

        if (length <= 0) {
            setStatus("Select text or enter a Position and Length greater than 0.", false);
            return;
        }

        runAction(
                "Delete",
                () -> editor.delete(position, length)
        );
    }

    private void doReplace() {

        PendingEdit edit = pendingEdit();

        if (edit == null) {
            setStatus("Select text, type the new text over it, then press Replace.", false);
            return;
        }

        if (edit.removed.isEmpty()) {
            setStatus("Nothing was replaced. Use Insert for new text.", false);
            return;
        }

        boolean replaced = runAction(
                "Replace",
                () -> editor.replace(
                        edit.pos,
                        edit.removed.length(),
                        edit.added
                )
        );

        if (replaced) {
            caretAfter = edit.pos + edit.added.length();
            documentArea.positionCaret(caretAfter);
            documentArea.requestFocus();
        }
    }

    // =====================================================
    // DIRECT TYPING IN THE DOCUMENT
    // =====================================================

    private static class PendingEdit {

        final int pos;
        final String removed;
        final String added;

        PendingEdit(int pos, String removed, String added) {
            this.pos = pos;
            this.removed = removed;
            this.added = added;
        }
    }

    // Compares what is typed in the document with the saved text and
    // returns the single change in between, or null if nothing changed.
    private PendingEdit pendingEdit() {

        String committed = editor.getText();
        String current = documentArea.getText();

        if (current == null) {
            current = "";
        }

        if (committed.equals(current)) {
            return null;
        }

        int max = Math.min(committed.length(), current.length());
        int prefix = 0;

        while (prefix < max
                && committed.charAt(prefix) == current.charAt(prefix)) {
            prefix++;
        }

        int suffix = 0;

        while (suffix < max - prefix
                && committed.charAt(committed.length() - 1 - suffix)
                == current.charAt(current.length() - 1 - suffix)) {
            suffix++;
        }

        return new PendingEdit(
                prefix,
                committed.substring(prefix, committed.length() - suffix),
                current.substring(prefix, current.length() - suffix)
        );
    }

    // A stack window is one row tall when empty and grows by one row per
    // command. The panel's maximum height stops it at the window's limit.
    private void resizeStack(ListView<String> list, int items) {

        double target = Math.max(1, items) * STACK_ROW_HEIGHT + 2;

        list.setPrefHeight(target);
    }

    private void updatePendingLabel() {

        if (pendingLabel == null) {
            return;
        }

        PendingEdit edit = pendingEdit();

        boolean pending = edit != null;

        if (pending) {
            if (edit.removed.isEmpty()) {
                pendingLabel.setText("\u25CF Typed, not saved yet. Press Insert.");
            } else if (edit.added.isEmpty()) {
                pendingLabel.setText("\u25CF Text removed, not saved yet. Press Delete.");
            } else {
                pendingLabel.setText("\u25CF Text changed, not saved yet. Press Replace.");
            }
        }

        pendingLabel.setVisible(pending);
        pendingLabel.setManaged(pending);
    }

    private void doUndo() {

        if (editor.undoStack.isEmpty()) {
            setStatus("Nothing to undo.", false);
            return;
        }

        editor.undo();

        lastAction = "Undo";
        setStatus("Undo done.", true);

        refresh();
    }

    private void doRedo() {

        if (editor.redoStack.isEmpty()) {
            setStatus("Nothing to redo.", false);
            return;
        }

        editor.redo();

        lastAction = "Redo";
        setStatus("Redo done.", true);

        refresh();
    }

    private boolean runAction(String name, Runnable action) {

        try {

            action.run();

            lastAction = name;
            setStatus(name + " done.", true);

            refresh();

            return true;

        } catch (NumberFormatException e) {

            setStatus(
                    "Position and Length must be whole numbers.",
                    false
            );

        } catch (IndexOutOfBoundsException | IllegalArgumentException e) {

            setStatus(e.getMessage(), false);
        }

        refresh();

        return false;
    }

    // =====================================================
    // REFRESH
    // =====================================================

    private void refresh() {

        String text = editor.getText();

        refreshing = true;
        documentArea.setText(text);
        documentArea.positionCaret(
                caretAfter >= 0
                        ? Math.min(caretAfter, text.length())
                        : text.length()
        );
        caretAfter = -1;
        refreshing = false;

        updatePendingLabel();

        undoList.getItems().setAll(
                describeStack(editor.undoStack)
        );

        redoList.getItems().setAll(
                describeStack(editor.redoStack)
        );

        undoTitle.setText(
                "UNDO STACK (" + editor.undoStack.size() + ")"
        );

        redoTitle.setText(
                "REDO STACK (" + editor.redoStack.size() + ")"
        );

        resizeStack(undoList, editor.undoStack.size());
        resizeStack(redoList, editor.redoStack.size());

        undoButton.setDisable(editor.undoStack.isEmpty());
        redoButton.setDisable(editor.redoStack.isEmpty());

        int words = text.trim().isEmpty()
                ? 0
                : text.trim().split("\\s+").length;

        int lines = 1;

        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '\n') {
                lines++;
            }
        }

        docCountLabel.setText(text.length() + " chars");
        charsLabel.setText("Characters: " + text.length());
        wordsLabel.setText("Words: " + words);
        linesLabel.setText("Lines: " + lines);

        lastActionLabel.setText(
                "Last Action: " + lastAction
        );

        int u = editor.undoStack.size();
        int r = editor.redoStack.size();

        rebuildTimeline(u, r);

        updateSelectionLabel();
    }

    private void updateSelectionLabel() {
        selectionLabel.setText(
                "Selected: " +
                        documentArea.getSelection().getLength()
        );
    }

    // =====================================================
    // STACK DESCRIPTION
    // =====================================================

    private List<String> describeStack(
            CustomStack<EditorCommand> stack
    ) {

        List<String> lines = new ArrayList<>();

        CustomStack<EditorCommand> temp =
                new CustomStack<>(Math.max(1, stack.size()));

        while (!stack.isEmpty()) {

            EditorCommand command = stack.pop();

            temp.push(command);
            lines.add(describe(command));
        }

        while (!temp.isEmpty()) {
            stack.push(temp.pop());
        }

        return lines;
    }

    private String describe(EditorCommand command) {

        if (command instanceof InsertCommand) {

            InsertCommand c = (InsertCommand) command;

            return "INSERT \"" +
                    shorten(c.insertedText) +
                    "\" at " + c.position +
                    " | " + c.getTimestamp().format(TIME_FORMAT);
        }

        if (command instanceof DeleteCommand) {

            DeleteCommand c = (DeleteCommand) command;

            return "DELETE \"" +
                    shorten(c.deletedText) +
                    "\" at " + c.position +
                    " | " + c.getTimestamp().format(TIME_FORMAT);
        }

        if (command instanceof ReplaceCommand) {

            ReplaceCommand c = (ReplaceCommand) command;

            return "REPLACE \"" +
                    shorten(c.oldText) +
                    "\" -> \"" +
                    shorten(c.newText) +
                    "\" at " + c.position +
                    " | " + c.getTimestamp().format(TIME_FORMAT);
        }

        return "Unknown command";
    }

    private String shorten(String text) {

        text = text.replace("\n", "\\n");

        return text.length() > 18
                ? text.substring(0, 18) + "..."
                : text;
    }

    // =====================================================
    // STACK LIST DESIGN
    // =====================================================

    private void setupStackList(ListView<String> list, String accent, String tag) {

        list.setFixedCellSize(STACK_ROW_HEIGHT);
        list.getStyleClass().add("stack-list");

        list.setCellFactory(lv -> {

            ListCell<String> cell = new ListCell<String>() {

                @Override
                protected void updateItem(String item, boolean empty) {

                    super.updateItem(item, empty);

                    getStyleClass().remove("top-cell");

                    if (empty || item == null) {

                        setText(null);
                        setGraphic(null);

                        setStyle(
                                "-fx-border-color: transparent;"
                        );

                        return;
                    }

                    int size = getListView().getItems().size();

                    int number = size - getIndex();

                    boolean isTop = getIndex() == 0;

                    int space = item.indexOf(' ');

                    String type = space > 0
                            ? item.substring(0, space)
                            : item;

                    String detail = space > 0
                            ? item.substring(space + 1)
                            : "";

                    // The time gets its own line so nothing is ever cut off.
                    int bar = detail.lastIndexOf(" | ");
                    String time = bar >= 0 ? detail.substring(bar + 3) : "";

                    if (bar >= 0) {
                        detail = detail.substring(0, bar);
                    }

                    String color = commandColor(type);

                    Label numberLabel = new Label("#" + number);

                    numberLabel.setMinWidth(Region.USE_PREF_SIZE);

                    numberLabel.setStyle(
                            "-fx-text-fill: " + PRIMARY_DEEP + ";" +
                                    "-fx-font-size: 11px;" +
                                    "-fx-font-weight: bold;"
                    );

                    Label typeLabel = new Label(type);

                    typeLabel.setMinWidth(Region.USE_PREF_SIZE);

                    typeLabel.setStyle(
                            "-fx-text-fill: white;" +
                                    "-fx-background-color: " + color + ";" +
                                    "-fx-background-radius: 9;" +
                                    "-fx-padding: 1 8 1 8;" +
                                    "-fx-font-family: 'Segoe UI';" +
                                    "-fx-font-weight: bold;" +
                                    "-fx-font-size: 10px;"
                    );

                    HBox head = new HBox(
                            8,
                            typeLabel
                    );

                    head.setAlignment(Pos.CENTER_LEFT);

                    if (isTop) {

                        Label next = new Label(tag);

                        next.setMinWidth(Region.USE_PREF_SIZE);

                        next.setStyle(
                                "-fx-text-fill: " + accent + ";" +
                                        "-fx-font-family: 'Consolas', 'Monospaced';" +
                                        "-fx-font-size: 10px;" +
                                        "-fx-font-weight: bold;" +
                                        "-fx-background-color: white;" +
                                        "-fx-background-radius: 9;" +
                                        "-fx-border-color: " + accent + ";" +
                                        "-fx-border-width: 1;" +
                                        "-fx-border-radius: 9;" +
                                        "-fx-padding: 0 6 0 6;"
                        );

                        head.getChildren().add(next);
                    }

                    Region headGrow = new Region();

                    HBox.setHgrow(headGrow, Priority.ALWAYS);

                    head.getChildren().addAll(headGrow, numberLabel);

                    Label detailLabel = new Label(detail);

                    detailLabel.setStyle(
                            "-fx-text-fill: " + TEXT_COLOR + ";" +
                                    "-fx-font-family: 'Consolas', 'Monospaced';" +
                                    "-fx-font-size: 12px;"
                    );

                    Label timeLabel = new Label(time);

                    timeLabel.setStyle(
                            "-fx-text-fill: " + MUTED_TEXT + ";" +
                                    "-fx-font-family: 'Consolas', 'Monospaced';" +
                                    "-fx-font-size: 11px;"
                    );

                    VBox row = new VBox(
                            2,
                            head,
                            detailLabel,
                            timeLabel
                    );

                    setText(null);
                    setGraphic(row);

                    if (isTop) {
                        getStyleClass().add("top-cell");
                    }

                    setStyle(
                            "-fx-border-color: transparent transparent transparent " +
                                    color + ";" +
                                    "-fx-border-width: 0 0 0 4;" +
                                    "-fx-padding: 5 10 5 12;"
                    );

                }
            };

            cell.setPrefWidth(0);

            // Rows are for reading only, so clicking never selects them.
            cell.addEventFilter(MouseEvent.MOUSE_PRESSED, javafx.event.Event::consume);

            return cell;
        });
    }

    private String commandColor(String type) {

        if (type.equals("INSERT")) {
            return INSERT_COLOR;
        }

        if (type.equals("DELETE")) {
            return DELETE_COLOR;
        }

        if (type.equals("REPLACE")) {
            return REPLACE_COLOR;
        }

        return MUTED_TEXT;
    }

    // =====================================================
    // BUTTON DESIGN
    // =====================================================

    private Button makeButton(
            String label,
            Node icon,
            String variant
    ) {

        Button button = new Button(label, icon);

        button.getStyleClass().addAll("action-button", variant);

        button.setGraphicTextGap(8);

        button.setPrefHeight(44);
        button.setMinHeight(44);
        // Width follows the text, and never shrinks below it, so "Replace" is never cut to "Rep...".
        button.setMinWidth(Region.USE_PREF_SIZE);

        // Tonal buttons (Undo / Redo) turn their icon white when they fill with colour.
        if (variant.equals("btn-tonal") && icon instanceof SVGPath) {

            SVGPath svg = (SVGPath) icon;

            button.hoverProperty().addListener((obs, was, hovering) ->
                    svg.setStroke(Color.web(
                            hovering && !button.isDisabled() ? "white" : PRIMARY_DEEP
                    ))
            );

            button.pressedProperty().addListener((obs, was, pressed) ->
                    svg.setStroke(Color.web(
                            pressed ? "white" : (button.isHover() ? "white" : PRIMARY_DEEP)
                    ))
            );

            button.disabledProperty().addListener((obs, was, disabled) ->
                    svg.setStroke(Color.web(PRIMARY_DEEP))
            );
        }

        return button;
    }

    // =====================================================
    // HELPER METHODS
    // =====================================================

    private int readInt(TextField field) {
        return Integer.parseInt(field.getText().trim());
    }

    // mode: 0 = ready, 1 = success, 2 = problem
    private void applyStatus(String text, int mode) {

        statusLabel.setText(text);

        String background;
        String border;
        String textColor;
        Color dot;

        if (mode == 2) {
            background = PRIMARY_DEEP;
            border = PRIMARY_DEEP;
            textColor = "white";
            dot = Color.WHITE;
        } else if (mode == 1) {
            background = PRIMARY_SOFT;
            border = PRIMARY;
            textColor = PRIMARY_DEEP;
            dot = Color.web(PRIMARY);
        } else {
            background = PRIMARY_FAINT;
            border = LINE_COLOR;
            textColor = TEXT_COLOR;
            dot = Color.web(PRIMARY_LIGHT);
        }

        statusBox.setStyle(
                "-fx-background-color: " + background + ";" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-color: " + border + ";" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-width: 1.5;"
        );

        statusLabel.setStyle(
                "-fx-text-fill: " + textColor + ";" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;"
        );

        statusDot.setFill(dot);
    }

    private void setStatus(String message, boolean ok) {

        applyStatus(ok ? "Done" : "Check input", ok ? 1 : 2);

        showToast(message, ok);

        statusTimer.playFromStart();
    }

    // Message box that stays for a few seconds, then disappears.
    private void showToast(String message, boolean ok) {

        toast.setText((ok ? "\u2713   " : "!   ") + message);

        toast.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 11 24 11 24;" +
                        "-fx-background-radius: 24;" +
                        "-fx-background-color: " + (ok
                        ? "linear-gradient(to right, #2E9C77, #52B894)"
                        : "linear-gradient(to right, #1F7A5C, #2A8E6C)") + ";" +
                        "-fx-effect: dropshadow(gaussian, rgba(15,70,50,0.40), 18, 0, 0, 6);"
        );

        if (toastAnimation != null) {
            toastAnimation.stop();
        }

        toast.setOpacity(1);
        toast.setTranslateY(0);
        toast.setVisible(true);

        // Simply shown for a few seconds, then hidden (no movement).
        toastAnimation = new PauseTransition(Duration.seconds(3));
        toastAnimation.setOnFinished(e -> toast.setVisible(false));
        toastAnimation.play();
    }

    private void styleInput(TextField field) {
        field.getStyleClass().add("input-field");
    }

    private void styleInput(TextArea area) {
        area.getStyleClass().add("input-field");
    }

    private VBox labeled(String caption, Node control) {

        Label label = new Label(caption.toUpperCase());

        label.setStyle(
                "-fx-text-fill: " + MUTED_TEXT + ";" +
                        "-fx-font-family: 'Segoe UI';" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;"
        );

        return new VBox(5, label, control);
    }

    private Label sectionTitle(String text) {

        Label label = new Label(text.toUpperCase());

        label.setMaxWidth(Double.MAX_VALUE);

        label.setPadding(
                new Insets(12, 14, 12, 14)
        );

        return label;
    }

    private Label mutedLabel(String text) {

        Label label = new Label(text);

        label.setStyle(
                "-fx-text-fill: " + MUTED_TEXT + ";" +
                        "-fx-font-size: 13px;"
        );

        return label;
    }

    private VBox panel(Node... children) {

        VBox box = new VBox(10, children);

        box.setPadding(new Insets(14));

        box.getStyleClass().add("card");

        return box;
    }

    private SVGPath filled(String path, String color) {

        SVGPath p = new SVGPath();

        p.setContent(path);
        p.setFill(Color.web(color));

        return p;
    }

    private SVGPath stroke(
            String path,
            String color,
            double width
    ) {

        SVGPath p = new SVGPath();

        p.setContent(path);
        p.setFill(null);
        p.setStroke(Color.web(color));
        p.setStrokeWidth(width);

        p.setStrokeLineCap(StrokeLineCap.ROUND);
        p.setStrokeLineJoin(StrokeLineJoin.ROUND);

        return p;
    }

    private Region vline() {

        Region line = new Region();

        line.setPrefSize(2, 30);
        line.setMinSize(2, 30);
        line.setMaxSize(2, 30);

        line.setStyle(
                "-fx-background-color: " + LINE_COLOR + ";" +
                        "-fx-background-radius: 2;"
        );

        return line;
    }

    private HBox iconText(Node icon, Label label) {

        HBox box = new HBox(8, icon, label);

        box.setAlignment(Pos.CENTER_LEFT);

        return box;
    }


    // =====================================================
    // TIMELINE AND NEW STYLE HELPERS
    // =====================================================

    private VBox buildTimeline() {

        timelineBox = new HBox(0);
        timelineBox.setAlignment(Pos.TOP_LEFT);

        Label caption = new Label("HISTORY");

        caption.setMinWidth(Region.USE_PREF_SIZE);

        caption.setStyle(
                "-fx-text-fill: " + PRIMARY + ";" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 1 0 0 0;"
        );

        HBox.setHgrow(timelineBox, Priority.ALWAYS);

        HBox row = new HBox(18, caption, timelineBox);

        row.setAlignment(Pos.TOP_LEFT);

        VBox box = new VBox(row);

        box.setPadding(new Insets(12, 18, 6, 18));

        box.setStyle(
                "-fx-background-color: " + PANEL_COLOR + ";" +
                        "-fx-border-color: " + LINE_COLOR + " transparent transparent transparent;" +
                        "-fx-border-width: 1.5 0 0 0;" +
                        "-fx-effect: dropshadow(gaussian, rgba(46,156,119,0.14), 14, 0, 0, -4);"
        );

        return box;
    }

    private void rebuildTimeline(int undoSize, int redoSize) {

        timelineBox.getChildren().clear();

        int total = undoSize + redoSize;
        int from = Math.max(0, undoSize - 12);
        int to = Math.min(total, undoSize + 11);

        for (int i = from; i <= to; i++) {

            if (i > from) {

                Region line = new Region();

                line.setMinHeight(3);
                line.setPrefHeight(3);
                line.setMaxHeight(3);

                // Finished steps are joined by a solid theme-coloured line.
                line.setStyle(
                        "-fx-background-color: " + (i <= undoSize ? PRIMARY : LINE_COLOR) + ";" +
                                "-fx-background-radius: 2;"
                );

                VBox lineBox = new VBox(line);

                lineBox.setPadding(new Insets(8.5, 0, 0, 0));
                lineBox.setMinWidth(6);

                HBox.setHgrow(lineBox, Priority.ALWAYS);

                timelineBox.getChildren().add(lineBox);
            }

            final int step = i;

            Circle dot = new Circle(8);

            boolean current = i == undoSize;

            StackPane dotHolder = new StackPane();

            dotHolder.setMinSize(22, 20);
            dotHolder.setPrefSize(22, 20);
            dotHolder.setMaxSize(22, 20);

            if (i < undoSize) {
                dot.setFill(Color.web(PRIMARY));
                dot.setStroke(Color.web(PRIMARY));
            } else if (current) {
                dot.setFill(Color.web(PRIMARY_DEEP));
                dot.setStroke(Color.web("#BDE4D2"));
                dot.setStrokeWidth(3);
            } else {
                dot.setFill(Color.web(PANEL_COLOR));
                dot.setStroke(Color.web(PRIMARY_LIGHT));
                dot.setStrokeWidth(2);
                dot.getStrokeDashArray().addAll(4.0, 3.0);
            }

            dotHolder.getChildren().add(dot);

            Label label = new Label(i == 0 ? "BASE" : String.format("%02d", i));

            label.setStyle(
                    "-fx-font-family: 'Consolas', 'Monospaced';" +
                            "-fx-font-size: 11px;" +
                            "-fx-font-weight: " + (current ? "bold" : "normal") + ";" +
                            "-fx-text-fill: " + (current ? PRIMARY_DEEP : (i < undoSize ? TEXT_COLOR : PRIMARY_LIGHT)) + ";"
            );

            VBox node = new VBox(3, dotHolder, label);

            node.setAlignment(Pos.TOP_CENTER);
            node.setMinWidth(Region.USE_PREF_SIZE);

            // Click any step to jump straight to it (uses the normal Undo / Redo).
            if (!current) {

                node.setCursor(javafx.scene.Cursor.HAND);

                Tooltip.install(
                        node,
                        new Tooltip(step == 0
                                ? "Jump back to the start"
                                : "Jump to step " + step)
                );

                node.setOnMouseClicked(e -> jumpToStep(step));

            } else {

                Tooltip.install(node, new Tooltip("You are here"));
            }

            timelineBox.getChildren().add(node);
        }
    }

    // Moves to the chosen history step by pressing Undo or Redo as many times as needed.
    private void jumpToStep(int target) {

        int current = editor.undoStack.size();

        while (current > target) {
            doUndo();
            current--;
        }

        while (current < target) {
            doRedo();
            current++;
        }
    }

    // Logo: an open book with lines of text and a text cursor, drawn in code
    // (no image file needed).
    private Group buildLogo() {

        // Left and right pages
        SVGPath leftPage = filled(
                "M18 9 C14 6.5 8.5 6.5 4 8 V27 C8.5 25.5 14 25.5 18 28 Z",
                PRIMARY_SOFT
        );
        leftPage.setStroke(Color.web(PRIMARY));
        leftPage.setStrokeWidth(2);
        leftPage.setStrokeLineJoin(StrokeLineJoin.ROUND);

        SVGPath rightPage = filled(
                "M18 9 C22 6.5 27.5 6.5 32 8 V27 C27.5 25.5 22 25.5 18 28 Z",
                PRIMARY_SOFT
        );
        rightPage.setStroke(Color.web(PRIMARY));
        rightPage.setStrokeWidth(2);
        rightPage.setStrokeLineJoin(StrokeLineJoin.ROUND);

        // Lines of text on the left page
        SVGPath leftText = stroke(
                "M7.5 13 C9.5 12.6 11.5 12.8 14.5 13.8 "
                        + "M7.5 17 C9.5 16.6 11.5 16.8 14.5 17.8 "
                        + "M7.5 21 C9.5 20.6 11.5 20.8 14.5 21.8",
                PRIMARY_LIGHT,
                1.6
        );

        // Lines of text and a text cursor on the right page
        SVGPath rightText = stroke(
                "M21.5 13.8 C24.5 12.8 26.5 12.6 28.5 13 "
                        + "M21.5 17.8 C24.5 16.8 26.5 16.6 28.5 17",
                PRIMARY_LIGHT,
                1.6
        );

        SVGPath cursor = stroke(
                "M24.5 20 V25",
                PRIMARY_DEEP,
                2.2
        );

        Group logo = new Group(leftPage, rightPage, leftText, rightText, cursor);

        logo.setScaleX(1.3);
        logo.setScaleY(1.3);

        return logo;
    }

    private String stackTitleStyle(String from, String to) {

        return "-fx-text-fill: white;" +
                "-fx-font-family: 'Segoe UI';" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-color: linear-gradient(to right, " + from + ", " + to + ");" +
                "-fx-background-radius: 17 17 0 0;";
    }

    // A little breathing room under each stack list, so rows never touch the rounded corners.
    private Region bottomPad() {

        Region pad = new Region();

        pad.setMinHeight(8);
        pad.setPrefHeight(8);
        pad.setMaxHeight(8);

        return pad;
    }

    private void styleStackPanel(VBox panel) {

        panel.setPadding(new Insets(0));

        panel.getStyleClass().add("card");
    }

    // =====================================================
    // KEYBOARD SHORTCUTS
    // =====================================================

    private void addShortcuts(Scene scene) {

        scene.addEventFilter(
                KeyEvent.KEY_PRESSED,
                e -> {

                    if (e.isControlDown()
                            && e.getCode() == KeyCode.Z) {

                        doUndo();
                        e.consume();

                    } else if (e.isControlDown()
                            && e.getCode() == KeyCode.Y) {

                        doRedo();
                        e.consume();

                    } else if (e.isControlDown()
                            && e.getCode() == KeyCode.ENTER
                            && documentArea.isFocused()) {

                        doInsert();
                        e.consume();
                    }
                }
        );
    }

    // =====================================================
    // MAIN
    // =====================================================

    public static void main(String[] args) {
        launch(args);
    }
}
