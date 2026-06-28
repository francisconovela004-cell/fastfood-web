package fastfood.security;

import org.springframework.security.crypto.password.PasswordEncoder;



public class LegacyPasswordEncoder implements PasswordEncoder {

    @Override
    public String encode(CharSequence rawPassword) {
        return PasswordUtil.hashPassword(rawPassword.toString());
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        return PasswordUtil.verify(rawPassword.toString(), encodedPassword);
    }
}
