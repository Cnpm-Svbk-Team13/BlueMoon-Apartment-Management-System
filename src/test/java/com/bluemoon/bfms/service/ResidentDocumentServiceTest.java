package com.bluemoon.bfms.service;

import com.bluemoon.bfms.dto.ResidentDocumentView;
import com.bluemoon.bfms.exception.ResidentNotFoundException;
import com.bluemoon.bfms.model.AuditLog;
import com.bluemoon.bfms.model.DocumentType;
import com.bluemoon.bfms.model.Resident;
import com.bluemoon.bfms.model.ResidentDocument;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.ResidentDocumentRepository;
import com.bluemoon.bfms.repository.ResidentRepository;
import com.bluemoon.bfms.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Kiểm thử đơn vị cho {@link ResidentDocumentService} (US-002 AC 4, NFR-02,
 * BE-S2-03, #P17/QA-S2-01).
 */
@ExtendWith(MockitoExtension.class)
class ResidentDocumentServiceTest {
    @TempDir
    Path tempDir;

    @Mock private ResidentRepository residentRepository;
    @Mock private ResidentDocumentRepository documentRepository;
    @Mock private UserRepository userRepository;
    @Mock private AuditLogRepository auditLogRepository;

    private ResidentDocumentService service;
    private Resident resident;
    private User actor;

    @BeforeEach
    void setUp() {
        service = new ResidentDocumentService(
                residentRepository, documentRepository, userRepository, auditLogRepository, tempDir);
        resident = mock(Resident.class);
        lenient().when(resident.getId()).thenReturn(50L);
        actor = mock(User.class);
        lenient().when(actor.getId()).thenReturn(1L);
        lenient().when(actor.getUsername()).thenReturn("admin");
        lenient().when(userRepository.findById(1L)).thenReturn(Optional.of(actor));
    }

    @Test
    void uploadAndLoadValidPdfAtExact5MbLimitSanitizesFilename() throws IOException {
        byte[] pdf5Mb = new byte[(int) ResidentDocumentService.MAX_FILE_SIZE_BYTES];
        pdf5Mb[0] = '%';
        pdf5Mb[1] = 'P';
        pdf5Mb[2] = 'D';
        pdf5Mb[3] = 'F';
        pdf5Mb[4] = '-';

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "../../hop-dong-thue.pdf",
                "application/pdf",
                pdf5Mb);

        when(residentRepository.findByIdWithDetails(50L)).thenReturn(Optional.of(resident));
        when(documentRepository.save(any(ResidentDocument.class))).thenAnswer(inv -> {
            ResidentDocument doc = spy((ResidentDocument) inv.getArgument(0));
            when(doc.getId()).thenReturn(101L);
            return doc;
        });

        ResidentDocumentView view = service.uploadDocument(
                50L, DocumentType.RENTAL_CONTRACT, file, 1L, "127.0.0.1");

        assertEquals(101L, view.id());
        assertEquals("hop-dong-thue.pdf", view.originalFilename());
        assertEquals("application/pdf", view.contentType());
        assertEquals(ResidentDocumentService.MAX_FILE_SIZE_BYTES, view.fileSizeBytes());
        assertEquals("admin", view.uploadedByUsername());

        ArgumentCaptor<ResidentDocument> savedCaptor = ArgumentCaptor.forClass(ResidentDocument.class);
        verify(documentRepository).save(savedCaptor.capture());
        String storedFilename = savedCaptor.getValue().getStoredFilename();
        assertTrue(storedFilename.endsWith(".pdf"));
        assertFalse(storedFilename.contains("/"));
        assertFalse(storedFilename.contains("\\"));
        assertTrue(Files.exists(tempDir.resolve(storedFilename)));
        verify(auditLogRepository).save(any(AuditLog.class));

        when(documentRepository.findByIdAndResidentId(101L, 50L))
                .thenReturn(Optional.of(savedCaptor.getValue()));
        ResidentDocumentService.LoadedDocument loaded = service.loadDocument(50L, 101L);
        assertEquals("hop-dong-thue.pdf", loaded.originalFilename());
        assertTrue(loaded.resource().exists());
    }

    @Test
    void uploadAcceptsValidJpegPngAndWebpSignatures() {
        when(residentRepository.findByIdWithDetails(50L)).thenReturn(Optional.of(resident));
        when(documentRepository.save(any(ResidentDocument.class))).thenAnswer(inv -> inv.getArgument(0));

        MockMultipartFile jpeg = new MockMultipartFile(
                "file", "front.jpg", "image/jpeg",
                new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0});
        MockMultipartFile png = new MockMultipartFile(
                "file", "back.png", "image/png",
                new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A});
        MockMultipartFile webp = new MockMultipartFile(
                "file", "contract.webp", "image/webp",
                new byte[]{'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P'});

        assertEquals("image/jpeg",
                service.uploadDocument(50L, DocumentType.CCCD_FRONT, jpeg, 1L, null).contentType());
        assertEquals("image/png",
                service.uploadDocument(50L, DocumentType.CCCD_BACK, png, 1L, null).contentType());
        assertEquals("image/webp",
                service.uploadDocument(50L, DocumentType.OTHER, webp, 1L, null).contentType());
    }

    @Test
    void uploadRejectsEmptyOversizedDisallowedMimeOrSpoofedContent() {
        MockMultipartFile empty = new MockMultipartFile("file", "empty.pdf", "application/pdf", new byte[0]);
        assertThrows(IllegalArgumentException.class,
                () -> service.uploadDocument(50L, DocumentType.OTHER, empty, 1L, null));

        MockMultipartFile oversized = new MockMultipartFile(
                "file", "big.pdf", "application/pdf",
                new byte[(int) ResidentDocumentService.MAX_FILE_SIZE_BYTES + 1]);
        assertThrows(IllegalArgumentException.class,
                () -> service.uploadDocument(50L, DocumentType.OTHER, oversized, 1L, null));

        MockMultipartFile disallowedMime = new MockMultipartFile(
                "file", "script.exe", "application/x-msdownload", "MZ".getBytes());
        assertThrows(IllegalArgumentException.class,
                () -> service.uploadDocument(50L, DocumentType.OTHER, disallowedMime, 1L, null));

        MockMultipartFile spoofedPdf = new MockMultipartFile(
                "file", "fake.pdf", "application/pdf", "<html>not-pdf</html>".getBytes());
        assertThrows(IllegalArgumentException.class,
                () -> service.uploadDocument(50L, DocumentType.OTHER, spoofedPdf, 1L, null));

        MockMultipartFile validPng = new MockMultipartFile(
                "file", "ok.png", "image/png",
                new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A});
        when(residentRepository.findByIdWithDetails(50L)).thenReturn(Optional.of(resident));
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class,
                () -> service.uploadDocument(50L, DocumentType.CCCD_FRONT, validPng, 999L, null));
    }

    @Test
    void uploadCleansUpPhysicalFileWhenDatabaseSaveFails() throws IOException {
        byte[] pngBytes = new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
        MockMultipartFile png = new MockMultipartFile("file", "cccd.png", "image/png", pngBytes);
        when(residentRepository.findByIdWithDetails(50L)).thenReturn(Optional.of(resident));
        when(documentRepository.save(any(ResidentDocument.class)))
                .thenThrow(new IllegalStateException("DB constraint failure"));

        assertThrows(IllegalStateException.class,
                () -> service.uploadDocument(50L, DocumentType.CCCD_FRONT, png, 1L, null));

        try (var files = Files.list(tempDir)) {
            assertEquals(0, files.count(), "Tệp rác phải bị xóa khi lưu DB thất bại");
        }
    }

    @Test
    void getDocumentsAndLoadDocumentRejectMissingResidentOrIdorAccess() {
        when(residentRepository.existsById(999L)).thenReturn(false);
        assertThrows(ResidentNotFoundException.class, () -> service.getDocuments(999L));

        ResidentDocument doc = new ResidentDocument(
                resident, DocumentType.CCCD_FRONT, "front.png", "abc.png", "image/png", 1024L, actor);
        when(residentRepository.existsById(50L)).thenReturn(true);
        when(documentRepository.findAllByResidentIdOrderByUploadedAtDescIdDesc(50L))
                .thenReturn(List.of(doc));
        List<ResidentDocumentView> list = service.getDocuments(50L);
        assertEquals(1, list.size());
        assertEquals("admin", list.getFirst().uploadedByUsername());

        when(documentRepository.findByIdAndResidentId(101L, 999L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.loadDocument(999L, 101L));

        when(documentRepository.findByIdAndResidentId(101L, 50L)).thenReturn(Optional.of(doc));
        assertThrows(IllegalArgumentException.class, () -> service.loadDocument(50L, 101L));
    }

    @Test
    void uploadNormalizesImageJpgAndRejectsNullDocumentTypeOrOverlongIpAddress() {
        byte[] jpegBytes = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE1};
        MockMultipartFile jpgAlias = new MockMultipartFile("file", "photo.jpg", "image/jpg", jpegBytes);

        assertThrows(IllegalArgumentException.class,
                () -> service.uploadDocument(50L, null, jpgAlias, 1L, "127.0.0.1"));

        String overlongIp = "1".repeat(51);
        assertThrows(IllegalArgumentException.class,
                () -> service.uploadDocument(50L, DocumentType.CCCD_FRONT, jpgAlias, 1L, overlongIp));

        when(residentRepository.findByIdWithDetails(50L)).thenReturn(Optional.of(resident));
        when(documentRepository.save(any(ResidentDocument.class))).thenAnswer(inv -> inv.getArgument(0));

        ResidentDocumentView view = service.uploadDocument(
                50L, DocumentType.CCCD_FRONT, jpgAlias, 1L, "127.0.0.1");
        assertEquals("image/jpeg", view.contentType());
        assertEquals("photo.jpg", view.originalFilename());
    }
}
