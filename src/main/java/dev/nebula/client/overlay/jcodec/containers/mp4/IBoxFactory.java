// Vendored from JCodec (BSD), see META-INF/licenses/jcodec-LICENSE.
package dev.nebula.client.overlay.jcodec.containers.mp4;

import dev.nebula.client.overlay.jcodec.containers.mp4.boxes.Box;
import dev.nebula.client.overlay.jcodec.containers.mp4.boxes.Header;

public interface IBoxFactory {

    Box newBox(Header header);
}