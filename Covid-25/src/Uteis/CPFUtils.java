package Uteis;

import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;

public class CPFUtils {
    
    public static void addMask(TextField textField) {

        textField.addEventFilter(KeyEvent.KEY_TYPED, event -> {
            if (!"0123456789".contains(event.getCharacter())) {
                event.consume();
                return;
            }

            if (textField.getText().length() >= 14) {
                event.consume();
                return;
            }

            int caretPos = textField.getCaretPosition();
            String text = textField.getText();
            
            if (caretPos == 3 || caretPos == 7) {
                textField.setText(text + ".");
                textField.positionCaret(caretPos + 1);
            } else if (caretPos == 11) {
                textField.setText(text + "-");
                textField.positionCaret(caretPos + 1);
            }
        });
    }
    
    public static String getPlainText(String formattedCpf) {
        return formattedCpf.replaceAll("[^0-9]", "");
    }

    public static boolean isValidCPF(String formattedCpf) {

        if (formattedCpf.length() != 14 || formattedCpf == null) 
            return false;

        else 
            for(int i = 0; i < 14; i++)  {
                if(i == 3 || i == 7) {
                    if(formattedCpf.charAt(i) != '.')
                        return false;
                }
                else if(i == 11) {
                    if(formattedCpf.charAt(i) != '-')
                        return false;
                }
                else if(!Character.isDigit(formattedCpf.charAt(i)))
                    return false;
            }

        return true;
    }

    public static boolean isValidCPFPart(String cpfPart) {
        if (cpfPart == null || cpfPart.isEmpty()) {
            return false;
        }

        for (int i = 0; i < cpfPart.length(); i++) {
            char c = cpfPart.charAt(i);
            
            if (i == 3 || i == 7) {
                if (c != '.') {
                    return false;
                }
            } 
            else if (i == 11) {
                if (c != '-') {
                    return false;
                }
            } 
            else if (!Character.isDigit(c)) {
                return false;
            }
        }
        
        return true;
    }
    

    public static String formatCPF(String cpf) {
        
        if (cpf.length() != 11) {
            return cpf; 
        }
        return String.format("%s.%s.%s-%s", 
            cpf.substring(0, 3),
            cpf.substring(3, 6),
            cpf.substring(6, 9),
            cpf.substring(9));
    }
}