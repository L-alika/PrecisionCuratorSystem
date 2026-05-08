import java.security.*;
import java.util.Base64;

public class GenerateKeys {
    public static void main(String[] args) throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(1024);
        KeyPair keyPair = keyPairGenerator.generateKeyPair();
        
        String publicKey = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
        String privateKey = Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());
        
        System.out.println("=== New RSA Key Pair Generated ===\n");
        System.out.println("PUBLIC KEY (for frontend encryption):");
        System.out.println(publicKey);
        System.out.println("\nPRIVATE KEY (for application.yml):");
        System.out.println(privateKey);
        System.out.println("\n=== Instructions ===");
        System.out.println("1. Update the private_key in application.yml with the PRIVATE KEY above");
        System.out.println("2. Update the frontend RSA public key with the PUBLIC KEY above");
        System.out.println("3. Restart the backend server");
        System.out.println("4. Clear browser cache and reload frontend");
    }
}
