// Vendored from JCodec (BSD), see META-INF/licenses/jcodec-LICENSE.
package dev.nebula.client.overlay.jcodec.containers.mp4.boxes;

import java.nio.ByteBuffer;

import dev.nebula.client.overlay.jcodec.common.io.NIOUtils;

public class XMLMetaDataSampleEntry extends MetaDataSampleEntry {
    private String contentEncoding; // optional
    private String namespace;
    private String schemaLocation; // optional
    
    public XMLMetaDataSampleEntry(Header atom) {
        super(atom);
    }

    public void parse(ByteBuffer input) {
        super.parse(input);
        
        contentEncoding = NIOUtils.readNullTermString(input);
        namespace = NIOUtils.readNullTermString(input);
        schemaLocation = NIOUtils.readNullTermString(input);
        
        parseExtensions(input);
    }
    
    protected void doWrite(ByteBuffer out) {
       super.doWrite(out);
       
       NIOUtils.writeNullTermString(out, contentEncoding);
       NIOUtils.writeNullTermString(out, namespace);
       NIOUtils.writeNullTermString(out, schemaLocation);
       
       writeExtensions(out);
    }
}
