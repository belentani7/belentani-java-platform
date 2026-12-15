package com.belentani.platform.genesis;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.nio.file.*;
import org.junit.jupiter.api.io.TempDir;
class GkMediaTest {
    @TempDir Path root;
    @Test void pcm() { assertEquals(86400000L, GkMedia.pcmBytes(48000L*300,2,24)); }
    @Test void renderScale() {
        assertEquals(1.0, GkMedia.renderScale(1920,1080,1.5,2073600), 1e-12);
        assertEquals(1.5, GkMedia.renderScale(640,480,1.5,2073600), 1e-12);
        assertThrows(IllegalArgumentException.class, () -> GkMedia.renderScale(0,1080,1.5,2073600));
        assertThrows(IllegalArgumentException.class, () -> GkMedia.renderScale(1920,1080,Double.NaN,2073600));
    }
    @Test void mipmaps() { assertEquals(20, GkMedia.textureBytes(2,2,4,true)); }
    @Test void overflow() { assertThrows(ArithmeticException.class, () -> GkMedia.pcmBytes(Long.MAX_VALUE,2,24)); }
    @Test void invalid() { assertThrows(IllegalArgumentException.class, () -> GkMedia.textureBytes(0,2,4,false)); }
    @Test void identity() throws Exception {
        Files.writeString(root.resolve("asset"),"abc");
        var asset=GkMedia.inspect(root,Path.of("asset"));
        assertEquals(3,asset.bytes());
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",asset.sha256());
        assertThrows(java.io.IOException.class,()->GkMedia.inspect(root,Path.of("../outside")));
    }

    @Test void compressedOddDimensions() {
        assertEquals(96, GkMedia.compressedTextureBytes(9, 5, 4, 4, 16, false));
        assertEquals(144, GkMedia.compressedTextureBytes(9, 5, 4, 4, 16, true));
    }
    @Test void compressedSmallMips() {
        assertEquals(24, GkMedia.compressedTextureBytes(4, 4, 4, 4, 8, true));
        assertEquals(16, GkMedia.compressedTextureBytes(1, 1, 6, 6, 16, true));
    }
    @Test void compressedInvalidOrOverflow() {
        assertThrows(IllegalArgumentException.class,
                () -> GkMedia.compressedTextureBytes(1, 1, 0, 4, 16, true));
        assertThrows(ArithmeticException.class,
                () -> GkMedia.compressedTextureBytes(Integer.MAX_VALUE, Integer.MAX_VALUE,
                        1, 1, Integer.MAX_VALUE, false));
    }
}
