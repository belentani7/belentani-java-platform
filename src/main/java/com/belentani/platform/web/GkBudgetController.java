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
    @GetMapping("/texture")
    public Budget texture(@RequestParam int width, @RequestParam int height,
                          @RequestParam(defaultValue="4") int bpp,
                          @RequestParam(defaultValue="false") boolean mipmaps) {
        try { return new Budget(GkMedia.textureBytes(width, height, bpp, mipmaps)); }
        catch (IllegalArgumentException | ArithmeticException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid texture budget");
        }
    }
}
