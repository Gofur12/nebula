// Vendored from JCodec (BSD), see META-INF/licenses/jcodec-LICENSE.
package dev.nebula.client.overlay.jcodec.common;
import java.lang.IllegalStateException;
import java.lang.System;


import java.nio.ByteBuffer;

/**
 * This class is part of JCodec ( www.jcodec.org ) This software is distributed
 * under FreeBSD License
 * 
 * @author The JCodec project
 * 
 */
public class CodecMeta {
    private String fourcc;
    private ByteBuffer codecPrivate;

    public CodecMeta(String fourcc, ByteBuffer codecPrivate) {
        this.fourcc = fourcc;
        this.codecPrivate = codecPrivate;
    }
    
    public String getFourcc() {
        return fourcc;
    }
    
    public ByteBuffer getCodecPrivate() {
        return codecPrivate;
    }
}