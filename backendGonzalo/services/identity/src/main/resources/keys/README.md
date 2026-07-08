# Claves de firma JWT (RS256)

El Identity service firma los access tokens con una clave privada RSA y publica la pública en
`GET /oauth2/jwks`. **Estas claves NO están en el repo** (la privada nunca debe commitearse).

Antes de levantar el Identity service, generá el par en esta carpeta (`private.pem` + `public.pem`).

## Opción A — OpenSSL
```bash
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out private.pem
openssl rsa -pubout -in private.pem -out public.pem
```

## Opción B — Java (single-file, sin OpenSSL)
Guardá esto como `GenKeys.java`, corré `java GenKeys.java` y pegá cada bloque en `private.pem` y `public.pem`:
```java
import java.security.*;
import java.util.Base64;

public class GenKeys {
    public static void main(String[] args) throws Exception {
        KeyPairGenerator g = KeyPairGenerator.getInstance("RSA");
        g.initialize(2048);
        KeyPair kp = g.generateKeyPair();
        Base64.Encoder e = Base64.getMimeEncoder(64, "\n".getBytes());
        System.out.println("-----BEGIN PRIVATE KEY-----");
        System.out.println(e.encodeToString(kp.getPrivate().getEncoded()));
        System.out.println("-----END PRIVATE KEY-----");
        System.out.println("===== public.pem =====");
        System.out.println("-----BEGIN PUBLIC KEY-----");
        System.out.println(e.encodeToString(kp.getPublic().getEncoded()));
        System.out.println("-----END PUBLIC KEY-----");
    }
}
```

La privada queda en PKCS#8 (`-----BEGIN PRIVATE KEY-----`). Los nombres/ubicación se configuran en
`application.yml` bajo `laborar.jwt.private-key` / `laborar.jwt.public-key`.
