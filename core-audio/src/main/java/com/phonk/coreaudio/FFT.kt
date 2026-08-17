package com.phonk.coreaudio

class FFT(private val size: Int) {
    private val real = FloatArray(size)
    private val imag = FloatArray(size)

    fun forward(samples: FloatArray) {
        require(samples.size == size) { "Sample size must match FFT size" }
        System.arraycopy(samples, 0, real, 0, size)
        imag.fill(0f)
        fft(real, imag, false)
    }

    fun magnitude(band: Int): Float {
        val re = real[band]
        val im = imag[band]
        return kotlin.math.sqrt(re * re + im * im)
    }

    fun magnitudes(): FloatArray {
        val out = FloatArray(size / 2)
        for (i in out.indices) {
            out[i] = magnitude(i)
        }
        return out
    }

    private fun fft(real: FloatArray, imag: FloatArray, invert: Boolean) {
        var n = size
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) {
                j = j xor bit
                bit = bit shr 1
            }
            j = j xor bit
            if (i < j) {
                var tmp = real[i]
                real[i] = real[j]
                real[j] = tmp
                tmp = imag[i]
                imag[i] = imag[j]
                imag[j] = tmp
            }
        }
        var len = 2
        while (len <= n) {
            val halfLen = len shr 1
            val angle = if (invert) 2.0 * Math.PI / len else -2.0 * Math.PI / len
            val wReal = kotlin.math.cos(angle).toFloat()
            val wImag = kotlin.math.sin(angle).toFloat()
            for (i in 0 until n step len) {
                var wr = 1f
                var wi = 0f
                for (k in i until i + halfLen) {
                    val idx1 = k
                    val idx2 = k + halfLen
                    val tr = wr * real[idx2] - wi * imag[idx2]
                    val ti = wr * imag[idx2] + wi * real[idx2]
                    real[idx2] = real[idx1] - tr
                    imag[idx2] = imag[idx1] - ti
                    real[idx1] = real[idx1] + tr
                    imag[idx1] = imag[idx1] + ti
                    val wTemp = wr * wReal - wi * wImag
                    wi = wr * wImag + wi * wReal
                    wr = wTemp
                }
            }
            len = len shl 1
        }
        if (invert) {
            for (i in 0 until n) {
                real[i] /= n
                imag[i] /= n
            }
        }
    }
}
