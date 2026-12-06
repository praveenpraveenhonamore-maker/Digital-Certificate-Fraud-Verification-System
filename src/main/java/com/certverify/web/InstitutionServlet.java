package com.certverify.web;

import com.certverify.dao.Repo;
import com.certverify.model.Cert;
import com.certverify.model.User;
import com.certverify.util.FileTypes;
import com.certverify.util.HashUtil;
import com.certverify.util.Qr;
import com.certverify.util.Config;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/institution/*")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class InstitutionServlet extends HttpServlet {
    private static final SecureRandom RNG = new SecureRandom();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        String path = req.getPathInfo() == null ? "/dashboard" : req.getPathInfo();
        switch (path) {
            case "/dashboard": req.setAttribute("stats", Repo.stats(u.getId())); Web.view(req, res, "dashboard"); break;
            case "/issue": Web.view(req, res, "issue"); break;
            case "/certificates": req.setAttribute("certs", Repo.listByInstitution(u.getId())); Web.view(req, res, "certificates"); break;
            case "/download": download(req, res, u); break;
            default: res.sendError(404);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        if (path.equals("/issue")) issue(req, res, u);
        else if (path.equals("/revoke")) { Repo.revoke(Web.param(req, "certificateId"), u.getId()); res.sendRedirect(req.getContextPath() + "/institution/certificates"); }
        else res.sendError(404);
    }

    private void issue(HttpServletRequest req, HttpServletResponse res, User u) throws ServletException, IOException {
        String err = null; byte[] data = null; String ext = null;
        try {
            Part part = req.getPart("file");
            if (part == null || part.getSize() == 0) err = "Choose a certificate file.";
            else {
                data = Web.read(part);
                ext = FileTypes.detect(data);
                if (ext == null) err = "Only real PDF, PNG or JPG files are allowed.";
            }
        } catch (IllegalStateException e) { err = "File too large (maximum 5 MB)."; }

        Cert c = new Cert();
        c.setStudentName(Web.param(req, "studentName")); c.setRollNo(Web.param(req, "rollNo")); c.setCourse(Web.param(req, "course"));
        c.setGrade(Web.param(req, "grade")); c.setIssueDate(Web.param(req, "issueDate"));
        if (err == null) {
            if (c.getStudentName().isEmpty() || c.getStudentName().length() > 150 || c.getRollNo().isEmpty() || c.getRollNo().length() > 50
                    || c.getCourse().isEmpty() || c.getCourse().length() > 150 || c.getGrade().isEmpty() || c.getGrade().length() > 30)
                err = "All fields are required (check the lengths).";
            else try { LocalDate.parse(c.getIssueDate()); } catch (DateTimeParseException e) { err = "Issue date must be YYYY-MM-DD."; }
        }
        String hash = err == null ? HashUtil.sha256(data) : null;
        if (err == null && Repo.findByHash(hash) != null) err = "This exact file is already registered.";
        if (err != null) { req.setAttribute("error", err); req.setAttribute("form", c); Web.view(req, res, "issue"); return; }

        byte[] rnd = new byte[6]; RNG.nextBytes(rnd);
        StringBuilder id = new StringBuilder("CERT-");
        for (byte b : rnd) id.append(String.format("%02X", b));
        c.setCertificateId(id.toString()); c.setSha256Hash(hash); c.setFilePath(id + "." + ext); c.setInstitutionId(u.getId());
        Files.write(Config.uploadDir().resolve(c.getFilePath()), data); // stored byte-for-byte; never modified after hashing
        Repo.insertCert(c);
        req.setAttribute("issued", Repo.findById(c.getCertificateId()));
        Web.view(req, res, "issue");
    }

    private void download(HttpServletRequest req, HttpServletResponse res, User u) throws IOException {
        Cert c = Repo.findById(Web.param(req, "id"));
        if (c == null || c.getInstitutionId() != u.getId()) { res.sendError(404); return; }
        if ("qr".equals(req.getParameter("type"))) {
            res.setContentType("image/png");
            res.setHeader("Content-Disposition", "inline; filename=\"" + c.getCertificateId() + "-qr.png\"");
            res.getOutputStream().write(Qr.png(Web.baseUrl(req) + "/verify?id=" + c.getCertificateId(), 400));
        } else {
            String name = Paths.get(c.getFilePath()).getFileName().toString();
            Path f = Config.uploadDir().resolve(name);
            res.setContentType(FileTypes.mime(name.substring(name.lastIndexOf('.') + 1)));
            res.setHeader("Content-Disposition", "attachment; filename=\"" + name + "\"");
            Files.copy(f, res.getOutputStream());
        }
    }
}
