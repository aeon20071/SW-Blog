package com.sw.blog;

import com.sw.blog.util.UploadGuard;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.*;

/** v3.6.0 P0 上传安全单元测试 */
class UploadGuardTest {

    private static final byte[] PNG_MAGIC = new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private static final byte[] JPEG_MAGIC = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0};

    @Test
    void rejectsMissingOrDangerousExtension() {
        assertThrows(UploadGuard.UploadRejectedException.class, () -> UploadGuard.safeExtension(null));
        assertThrows(UploadGuard.UploadRejectedException.class, () -> UploadGuard.safeExtension("noext"));
        assertThrows(UploadGuard.UploadRejectedException.class, () -> UploadGuard.safeExtension(".hidden"));
        assertThrows(UploadGuard.UploadRejectedException.class, () -> UploadGuard.safeExtension("a.jsp"));
        assertThrows(UploadGuard.UploadRejectedException.class, () -> UploadGuard.safeExtension("a.html"));
        assertThrows(UploadGuard.UploadRejectedException.class, () -> UploadGuard.safeExtension("a.svg"));
        assertThrows(UploadGuard.UploadRejectedException.class, () -> UploadGuard.safeExtension("a.png.exe"));
    }

    @Test
    void sanitizesWindowsPath() {
        assertEquals("png", UploadGuard.safeExtension("C:\\fakepath\\..\\photo.PNG"));
        assertEquals("jpeg", UploadGuard.safeExtension("C:/tmp/x.jpeg"));
    }

    @Test
    void validatesMagicNumbers() {
        assertDoesNotThrow(() -> UploadGuard.validateMagic(PNG_MAGIC, "png"));
        assertDoesNotThrow(() -> UploadGuard.validateMagic(JPEG_MAGIC, "jpg"));
        assertThrows(UploadGuard.UploadRejectedException.class,
                () -> UploadGuard.validateMagic("<?jsp code".getBytes(), "png"));
        assertThrows(UploadGuard.UploadRejectedException.class,
                () -> UploadGuard.validateMagic(PNG_MAGIC, "gif"));
    }

    @Test
    void rejectsDisguisedScriptAndOversizedFile() {
        MockMultipartFile disguised = new MockMultipartFile(
                "file", "shell.png", "image/png", "<?xml version=\"1.0\"?><jsp:root/>".getBytes());
        UploadGuard.UploadRejectedException e = assertThrows(UploadGuard.UploadRejectedException.class,
                () -> UploadGuard.validate(disguised));
        assertTrue(e.getMessage().contains("格式不符"));

        byte[] big = new byte[(int) UploadGuard.MAX_FILE_SIZE + 1];
        MockMultipartFile oversized = new MockMultipartFile("file", "big.png", "image/png", big);
        assertThrows(UploadGuard.UploadRejectedException.class, () -> UploadGuard.validate(oversized));
    }

    @Test
    void rejectsBadMimeAndEmptyFile() {
        assertThrows(UploadGuard.UploadRejectedException.class,
                () -> UploadGuard.validateContentType("text/html"));
        assertDoesNotThrow(() -> UploadGuard.validateContentType("image/png;charset=utf-8"));
        UploadGuard.UploadRejectedException e = assertThrows(UploadGuard.UploadRejectedException.class,
                () -> UploadGuard.validate(new MockMultipartFile("file", "x.png", "image/png", new byte[0])));
        assertTrue(e.getMessage().contains("不能为空"));
    }

    @Test
    void generatedNameIsSafe() {
        String name = UploadGuard.newFileName("png");
        assertTrue(name.matches("^\\d{8}_\\d{6}_[0-9a-f]{12}\\.png$"), name);
        assertFalse(name.contains(".."));
        assertFalse(name.contains("/"));
    }
}
