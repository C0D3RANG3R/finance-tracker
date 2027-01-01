import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;

// Run from backend/ with: java tools/GenerateKeys.java
public class GenerateKeys {

    public static void main(String[] args) throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair pair = generator.generateKeyPair();
        Files.createDirectories(Path.of("keys"));
        write("keys/private.pem", "PRIVATE KEY", pair.getPrivate().getEncoded());
        write("keys/public.pem", "PUBLIC KEY", pair.getPublic().getEncoded());
        System.out.println("Keys written to keys/");
    }

    private static void write(String path, String type, byte[] der) throws Exception {
        String body = Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(der);
        Files.writeString(Path.of(path),
                "-----BEGIN " + type + "-----\n" + body + "\n-----END " + type + "-----\n");
    }
}
