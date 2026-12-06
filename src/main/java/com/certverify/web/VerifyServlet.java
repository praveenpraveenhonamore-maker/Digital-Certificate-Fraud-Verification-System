package com.certverify.web;

import com.certverify.dao.Repo;
import com.certverify.model.Cert;
import com.certverify.service.GeminiService;
import com.certverify.service.VerificationDecider;
import com.certverify.util.FileTypes;
import com.certverify.util.HashUtil;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Public (no login). Uploaded files are processed in memory only, so nothing is left on disk to delete. */
@WebServlet("/verify")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class VerifyServlet extends HttpServlet {
    private static final String ID = "^[A-Za-z0-9-]{1,40}$";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String id = Web.param(req, "id");
        if (id.isEmpty()) { Web.view(req, res, "verify"); return; }
        if (!id.matches(ID)) { req.setAttribute("error", "Invalid certificate ID."); Web.view(req, res, "verify"); return; }
        // ID / QR lookup: shows the stored record only. The file itself is NOT checked.
        Cert c = Repo.findById(id);
        String result = c == null ? "NOT_FOUND" : "REVOKED".equals(c.getStatus()) ? "REVOKED" : "RECORD_FOUND";
        Repo.insertLog(id, null, result, "ID/QR lookup only; file not checked");
        req.setAttribute("result", result); req.setAttribute("record", c); req.setAttribute("fileChecked", false);
        req.setAttribute("message", c == null ? "No certificate with this ID is registered."
                : "This shows the stored record only. The certificate file itself was NOT checked. Upload the file below to confirm it is unaltered.");
        req.setAttribute("lookupId", id);
        Web.view(req, res, "result");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        byte[] data; String ext;
        try {
            Part part = req.getPart("file");
            if (part == null || part.getSize() == 0) { fail(req, res, "Choose a file to verify."); return; }
            data = Web.read(part);
        } catch (IllegalStateException e) { fail(req, res, "File too large (maximum 5 MB)."); return; }
        ext = FileTypes.detect(data);
        if (ext == null) { fail(req, res, "Only real PDF, PNG or JPG files are allowed."); return; }
        String id = Web.param(req, "certificateId");
        if (!id.isEmpty() && !id.matches(ID)) { fail(req, res, "Invalid certificate ID."); return; }

        String hash = HashUtil.sha256(data);
        VerificationDecider.Outcome o = VerificationDecider.decide(Repo.findByHash(hash), id.isEmpty() ? null : Repo.findById(id));
        // Gemini runs only AFTER the result is fixed, only for non-VALID results, and cannot change it.
        GeminiService.Analysis ai = "VALID".equals(o.getResult()) ? null : GeminiService.analyse(data, FileTypes.mime(ext), o.getRecord());
        Repo.insertLog(o.getRecord() != null ? o.getRecord().getCertificateId() : (id.isEmpty() ? null : id), hash, o.getResult(), ai == null ? null : ai.getNotes());

        req.setAttribute("result", o.getResult()); req.setAttribute("message", o.getMessage()); req.setAttribute("record", o.getRecord());
        req.setAttribute("fileChecked", true); req.setAttribute("hash", hash); req.setAttribute("ai", ai);
        Web.view(req, res, "result");
    }

    private void fail(HttpServletRequest req, HttpServletResponse res, String msg) throws ServletException, IOException {
        req.setAttribute("error", msg); Web.view(req, res, "verify");
    }
}
