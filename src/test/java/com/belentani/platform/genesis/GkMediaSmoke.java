package com.belentani.platform.genesis;
import java.nio.file.*;
public final class GkMediaSmoke {
    public static void main(String[] args) throws Exception {
        if (GkMedia.pcmBytes(48000L*300,2,24)!=86400000L) throw new AssertionError("PCM");
        if (GkMedia.textureBytes(2,2,4,true)!=20) throw new AssertionError("mips");
        Path dir=Files.createTempDirectory("gk-test");
        Path p=dir.resolve("asset.bin");
        try {
            Files.writeString(p,"abc");
            var a=GkMedia.inspect(dir,Path.of("asset.bin"));
            if(a.bytes()!=3 || !a.sha256().equals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad")) throw new AssertionError("hash");
            try { GkMedia.inspect(dir,Path.of("../outside")); throw new AssertionError("escape"); }
            catch(java.io.IOException expected) {}
            System.out.println("GK Java: 4 checks passed");
        } finally { Files.deleteIfExists(p); Files.deleteIfExists(dir); }
    }
}
