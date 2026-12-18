package com.bluemoon.bfms.web;

import com.bluemoon.bfms.fixture.H2Fixtures;
import com.bluemoon.bfms.model.ResidentDocument;
import com.bluemoon.bfms.repository.ResidentDocumentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.bluemoon.bfms.fixture.TestConstants.DEMO_PASSWORD;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Kiểm tra giới hạn multipart trên Tomcat thật cho BUG-S2-04d (US-002 AC4). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties =
        "spring.datasource.url=jdbc:h2:mem:resident_upload_limit;MODE=PostgreSQL")
@ActiveProfiles("test")
@Import(H2Fixtures.class)
class ResidentUploadLimitWebTest {
    private static final Pattern CSRF_INPUT = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"");
    private static final String BOUNDARY = "BlueMoonUploadBoundary";

    @TempDir
    static Path documentsDir;

    @LocalServerPort
    private int port;

    @Autowired
    private H2Fixtures fixtures;

    @Autowired
    private ResidentDocumentRepository documents;

    @DynamicPropertySource
    static void overrideStorage(DynamicPropertyRegistry registry) {
        registry.add("bluemoon.storage.resident-documents-dir", () -> documentsDir.toString());
    }

    @Test
    void oversizedFormUploadRedirectsWithFlashAndValidUploadsStillRequireCsrf() throws Exception {
        String username = fixtures.admin().getUsername();
        long residentId = fixtures.occupiedHousehold().headResident().getId();
        String residentPath = "/admin/residents/" + residentId;
        String editPath = residentPath + "/edit";
        String uploadPath = residentPath + "/documents";

        try (HttpClient client = HttpClient.newBuilder().cookieHandler(new CookieManager()).build()) {
            String loginCsrf = csrf(send(client, request("/login").GET().build()).body());
            HttpResponse<String> login = send(client, request("/login")
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(
                            "username=" + username + "&password=" + DEMO_PASSWORD + "&_csrf=" + loginCsrf))
                    .build());
            assertEquals(302, login.statusCode());

            HttpResponse<String> edit = send(client, request(editPath).GET().build());
            assertEquals(200, edit.statusCode());
            String token = csrf(edit.body());
            byte[] oversized = new byte[Math.toIntExact(ResidentDocument.MAX_FILE_SIZE_BYTES + 1)];

            HttpResponse<String> rejected = send(client, upload(uploadPath, token, oversized));
            assertEquals(302, rejected.statusCode());
            assertEquals(editPath, URI.create(rejected.headers().firstValue("Location").orElseThrow()).getPath());
            assertEquals(0, documents.countByResidentId(residentId));
            try (var storedFiles = Files.list(documentsDir)) {
                assertEquals(0, storedFiles.count());
            }

            HttpResponse<String> redirected = send(client, request(editPath).GET().build());
            assertTrue(redirected.body().contains("Dung lượng tệp vượt quá giới hạn tối đa 5 MB."));

            byte[] pdf = "%PDF-1.4\n%BlueMoon upload fixture\n".getBytes(StandardCharsets.US_ASCII);
            assertEquals(403, send(client, upload(uploadPath, "", pdf)).statusCode());
            assertEquals(0, documents.countByResidentId(residentId));
            assertEquals(302, send(client, upload(uploadPath, csrf(redirected.body()), pdf)).statusCode());
            assertEquals(1, documents.countByResidentId(residentId));
        }
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path));
    }

    private HttpRequest upload(String path, String token, byte[] file) {
        String fields = "--" + BOUNDARY + "\r\nContent-Disposition: form-data; name=\"_csrf\"\r\n\r\n"
                + token + "\r\n--" + BOUNDARY + "\r\nContent-Disposition: form-data; name=\"documentType\"\r\n\r\n"
                + "OTHER\r\n--" + BOUNDARY + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\"test.pdf\"\r\n"
                + "Content-Type: application/pdf\r\n\r\n";
        return request(path).header("Content-Type", "multipart/form-data; boundary=" + BOUNDARY)
                .POST(HttpRequest.BodyPublishers.concat(
                        HttpRequest.BodyPublishers.ofString(fields),
                        HttpRequest.BodyPublishers.ofByteArray(file),
                        HttpRequest.BodyPublishers.ofString("\r\n--" + BOUNDARY + "--\r\n")))
                .build();
    }

    private static String csrf(String html) {
        Matcher input = CSRF_INPUT.matcher(html);
        assertTrue(input.find(), "Form should contain a CSRF token");
        return input.group(1);
    }

    private static HttpResponse<String> send(HttpClient client, HttpRequest request) throws Exception {
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
