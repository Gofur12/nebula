// Vendored from JCodec (BSD), see META-INF/licenses/jcodec-LICENSE.
package dev.nebula.client.overlay.jcodec.common.logging;

public interface LogSink {
    void postMessage(Message msg);
}