package qrcodeapi;

import com.google.zxing.WriterException;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@org.springframework.web.bind.annotation.RestController
public class RestController {
    private final Map<String, MediaType> MEDIA_TYPES = Map.of(
            "png" , MediaType.IMAGE_PNG,
            "jpeg", MediaType.IMAGE_JPEG,
            "gif" , MediaType.IMAGE_GIF
    );

    enum ERROR {
        INVALID_CONTENTS, INVALID_SIZE, INVALID_CORRECTION_LEVEL, INVALID_TYPE
    }

    private final Map<ERROR, Map<String,String>> ERROR_TYPES = Map.of(
            ERROR.INVALID_CONTENTS, Map.of("error","Contents cannot be null or blank"),
            ERROR.INVALID_SIZE, Map.of("error","Image size must be between 150 and 350 pixels"),
            ERROR.INVALID_CORRECTION_LEVEL, Map.of("error","Permitted error correction levels are L, M, Q, H"),
            ERROR.INVALID_TYPE, Map.of("error","Only png, jpeg and gif image types are supported")
    );

    private final Map<String, ErrorCorrectionLevel> CORRECTION_LEVELS = Map.of(
            "L", ErrorCorrectionLevel.L,
            "M", ErrorCorrectionLevel.M,
            "Q", ErrorCorrectionLevel.Q,
            "H", ErrorCorrectionLevel.H
    );

    @GetMapping("api/health")
    public ResponseEntity<String> getHealth() {
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping("/api/qrcode")
    public ResponseEntity<?> getImage(@RequestParam(required = false) String contents, @RequestParam(required = false, defaultValue = "250") int size, @RequestParam(required = false, defaultValue = "L") String correction, @RequestParam(required = false, defaultValue = "png") String type) {

        if (contents == null || contents.isBlank()) {
            return ResponseEntity
                    .badRequest()
                    .body(ERROR_TYPES.get(ERROR.INVALID_CONTENTS));
        }

        if (size < 150 || size > 350) {
            return ResponseEntity
                    .badRequest()
                    .body(ERROR_TYPES.get(ERROR.INVALID_SIZE));
        }

        if(!CORRECTION_LEVELS.containsKey(correction)) {
            return ResponseEntity
                    .badRequest()
                    .body(ERROR_TYPES.get(ERROR.INVALID_CORRECTION_LEVEL));
        }

        if (!MEDIA_TYPES.containsKey(type)) {
            return ResponseEntity
                    .badRequest()
                    .body(ERROR_TYPES.get(ERROR.INVALID_TYPE));
        }

        QRCode qrCode = new QRCode();

        try {
            qrCode.generateQRCode(contents, size, CORRECTION_LEVELS.get(correction));
        } catch (WriterException ignored) {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("error", "QR Code generation failed"));
        }

        return ResponseEntity
                .ok()
                .contentType(MEDIA_TYPES.get(type))
                .body(qrCode.getQRCode());
    }
}
