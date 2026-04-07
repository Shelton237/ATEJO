package cm.eureka.academicyearservice.helper;

import java.util.UUID;

public class Helper {
    public static String generatePassword() {
        String password = UUID.randomUUID().toString();
        return password.split("-", 2)[0].toUpperCase();
    }
}
