import org.mindrot.jbcrypt.BCrypt;
import java.util.*;

public class BcryptServiceHandler implements BcryptService.Iface {

    @Override
    public java.util.List<java.lang.String> hashPassword(java.util.List<java.lang.String> password, short logRounds) throws IllegalArgument {
        if (password == null || password.isEmpty() || password.get(0) == null || password.get(0).length() == 0) {
            throw new IllegalArgument("Password cannot be empty");
        }
        String pw = password.get(0);
        if (logRounds < 4 || logRounds > 31) {
            throw new IllegalArgument("logRounds must be between 4 and 31");
        }
        String salt = BCrypt.gensalt((int) logRounds);
        String hashed = BCrypt.hashpw(pw, salt);
        return java.util.Collections.singletonList(hashed);
    }

    @Override
    public java.util.List<java.lang.Boolean> checkPassword(java.util.List<java.lang.String> password, java.util.List<java.lang.String> hash) throws IllegalArgument {
        if (password == null || password.isEmpty() || password.get(0) == null || password.get(0).length() == 0) {
            throw new IllegalArgument("Password cannot be empty");
        }
        if (hash == null || hash.isEmpty() || hash.get(0) == null || hash.get(0).length() == 0) {
            throw new IllegalArgument("Hashed password cannot be empty");
        }
        boolean ok = BCrypt.checkpw(password.get(0), hash.get(0));
        return java.util.Collections.singletonList(ok);
    }
}
