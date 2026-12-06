package com.certverify.web;

import com.certverify.dao.Repo;
import com.certverify.util.Config;
import java.nio.file.Files;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import org.mindrot.jbcrypt.BCrypt;

/** Creates tables, the upload folder and the two seed accounts on startup. */
@WebListener
public class AppInit implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent e) {
        try {
            Files.createDirectories(Config.uploadDir());
            Repo.initSchema();
            if (Repo.findUserByEmail("admin@example.com") == null)
                Repo.createUser("Admin", "admin@example.com", BCrypt.hashpw("Admin@12345", BCrypt.gensalt(10)), "ADMIN", true);
            if (Repo.findUserByEmail("institution@example.com") == null)
                Repo.createUser("Demo University", "institution@example.com", BCrypt.hashpw("Inst@12345", BCrypt.gensalt(10)), "INSTITUTION", true);
            e.getServletContext().log("CertVerify ready. Uploads: " + Config.uploadDir());
        } catch (Exception ex) {
            throw new IllegalStateException("Startup failed - check MySQL is running and app.properties db settings: " + ex.getMessage(), ex);
        }
    }
}
