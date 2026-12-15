package com.belentani.platform.web;
import com.belentani.platform.genesis.GkMedia;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/media-budget")
public class GkBudgetController {
    public record Budget(long bytes) {}
    @GetMapping("/pcm")
    public Budget pcm(@RequestParam long frames, @RequestParam int channels, @RequestParam int bits) {
        try { return new Budget(GkMedia.pcmBytes(frames, channels, bits)); }
        catch (IllegalArgumentException | ArithmeticException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid PCM budget");
        }
    }
    public record RenderScale(double scale) {}
    @GetMapping("/render")
    public RenderScale render(@RequestParam int width, @RequestParam int height,
                              @RequestParam(defaultValue="1.5") double dpr,
                              @RequestParam(defaultValue="2073600") long maxPixels) {
        try { return new RenderScale(GkMedia.renderScale(width, height, dpr, maxPixels)); }
        catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid render budget");
        }
    }
    @GetMapping("/texture")
    public Budget texture(@RequestParam int width, @RequestParam int height,
                          @RequestParam(defaultValue="4") int bpp,
                          @RequestParam(defaultValue="false") boolean mipmaps) {
        try { return new Budget(GkMedia.textureBytes(width, height, bpp, mipmaps)); }
        catch (IllegalArgumentException | ArithmeticException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid texture budget");
        }
    }

    @GetMapping("/texture-compressed")
    public Budget compressedTexture(@RequestParam int width, @RequestParam int height,
                                    @RequestParam(defaultValue="4") int blockWidth,
                                    @RequestParam(defaultValue="4") int blockHeight,
                                    @RequestParam(defaultValue="16") int bytesPerBlock,
                                    @RequestParam(defaultValue="false") boolean mipmaps) {
        try {
            return new Budget(GkMedia.compressedTextureBytes(width, height, blockWidth,
                    blockHeight, bytesPerBlock, mipmaps));
        } catch (IllegalArgumentException | ArithmeticException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid compressed texture budget");
        }
    }
}
