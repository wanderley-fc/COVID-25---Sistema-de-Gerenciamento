package Uteis;

import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import java.util.List;
import java.util.Arrays;

public class NameUtils {

    private static final List<String> ESTADOS_BRASILEIROS = Arrays.asList(
        "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", 
        "MA", "MT", "MS", "MG", "PA", "PB", "PR", "PE", "PI", 
        "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO"
    );

     public static boolean isValidEstado(String siglaEstado) {
        if (siglaEstado == null || siglaEstado.length() != 2) {
            return false;
        }

        String siglaNormalizada = siglaEstado.toUpperCase().trim();

        return ESTADOS_BRASILEIROS.contains(siglaNormalizada);
    }
    
    public static void addMask(TextField textField, int max) {
        textField.addEventFilter(KeyEvent.KEY_TYPED, event -> {
            String inputChar = event.getCharacter();
            
            if (!inputChar.matches("[a-zA-ZáàâãéèêíïóôõöúçñÁÀÂÃÉÈÊÍÏÓÔÕÖÚÇÑ \\-]")) {
                event.consume();
                return;
            }

            if (textField.getText().length() >= max) {
                event.consume();
                return;
            }
        }); 
    } 

    public static boolean isValidName(String name, int max) {
        if(name.length() > max || name.trim().isEmpty() || name == null)
            return false;

        return name.matches("^[a-zA-ZáàâãéèêíïóôõöúçñÁÀÂÃÉÈÊÍÏÓÔÕÖÚÇÑ \\-]+$");
    }
}