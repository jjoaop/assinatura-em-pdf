package com.assinaturapdf.pdf_sign.storage;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class SessionStorageService {
    private static final String ATTR_DOCS = "PDF_DOCS"; // Map<String, byte[]>

    @SuppressWarnings("unchecked")
    private Map<String, byte[]> getDocsMap(HttpSession session) {
        Object m = session.getAttribute(ATTR_DOCS);
        if (m == null) {
            Map<String, byte[]> map = new HashMap<>();
            session.setAttribute(ATTR_DOCS, map);
            return map;
        }
        return (Map<String, byte[]>) m;
    }

    public String putPdf(HttpSession session, byte[] pdfBytes) {
        String id = UUID.randomUUID().toString();
        getDocsMap(session).put(id, pdfBytes);
        return id;
    }
    public byte[] getPdf(HttpSession session, String id) {
        byte[] bytes = getDocsMap(session).get(id);
        if (bytes == null) throw new NoSuchElementException("Documento não encontrado na sessão.");
        return bytes;
    }
    public void updatePdf(HttpSession session, String id, byte[] pdfBytes) {
        getDocsMap(session).put(id, pdfBytes);
    }
    public void remove(HttpSession session, String id) {
        getDocsMap(session).remove(id);
    }
}
