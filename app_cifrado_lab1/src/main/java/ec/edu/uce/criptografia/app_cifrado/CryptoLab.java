package ec.edu.uce.criptografia.app_cifrado;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.Arrays;

public class CryptoLab extends Application {

    @Override
    public void start(Stage primaryStage) {
        // 1. Componentes de la Interfaz
        Label lblInput = new Label("Texto de Entrada:");
        TextArea txtInput = new TextArea();
        txtInput.setPromptText("Ingresa el texto aquí...");
        txtInput.setWrapText(true);

        Label lblKey = new Label("Clave (si el cifrado lo requiere):");
        TextField txtKey = new TextField();
        txtKey.setPromptText("Ej. 3 para César, SECRETO para Vigenère...");

        // Selector de Modo (Cifrar / Descifrar)
        RadioButton rbEncrypt = new RadioButton("Cifrar");
        RadioButton rbDecrypt = new RadioButton("Descifrar");
        ToggleGroup modeGroup = new ToggleGroup();
        rbEncrypt.setToggleGroup(modeGroup);
        rbDecrypt.setToggleGroup(modeGroup);
        rbEncrypt.setSelected(true); // Seleccionado por defecto

        HBox modeBox = new HBox(20, new Label("Modo de Operación:"), rbEncrypt, rbDecrypt);
        modeBox.setAlignment(Pos.CENTER_LEFT);

        Label lblOutput = new Label("Texto de Salida (Resultado):");
        TextArea txtOutput = new TextArea();
        txtOutput.setPromptText("El resultado aparecerá aquí...");
        txtOutput.setWrapText(true);
        txtOutput.setEditable(false);

        // Botones de cifrado/descifrado
        Button btnCaesar = new Button("César");
        Button btnAtbash = new Button("Atbash");
        Button btnVigenere = new Button("Vigenère");
        Button btnRailFence = new Button("Rail Fence");
        Button btnPlayfair = new Button("Playfair");

        HBox buttonBox = new HBox(10, btnCaesar, btnAtbash, btnVigenere, btnRailFence, btnPlayfair);
        buttonBox.setAlignment(Pos.CENTER);

        // 2. Eventos de los Botones
        btnCaesar.setOnAction(e -> {
            try {
                int shift = Integer.parseInt(txtKey.getText());
                String input = txtInput.getText();
                txtOutput.setText(rbEncrypt.isSelected() ? encryptCaesar(input, shift) : decryptCaesar(input, shift));
            } catch (NumberFormatException ex) {
                txtOutput.setText("Error: César requiere un número entero como clave.");
            }
        });

        btnAtbash.setOnAction(e -> {
            // Atbash es simétrico: cifrar y descifrar es el mismo proceso
            txtOutput.setText(encryptAtbash(txtInput.getText()));
        });

        btnVigenere.setOnAction(e -> {
            String key = txtKey.getText().trim();
            if (key.isEmpty() || !key.matches("[a-zA-Z]+")) {
                txtOutput.setText("Error: Vigenère requiere una clave de solo letras.");
            } else {
                String input = txtInput.getText();
                txtOutput.setText(rbEncrypt.isSelected() ? encryptVigenere(input, key) : decryptVigenere(input, key));
            }
        });

        btnRailFence.setOnAction(e -> {
            try {
                int rails = Integer.parseInt(txtKey.getText());
                if (rails < 2) throw new NumberFormatException();
                String input = txtInput.getText();
                txtOutput.setText(rbEncrypt.isSelected() ? encryptRailFence(input, rails) : decryptRailFence(input, rails));
            } catch (NumberFormatException ex) {
                txtOutput.setText("Error: Rail Fence requiere un número entero mayor a 1 como clave.");
            }
        });

        btnPlayfair.setOnAction(e -> {
            String key = txtKey.getText().trim();
            if (key.isEmpty() || !key.matches("[a-zA-Z]+")) {
                txtOutput.setText("Error: Playfair requiere una clave de solo letras.");
            } else {
                String input = txtInput.getText();
                txtOutput.setText(rbEncrypt.isSelected() ? encryptPlayfair(input, key) : decryptPlayfair(input, key));
            }
        });

        // 3. Layout Principal
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(lblInput, txtInput, lblKey, txtKey, modeBox, buttonBox, lblOutput, txtOutput);

        // 4. Configuración de la Ventana
        Scene scene = new Scene(root, 700, 550);
        primaryStage.setTitle("Laboratorio de Criptografía Clásica - Cifrado y Descifrado");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // ==========================================
    // MÉTODOS DE CIFRADO Y DESCIFRADO
    // ==========================================

    // --- CÉSAR ---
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

    private String decryptCaesar(String text, int shift) {
        // Descifrar en César es equivalente a cifrar con el desplazamiento negativo
        return encryptCaesar(text, 26 - (shift % 26));
    }

    // --- ATBASH ---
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
        return result.toString(); // Descifrar es llamar a esta misma función
    }

