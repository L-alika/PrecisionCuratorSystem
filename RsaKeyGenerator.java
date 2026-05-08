import me.zhengjie.utils.RsaUtils;

public class RsaKeyGenerator {
    public static void main(String[] args) throws Exception {
        System.out.println("=== Generating new RSA key pair ===\n");
        RsaUtils.RsaKeyPair keyPair = RsaUtils.generateKeyPair();
        
        System.out.println("PUBLIC KEY (for frontend):");
        System.out.println(keyPair.getPublicKey());
        System.out.println("\nPRIVATE KEY (for application.yml):");
        System.out.println(keyPair.getPrivateKey());
    }
}
