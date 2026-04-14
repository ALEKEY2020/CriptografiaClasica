package ec.edu.uce.criptografia.app_cifrado;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class CryptoLab extends Application {

    @Override
    public void start(Stage primaryStage) {
        // 1. Componentes de la Interfaz
        Label lblInput = new Label("Texto a Cifrar:");
        TextArea txtInput = new TextArea();
        txtInput.setPromptText("Ingresa el texto original aquí...");
        txtInput.setWrapText(true);

        Label lblKey = new Label("Clave (si el cifrado lo requiere):");
        TextField txtKey = new TextField();
        txtKey.setPromptText("Ej. 3 para César, SECRETO para Vigenère...");

        Label lblOutput = new Label("Texto Cifrado:");
        TextArea txtOutput = new TextArea();
        txtOutput.setPromptText("El resultado aparecerá aquí...");
        txtOutput.setWrapText(true);
        txtOutput.setEditable(false);

        // Botones de cifrado
        Button btnCaesar = new Button("Cifrado César");
        Button btnAtbash = new Button("Cifrado Atbash");
        Button btnVigenere = new Button("Cifrado Vigenère");
        Button btnRailFence = new Button("Cifrado Rail Fence");
        Button btnPlayfair = new Button("Cifrado Playfair");

        HBox buttonBox = new HBox(10, btnCaesar, btnAtbash, btnVigenere, btnRailFence, btnPlayfair);
        buttonBox.setAlignment(Pos.CENTER);

        // 2. Eventos de los Botones
        btnCaesar.setOnAction(e -> {
            try {
                int shift = Integer.parseInt(txtKey.getText());
                txtOutput.setText(encryptCaesar(txtInput.getText(), shift));
            } catch (NumberFormatException ex) {
                txtOutput.setText("Error: El cifrado César requiere un número entero como clave.");
            }
        });

        btnAtbash.setOnAction(e -> {
            txtOutput.setText(encryptAtbash(txtInput.getText()));
        });

        btnVigenere.setOnAction(e -> {
            String key = txtKey.getText().trim();
            if (key.isEmpty() || !key.matches("[a-zA-Z]+")) {
                txtOutput.setText("Error: El cifrado Vigenère requiere una clave de solo letras.");
            } else {
                txtOutput.setText(encryptVigenere(txtInput.getText(), key));
            }
        });

        btnRailFence.setOnAction(e -> {
            try {
                int rails = Integer.parseInt(txtKey.getText());
                if (rails < 2) throw new NumberFormatException();
                txtOutput.setText(encryptRailFence(txtInput.getText(), rails));
            } catch (NumberFormatException ex) {
                txtOutput.setText("Error: Rail Fence requiere un número entero mayor a 1 como clave.");
            }
        });

        btnPlayfair.setOnAction(e -> {
            String key = txtKey.getText().trim();
            if (key.isEmpty() || !key.matches("[a-zA-Z]+")) {
                txtOutput.setText("Error: El cifrado Playfair requiere una clave de solo letras.");
            } else {
                txtOutput.setText(encryptPlayfair(txtInput.getText(), key));
            }
        });

        // 3. Layout Principal
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(lblInput, txtInput, lblKey, txtKey, buttonBox, lblOutput, txtOutput);

        // 4. Configuración de la Ventana
        Scene scene = new Scene(root, 700, 500);
        primaryStage.setTitle("Laboratorio de Criptografía Clásica");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // ==========================================
    // MÉTODOS DE CIFRADO
    // ==========================================

    private String encryptCaesar(String text, int shift) {
        StringBuilder result = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                result.append((char) ((c - base + shift % 26 + 26) % 26 + base));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    private String encryptAtbash(String text) {
        StringBuilder result = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                result.append((char) (base + ('Z' - base) - (c - base)));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    private String encryptVigenere(String text, String key) {
        StringBuilder result = new StringBuilder();
        key = key.toUpperCase();
        int keyIndex = 0;
        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                int shift = key.charAt(keyIndex % key.length()) - 'A';
                result.append((char) ((c - base + shift) % 26 + base));
                keyIndex++;
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    private String encryptRailFence(String text, int rails) {
        if (text.isEmpty()) return "";
        StringBuilder[] sb = new StringBuilder[rails];
        for (int i = 0; i < rails; i++) sb[i] = new StringBuilder();

        int row = 0;
        boolean down = true;
        for (char c : text.toCharArray()) {
            sb[row].append(c);
            if (row == 0) down = true;
            else if (row == rails - 1) down = false;
            row += down ? 1 : -1;
        }

        StringBuilder result = new StringBuilder();
        for (StringBuilder s : sb) result.append(s);
        return result.toString();
    }

    private String encryptPlayfair(String text, String key) {
        // 1. Limpiar y preparar texto y clave (Playfair clásico usa solo mayúsculas y fusiona I/J)
        key = key.toUpperCase().replaceAll("[^A-Z]", "").replace("J", "I");
        String cleanText = text.toUpperCase().replaceAll("[^A-Z]", "").replace("J", "I");

        // Construir matriz 5x5
        StringBuilder keyMatrixStr = new StringBuilder();
        boolean[] used = new boolean[26];
        used['J' - 'A'] = true; // Ignorar J

        for (char c : (key + "ABCDEFGHIJKLMNOPQRSTUVWXYZ").toCharArray()) {
            if (!used[c - 'A']) {
                keyMatrixStr.append(c);
                used[c - 'A'] = true;
            }
        }

        char[][] matrix = new char[5][5];
        for (int i = 0; i < 25; i++) {
            matrix[i / 5][i % 5] = keyMatrixStr.charAt(i);
        }

        // 2. Preparar pares de texto (insertar 'X' si hay letras dobles, rellenar si es impar)
        StringBuilder preparedText = new StringBuilder();
        for (int i = 0; i < cleanText.length(); i++) {
            preparedText.append(cleanText.charAt(i));
            if (i < cleanText.length() - 1 && cleanText.charAt(i) == cleanText.charAt(i + 1)) {
                preparedText.append('X');
            }
        }
        if (preparedText.length() % 2 != 0) preparedText.append('X');

        // 3. Cifrar por pares
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < preparedText.length(); i += 2) {
            char a = preparedText.charAt(i);
            char b = preparedText.charAt(i + 1);
            int[] posA = findPosition(matrix, a);
            int[] posB = findPosition(matrix, b);

            if (posA[0] == posB[0]) { // Misma fila
                result.append(matrix[posA[0]][(posA[1] + 1) % 5]);
                result.append(matrix[posB[0]][(posB[1] + 1) % 5]);
            } else if (posA[1] == posB[1]) { // Misma columna
                result.append(matrix[(posA[0] + 1) % 5][posA[1]]);
                result.append(matrix[(posB[0] + 1) % 5][posB[1]]);
            } else { // Rectángulo
                result.append(matrix[posA[0]][posB[1]]);
                result.append(matrix[posB[0]][posA[1]]);
            }
        }
        return result.toString();
    }

    private int[] findPosition(char[][] matrix, char target) {
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                if (matrix[r][c] == target) return new int[]{r, c};
            }
        }
        return new int[]{0, 0};
    }

    public static void main(String[] args) {
        launch(args);
    }
}