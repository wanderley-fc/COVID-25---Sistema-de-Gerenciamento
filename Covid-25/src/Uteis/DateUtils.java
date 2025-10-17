package Uteis;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javafx.util.StringConverter;
import javafx.scene.control.DatePicker;

public class DateUtils {

     public static LocalDate stringToLocalDate(String data) {
        if (data == null || data.trim().isEmpty()) {
            return null;
        }
        
        try {
            return LocalDate.parse(data, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e1) {
            try {
                return LocalDate.parse(data, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            } catch (DateTimeParseException e2) {
                return null;
            }
        }
    }

    public static void addMask(DatePicker datePicker) {
        datePicker.setConverter(new StringConverter<LocalDate>() {
            final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            
            @Override
            public String toString(LocalDate date) {
                return date != null ? formatter.format(date) : "";
            }
            
            @Override
            public LocalDate fromString(String string) {
                try {
                    return string != null && !string.isEmpty() 
                        ? LocalDate.parse(string, formatter) 
                        : null;
                } catch (Exception e) {
                    return null;
                }
            }
        });

        datePicker.getEditor().textProperty().addListener((obs, oldValue, newValue) -> {
            if (!newValue.matches("^\\d{0,2}(/\\d{0,2}(/\\d{0,4})?)?$")) {
                datePicker.getEditor().setText(oldValue);
            }
            
            if (newValue.length() == 2 && oldValue.length() == 1) {
                datePicker.getEditor().setText(newValue + "/");
            } else if (newValue.length() == 5 && oldValue.length() == 4) {
                datePicker.getEditor().setText(newValue + "/");
            }
        });
    }

    public static boolean isBeforeOrEqualToday(String data) { 
        LocalDate date = stringToLocalDate(data);
        if (date == null) {
            return false;
        }
        return date.isBefore(LocalDate.now()) || date.isEqual(LocalDate.now());
    }

    public static int getIdadeLocalDate(LocalDate dataNascimento) {
        return Period.between(dataNascimento, LocalDate.now()).getYears();
    }

    public static int getIdade(String dataNascimento) {
        LocalDate dataNasc = stringToLocalDate(dataNascimento);
        if (dataNasc == null) {
            return -1;
        }
        return Period.between(dataNasc, LocalDate.now()).getYears();
    }

    public static boolean isValidDate(String data) {
        if (data == null || data.trim().isEmpty()) {
            return false;
        }

        try {
            if (data.length() == 10 && data.charAt(2) == '/' && data.charAt(5) == '/') {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);
                LocalDate.parse(data, formatter);
                return true;
            }
            else if (data.length() == 10 && data.charAt(4) == '-' && data.charAt(7) == '-') {
                DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE
                    .withResolverStyle(ResolverStyle.STRICT);
                LocalDate.parse(data, formatter);
                return true;
            }
        } catch (DateTimeParseException e) {
            return false;
        }
        
        return false;
    }

    public static boolean isValidTestDate(String dataTeste, String dataNascimento) {
        LocalDate testDate = stringToLocalDate(dataTeste);
        LocalDate birthDate = stringToLocalDate(dataNascimento);
        
        if (testDate == null || birthDate == null) {
            return false;
        }
        
        LocalDate today = LocalDate.now();
        return !testDate.isBefore(birthDate) && !testDate.isAfter(today);
    }

    public static String formatDate(String data) //yyyy-mm-dd 
    {
        
        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        try {
            LocalDate date = LocalDate.parse(data, inputFormatter);
            return date.format(outputFormatter);

        } catch (DateTimeParseException e) {
            return null; 
        }
    }
    
}