    // --- VIGENÈRE ---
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

    private String decryptVigenere(String text, String key) {
        StringBuilder result = new StringBuilder();
        key = key.toUpperCase();
        int keyIndex = 0;
        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                int shift = key.charAt(keyIndex % key.length()) - 'A';
                // Restamos el desplazamiento en lugar de sumar
                result.append((char) ((c - base - shift + 26) % 26 + base));
                keyIndex++;
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    // --- RAIL FENCE ---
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

    private String decryptRailFence(String cipher, int rails) {
        if (cipher.isEmpty()) return "";

        // 1. Crear matriz para marcar posiciones
        char[][] matrix = new char[rails][cipher.length()];
        for (int r = 0; r < rails; r++) Arrays.fill(matrix[r], '\n');

        int row = 0;
        boolean down = true;
        for (int i = 0; i < cipher.length(); i++) {
            matrix[row][i] = '*'; // Marcador de posición
            if (row == 0) down = true;
            else if (row == rails - 1) down = false;
            row += down ? 1 : -1;
        }

        // 2. Rellenar la matriz con el texto cifrado
        int index = 0;
        for (int r = 0; r < rails; r++) {
            for (int c = 0; c < cipher.length(); c++) {
                if (matrix[r][c] == '*' && index < cipher.length()) {
                    matrix[r][c] = cipher.charAt(index++);
                }
            }
        }

        // 3. Leer la matriz en zig-zag para descifrar
        StringBuilder result = new StringBuilder();
        row = 0;
        down = true;
        for (int i = 0; i < cipher.length(); i++) {
            result.append(matrix[row][i]);
            if (row == 0) down = true;
            else if (row == rails - 1) down = false;
            row += down ? 1 : -1;
        }
        return result.toString();
    }

    // --- PLAYFAIR ---
    private String encryptPlayfair(String text, String key) {
        return processPlayfair(text, key, true);
    }

    private String decryptPlayfair(String text, String key) {
        return processPlayfair(text, key, false);
    }

    private String processPlayfair(String text, String key, boolean encrypt) {
        key = key.toUpperCase().replaceAll("[^A-Z]", "").replace("J", "I");
        String cleanText = text.toUpperCase().replaceAll("[^A-Z]", "").replace("J", "I");

        // Construir matriz 5x5
        StringBuilder keyMatrixStr = new StringBuilder();
        boolean[] used = new boolean[26];
        used['J' - 'A'] = true;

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

        // Preparar texto (solo para cifrado, para descifrado tomamos el texto tal cual)
        StringBuilder preparedText = new StringBuilder();
        if (encrypt) {
            for (int i = 0; i < cleanText.length(); i++) {
                preparedText.append(cleanText.charAt(i));
                if (i < cleanText.length() - 1 && cleanText.charAt(i) == cleanText.charAt(i + 1)) {
                    preparedText.append('X');
                }
            }
            if (preparedText.length() % 2 != 0) preparedText.append('X');
        } else {
            preparedText.append(cleanText);
        }

        // Procesar por pares
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < preparedText.length() - 1; i += 2) {
            char a = preparedText.charAt(i);
            char b = preparedText.charAt(i + 1);
            int[] posA = findPosition(matrix, a);
            int[] posB = findPosition(matrix, b);

            int shift = encrypt ? 1 : 4; // Avanzar 1 (cifrar) o retroceder 1 (+4 mod 5 es lo mismo que -1)

            if (posA[0] == posB[0]) { // Misma fila
                result.append(matrix[posA[0]][(posA[1] + shift) % 5]);
                result.append(matrix[posB[0]][(posB[1] + shift) % 5]);
            } else if (posA[1] == posB[1]) { // Misma columna
                result.append(matrix[(posA[0] + shift) % 5][posA[1]]);
                result.append(matrix[(posB[0] + shift) % 5][posB[1]]);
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