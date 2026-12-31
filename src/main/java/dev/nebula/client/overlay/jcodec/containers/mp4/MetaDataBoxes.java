// Vendored from JCodec (BSD), see META-INF/licenses/jcodec-LICENSE.
package dev.nebula.client.overlay.jcodec.containers.mp4;

import dev.nebula.client.overlay.jcodec.containers.mp4.boxes.BitRateBox;
import dev.nebula.client.overlay.jcodec.containers.mp4.boxes.TextConfigBox;
import dev.nebula.client.overlay.jcodec.containers.mp4.boxes.URIBox;
import dev.nebula.client.overlay.jcodec.containers.mp4.boxes.URIInitBox;

/**
 * This class is part of JCodec ( www.jcodec.org ) This software is distributed
 * under FreeBSD License
 * 
 * @author The JCodec project
 * 
 */
public class MetaDataBoxes extends Boxes {
    public MetaDataBoxes() {
        mappings.put(URIBox.fourcc(), URIBox.class);
        mappings.put(URIInitBox.fourcc(), URIInitBox.class);
        mappings.put(BitRateBox.fourcc(), BitRateBox.class);
        mappings.put(TextConfigBox.fourcc(), TextConfigBox.class);
    }
}
