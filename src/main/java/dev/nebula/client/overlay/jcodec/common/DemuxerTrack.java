// Vendored from JCodec (BSD), see META-INF/licenses/jcodec-LICENSE.
package dev.nebula.client.overlay.jcodec.common;

import dev.nebula.client.overlay.jcodec.common.model.Packet;

import java.io.IOException;

/**
 * This class is part of JCodec ( www.jcodec.org ) This software is distributed
 * under FreeBSD License
 * 
 * @author The JCodec project
 * 
 */
public interface DemuxerTrack {
    Packet nextFrame() throws IOException;
    
    DemuxerTrackMeta getMeta();
}
