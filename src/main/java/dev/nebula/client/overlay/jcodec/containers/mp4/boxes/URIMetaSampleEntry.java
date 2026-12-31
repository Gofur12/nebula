// Vendored from JCodec (BSD), see META-INF/licenses/jcodec-LICENSE.
package dev.nebula.client.overlay.jcodec.containers.mp4.boxes;

import java.nio.ByteBuffer;

public class URIMetaSampleEntry extends MetaDataSampleEntry {
    public URIMetaSampleEntry(Header atom) {
        super(atom);
    }

    public void parse(ByteBuffer input) {
        super.parse(input);
        parseExtensions(input);
    }

    protected void doWrite(ByteBuffer out) {
        super.doWrite(out);
        writeExtensions(out);
    }
}
