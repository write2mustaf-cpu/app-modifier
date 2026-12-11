package brut.androlib.res.decoder

import java.io.InputStream
import java.io.OutputStream

class Res9patchStreamDecoder : ResStreamDecoder {

    override fun decode(input: InputStream, output: OutputStream) {
        input.copyTo(output)
    }
}
