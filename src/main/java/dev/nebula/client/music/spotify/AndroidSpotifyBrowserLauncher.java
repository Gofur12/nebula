package dev.nebula.client.music.spotify;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.Objects;

/**
 * Android browser bridge for Spotify OAuth. Android types are resolved only
 * when invoked so this adapter remains compilable on the Java 21 desktop CI.
 *
 * <p>The host must supply the active Android Context; this class never tries
 * to discover or retain a launcher Activity globally.</p>
 */
public final class AndroidSpotifyBrowserLauncher implements SpotifyOAuthCoordinator.BrowserLauncher {
    private static final String ACTION_VIEW = "android.intent.action.VIEW";
    private static final int FLAG_ACTIVITY_NEW_TASK = 0x10000000;

    private final Object context;
    private final AndroidBridge bridge;

    public AndroidSpotifyBrowserLauncher(Object context) {
        this(context, new ReflectiveAndroidBridge());
    }

    /** Injectable bridge keeps Android intent behavior contract-testable on a desktop JVM. */
    public AndroidSpotifyBrowserLauncher(Object context, AndroidBridge bridge) {
        this.context = Objects.requireNonNull(context, "Android context");
        this.bridge = Objects.requireNonNull(bridge, "Android bridge");
    }

    @Override
    public void open(URI authorizationUri) throws Exception {
        Objects.requireNonNull(authorizationUri, "authorizationUri");
        if (!"https".equalsIgnoreCase(authorizationUri.getScheme())
                || !"accounts.spotify.com".equalsIgnoreCase(authorizationUri.getHost())
                || !"/authorize".equals(authorizationUri.getPath())
                || authorizationUri.getUserInfo() != null
                || authorizationUri.getFragment() != null
                || authorizationUri.getRawQuery() == null) {
            throw new IllegalArgumentException("Only Spotify's HTTPS authorization endpoint can be opened");
        }
        Object intent = bridge.createViewIntent(authorizationUri.toASCIIString());
        if (intent == null) {
            throw new IllegalStateException("Android bridge returned a null VIEW intent");
        }
        bridge.addNewTaskFlag(intent);
        bridge.startActivity(context, intent);
    }

    public interface AndroidBridge {
        Object createViewIntent(String uri) throws Exception;
        void addNewTaskFlag(Object intent) throws Exception;
        void startActivity(Object context, Object intent) throws Exception;
    }

    private static final class ReflectiveAndroidBridge implements AndroidBridge {
        @Override
        public Object createViewIntent(String uri) throws Exception {
            Class<?> androidUri = Class.forName("android.net.Uri");
            Object parsedUri = androidUri.getMethod("parse", String.class).invoke(null, uri);
            Class<?> intentClass = Class.forName("android.content.Intent");
            Constructor<?> constructor = intentClass.getConstructor(String.class, androidUri);
            return constructor.newInstance(ACTION_VIEW, parsedUri);
        }

        @Override
        public void addNewTaskFlag(Object intent) throws Exception {
            intent.getClass().getMethod("addFlags", int.class)
                    .invoke(intent, FLAG_ACTIVITY_NEW_TASK);
        }

        @Override
        public void startActivity(Object context, Object intent) throws Exception {
            Method start = null;
            for (Method method : context.getClass().getMethods()) {
                if ("startActivity".equals(method.getName())
                        && method.getParameterCount() == 1
                        && method.getParameterTypes()[0].isInstance(intent)) {
                    start = method;
                    break;
                }
            }
            if (start == null) {
                throw new NoSuchMethodException("Android Context.startActivity(Intent) is unavailable");
            }
            try {
                start.invoke(context, intent);
            } catch (java.lang.reflect.InvocationTargetException failure) {
                Throwable cause = failure.getCause();
                if (cause instanceof Exception exception) throw exception;
                if (cause instanceof Error error) throw error;
                throw new IllegalStateException("Android could not launch Spotify authorization", cause);
            }
        }
    }
}
