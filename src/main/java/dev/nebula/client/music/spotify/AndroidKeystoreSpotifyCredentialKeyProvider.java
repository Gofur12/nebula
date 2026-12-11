package dev.nebula.client.music.spotify;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.KeyStore;

/**
 * Device-bound AES key provider backed by Android Keystore.
 *
 * <p>Android classes are resolved reflectively so the common client source
 * remains compilable on a desktop JDK. On non-Android runtimes, or when the
 * Keystore cannot create/load a key, this provider fails closed.</p>
 */
public final class AndroidKeystoreSpotifyCredentialKeyProvider
        implements SpotifyCredentialKeyProvider {
    public static final String DEFAULT_ALIAS = "nebula.spotify.credentials.v1";

    private final String alias;

    public AndroidKeystoreSpotifyCredentialKeyProvider() {
        this(DEFAULT_ALIAS);
    }

    public AndroidKeystoreSpotifyCredentialKeyProvider(String alias) {
        if (alias == null || alias.isBlank()) {
            throw new IllegalArgumentException("Keystore alias must not be blank");
        }
        this.alias = alias;
    }

    @Override
    public synchronized SecretKey loadOrCreateKey() throws Exception {
        final KeyStore keyStore;
        try {
            keyStore = KeyStore.getInstance("AndroidKeyStore");
            keyStore.load(null);
        } catch (Exception unavailable) {
            throw new GeneralSecurityException(
                    "Android Keystore is unavailable on this runtime", unavailable);
        }

        Key existing = keyStore.getKey(alias, null);
        if (existing != null) {
            if (!(existing instanceof SecretKey secretKey)
                    || !"AES".equalsIgnoreCase(secretKey.getAlgorithm())) {
                throw new GeneralSecurityException("Stored Spotify Keystore entry is not an AES key");
            }
            return secretKey;
        }

        try {
            int purposes = androidConstant("PURPOSE_ENCRYPT")
                    | androidConstant("PURPOSE_DECRYPT");
            Class<?> builderType = Class.forName(
                    "android.security.keystore.KeyGenParameterSpec$Builder");
            Constructor<?> constructor = builderType.getConstructor(String.class, int.class);
            Object builder = constructor.newInstance(alias, purposes);
            invoke(builderType, builder, "setBlockModes", new Class<?>[]{String[].class},
                    (Object) new String[]{"GCM"});
            invoke(builderType, builder, "setEncryptionPaddings", new Class<?>[]{String[].class},
                    (Object) new String[]{"NoPadding"});
            invoke(builderType, builder, "setRandomizedEncryptionRequired",
                    new Class<?>[]{boolean.class}, true);
            invoke(builderType, builder, "setKeySize", new Class<?>[]{int.class}, 256);
            Object spec = builderType.getMethod("build").invoke(builder);

            KeyGenerator generator = KeyGenerator.getInstance("AES", "AndroidKeyStore");
            generator.init((java.security.spec.AlgorithmParameterSpec) spec);
            SecretKey created = generator.generateKey();
            if (created == null || !"AES".equalsIgnoreCase(created.getAlgorithm())) {
                throw new GeneralSecurityException("Android Keystore did not create an AES key");
            }
            return created;
        } catch (ReflectiveOperationException | java.security.ProviderException failure) {
            throw new GeneralSecurityException(
                    "Unable to create Spotify credential key in Android Keystore", failure);
        }
    }

    private static int androidConstant(String name) throws ReflectiveOperationException {
        Class<?> properties = Class.forName("android.security.keystore.KeyProperties");
        return properties.getField(name).getInt(null);
    }

    private static Object invoke(Class<?> type, Object target, String name,
                                 Class<?>[] parameterTypes, Object argument)
            throws ReflectiveOperationException {
        Method method = type.getMethod(name, parameterTypes);
        return method.invoke(target, argument);
    }
}
