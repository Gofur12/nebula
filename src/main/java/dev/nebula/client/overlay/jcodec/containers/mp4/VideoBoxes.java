// Vendored from JCodec (BSD), see META-INF/licenses/jcodec-LICENSE.
package dev.nebula.client.overlay.jcodec.containers.mp4;

import dev.nebula.client.overlay.jcodec.codecs.h264.mp4.AvcCBox;
import dev.nebula.client.overlay.jcodec.containers.mp4.boxes.CleanApertureExtension;
import dev.nebula.client.overlay.jcodec.containers.mp4.boxes.ColorExtension;
import dev.nebula.client.overlay.jcodec.containers.mp4.boxes.FielExtension;
import dev.nebula.client.overlay.jcodec.containers.mp4.boxes.GamaExtension;
import dev.nebula.client.overlay.jcodec.containers.mp4.boxes.PixelAspectExt;

public class VideoBoxes extends Boxes {
    public VideoBoxes() {
        mappings.put(PixelAspectExt.fourcc(), PixelAspectExt.class);
        mappings.put(AvcCBox.fourcc(), AvcCBox.class);
        mappings.put(ColorExtension.fourcc(), ColorExtension.class);
        mappings.put(GamaExtension.fourcc(), GamaExtension.class);
        mappings.put(CleanApertureExtension.fourcc(), CleanApertureExtension.class);
        mappings.put(FielExtension.fourcc(), FielExtension.class);
    }
}