package com.assinaturapdf.pdf_sign.web;

import com.assinaturapdf.pdf_sign.pdf.PdfService;
import com.assinaturapdf.pdf_sign.storage.SessionStorageService;
import jakarta.servlet.http.HttpSession;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/pdf")
public class PdfController {

    private final SessionStorageService storage;
    private final PdfService pdf;

    public PdfController(SessionStorageService storage, PdfService pdf) {
        this.storage = storage;
        this.pdf = pdf;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> upload(@RequestPart("file") MultipartFile file, HttpSession session) throws IOException {
        if (!"application/pdf".equalsIgnoreCase(file.getContentType())) {
            throw new IllegalArgumentException("Envie um PDF válido.");
        }
        String id = storage.putPdf(session, file.getBytes());
        int pages = pdf.getPageCount(storage.getPdf(session, id));
        return Map.of("documentId", id, "pages", pages, "sessionTimeoutMinutes", session.getMaxInactiveInterval() / 60);
    }

    @GetMapping("/{id}/pages/{page}")
    public ResponseEntity<byte[]> page(@PathVariable String id, @PathVariable int page,
                                       @RequestParam(defaultValue = "150") float dpi,
                                       HttpSession session) throws IOException {
        byte[] png = pdf.renderPageAsPng(storage.getPdf(session, id), page, dpi);
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(png);
    }

    @GetMapping("/{id}/pages/{page}/box")
    public Map<String, Object> pageBox(@PathVariable String id, @PathVariable int page, HttpSession session) throws IOException {
        PDRectangle box = pdf.getPageBox(storage.getPdf(session, id), page);
        return Map.of("width", box.getWidth(), "height", box.getHeight());
    }

    @PostMapping(value = "/{id}/sign", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> sign(@PathVariable String id,
                                       @RequestParam int pageIndex,
                                       @RequestParam float x, @RequestParam float y,
                                       @RequestParam float width, @RequestParam float height,
                                       @RequestPart("signature") MultipartFile signaturePng,
                                       HttpSession session) throws IOException {

        byte[] current = storage.getPdf(session, id);
        byte[] signed = pdf.overlaySignature(current, pageIndex, x, y, width, height, signaturePng.getBytes());

        storage.updatePdf(session, id, signed); // mantém na sessão enquanto não expira

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + id + "-signed.pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(signed.length)
                .body(signed);
    }
}
