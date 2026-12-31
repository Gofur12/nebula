// Vendored from JCodec (BSD), see META-INF/licenses/jcodec-LICENSE.
package dev.nebula.client.overlay.jcodec.containers.mp4.boxes;

import dev.nebula.client.overlay.jcodec.common.JCodecUtil2;
import dev.nebula.client.overlay.jcodec.common.io.NIOUtils;

import java.nio.ByteBuffer;

/**
 * This class is part of JCodec ( www.jcodec.org ) This software is distributed
 * under FreeBSD License
 * 
 * @author The JCodec project
 * 
 */
public class NameBox extends Box {
    private String name;

    public static String fourcc() {
        return "name";
    }

    public static NameBox createNameBox(String name) {
        NameBox box = new NameBox(new Header(fourcc()));
        box.name = name;
        return box;
    }

    public NameBox(Header header) {
        super(header);
    }

    public void parse(ByteBuffer input) {
        name = NIOUtils.readNullTermString(input);
    }

    protected void doWrite(ByteBuffer out) {
        out.put(JCodecUtil2.asciiString(name));
        out.putInt(0);
    }
    
    @Override
    public int estimateSize() {
        return 12 + JCodecUtil2.asciiString(name).length;
    }

    public String getName() {
        return name;
    }
}
