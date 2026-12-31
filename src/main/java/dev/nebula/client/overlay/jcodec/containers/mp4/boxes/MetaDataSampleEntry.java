// Vendored from JCodec (BSD), see META-INF/licenses/jcodec-LICENSE.
package dev.nebula.client.overlay.jcodec.containers.mp4.boxes;

public class MetaDataSampleEntry extends SampleEntry {
    protected short drefInd;

    public MetaDataSampleEntry(Header header) {
        super(header);
    }
}
