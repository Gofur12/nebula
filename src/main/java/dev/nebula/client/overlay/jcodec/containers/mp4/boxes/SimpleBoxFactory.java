// Vendored from JCodec (BSD), see META-INF/licenses/jcodec-LICENSE.
package dev.nebula.client.overlay.jcodec.containers.mp4.boxes;

import dev.nebula.client.overlay.jcodec.containers.mp4.Boxes;
import dev.nebula.client.overlay.jcodec.containers.mp4.IBoxFactory;
import dev.nebula.client.overlay.jcodec.containers.mp4.boxes.Box;
import dev.nebula.client.overlay.jcodec.containers.mp4.boxes.Header;
import dev.nebula.client.overlay.jcodec.platform.Platform;

public class SimpleBoxFactory implements IBoxFactory {
    private Boxes boxes;

    public SimpleBoxFactory(Boxes boxes) {
        this.boxes = boxes;
    }

    @Override
    public Box newBox(Header header) {
        Class<? extends Box> claz = boxes.toClass(header.getFourcc());
        if (claz == null)
            return new Box.LeafBox(header);
        Box box = Platform.newInstance(claz, new Object[] { header });
        return box;
    }

}
