// Vendored from JCodec (BSD), see META-INF/licenses/jcodec-LICENSE.
package dev.nebula.client.overlay.jcodec.containers.mp4;

import dev.nebula.client.overlay.jcodec.containers.mp4.boxes.Box;
import dev.nebula.client.overlay.jcodec.containers.mp4.boxes.ChannelBox;
import dev.nebula.client.overlay.jcodec.containers.mp4.boxes.WaveExtension;

public class AudioBoxes extends Boxes {

    public AudioBoxes() {
        super();
        mappings.put(WaveExtension.fourcc(), WaveExtension.class);
        mappings.put(ChannelBox.fourcc(), ChannelBox.class);
        mappings.put("esds", Box.LeafBox.class);
    }
}