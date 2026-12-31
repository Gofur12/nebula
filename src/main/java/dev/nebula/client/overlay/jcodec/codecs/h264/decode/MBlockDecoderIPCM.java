// Vendored from JCodec (BSD), see META-INF/licenses/jcodec-LICENSE.
package dev.nebula.client.overlay.jcodec.codecs.h264.decode;

import static dev.nebula.client.overlay.jcodec.codecs.h264.decode.MBlockDecoderUtils.collectPredictors;
import static dev.nebula.client.overlay.jcodec.codecs.h264.decode.MBlockDecoderUtils.saveVectIntra;

import dev.nebula.client.overlay.jcodec.codecs.h264.decode.aso.Mapper;
import dev.nebula.client.overlay.jcodec.common.model.Picture;

/**
 * A decoder for Intra PCM macroblocks
 * 
 * @author The JCodec project
 */
public class MBlockDecoderIPCM {
    private Mapper mapper;
    private DecoderState s;

    public MBlockDecoderIPCM(Mapper mapper,  DecoderState decoderState) {
        this.mapper = mapper;
        this.s = decoderState;
    }

    public void decode(MBlock mBlock, Picture mb) {
        int mbX = mapper.getMbX(mBlock.mbIdx);
        collectPredictors(s, mb, mbX);
        saveVectIntra(s, mapper.getMbX(mBlock.mbIdx));
    }
}
