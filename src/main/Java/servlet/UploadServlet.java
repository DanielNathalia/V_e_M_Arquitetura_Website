package servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Pattern;

/** Serve imagens de projeto somente por nome gerado pelo servidor. */
@WebServlet("/uploads/*")
public class UploadServlet extends HttpServlet {
    private static final Pattern SAFE_NAME = Pattern.compile("[A-Za-z0-9-]{20,64}\\.(?:png|jpg|gif)");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getPathInfo();
        String name = path != null && path.startsWith("/") ? path.substring(1) : "";
        if (!SAFE_NAME.matcher(name).matches()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String extension = name.substring(name.lastIndexOf('.') + 1);
        String contentType = "png".equals(extension) ? "image/png" : "jpg".equals(extension) ? "image/jpeg" : "image/gif";
        InputStream input = null;
        String configuredDirectory = System.getenv("UPLOAD_DIR");
        if (configuredDirectory != null && !configuredDirectory.isBlank()) {
            Path root = Paths.get(configuredDirectory).toAbsolutePath().normalize();
            Path image = root.resolve(name).normalize();
            if (!image.getParent().equals(root) || !Files.isRegularFile(image)) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            input = Files.newInputStream(image);
        } else {
            input = getServletContext().getResourceAsStream("/uploads/" + name);
            if (input == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        }

        response.setContentType(contentType);
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Cache-Control", "public, max-age=86400");
        try (InputStream stream = input) {
            stream.transferTo(response.getOutputStream());
        }
    }
}
