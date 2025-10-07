package Security;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordUtil {
  public static byte[] getSalt() { //----------> rastgele salt üretir
	  SecureRandom sr = new SecureRandom();
	  byte[] salt = new byte[16];
	  sr.nextBytes(salt);
	  return salt;
  }

  public static String hashPassword(String password,byte[] salt) throws Exception{
	  PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt,65536, 256);
	  SecretKeyFactory skf =  SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
	  byte[] hash = skf.generateSecret(spec).getEncoded();
	  return Base64.getEncoder().encodeToString(hash);
	  
  }
  public static String saltToString(byte[] salt) {
	  return Base64.getEncoder().encodeToString(salt);
	  
  }
  public static byte[] stringToSalt(String saltStr) {
	  return Base64.getDecoder().decode(saltStr);
  }
    
}
