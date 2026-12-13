package servlet;

import com.vaomateria.conexao.Conexao;
import security.AdminSecurity;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.awt.image.BufferedImage;
import java.util.Iterator;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;

@WebServlet("/salvarProjeto")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 10L * 1024 * 1024,
        maxRequestSize = 12L * 1024 * 1024)
public class ProjetoServlet extends HttpServlet {
    private static final int MAX_TEXT = 2000;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!AdminSecurity.requireAdmin(request, response) || !AdminSecurity.requireSameOrigin(request, response)) return;
        request.setCharacterEncoding("UTF-8");
        if ("publicacao".equals(request.getParameter("acao"))) {
            try {
                int id = Integer.parseInt(request.getParameter("id"));
                boolean publicado = "true".equals(request.getParameter("publicado"));
                if (!new dao.ProjetoDAO().atualizarPublicado(id, publicado)) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                response.sendRedirect(request.getContextPath() + "/admin/gerenciar-portfolio.jsp");
            } catch (NumberFormatException ex) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            } catch (SQLException ex) {
                System.err.println("Falha ao alterar publicação do projeto: " + ex.getMessage());
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            }
            return;
        }
        Path savedFile = null;
        try {
            String titulo = clean(request.getParameter("titulo"));
            String categoria = clean(request.getParameter("categoria"));
            String descricao = clean(request.getParameter("descricao"));
            if (titulo.isEmpty() || titulo.length() > 150 || categoria.isEmpty()
                    || categoria.length() > 80 || descricao.length() > MAX_TEXT) {
                response.sendRedirect("admin/cadastrar-projeto.jsp?erro=validacao");
                return;
            }

            Part filePart = request.getPart("foto");
            if (filePart == null || filePart.getSize() <= 0 || filePart.getSize() > 10L * 1024 * 1024) {
                response.sendRedirect("admin/cadastrar-projeto.jsp?erro=imagem");
                return;
            }
            String extension = verifiedImageExtension(filePart);
            if (extension == null) {
                response.sendRedirect("admin/cadastrar-projeto.jsp?erro=formato");
                return;
            }

            String configuredUploadDir = System.getenv("UPLOAD_DIR");
            String realPath = blank(configuredUploadDir) ? getServletContext().getRealPath("/uploads") : configuredUploadDir;
            if (realPath == null || realPath.isBlank()) throw new IOException("Diretório de upload indisponível");
            Path uploadDirectory = Paths.get(realPath).toAbsolutePath().normalize();
            Files.createDirectories(uploadDirectory);
            String fileName = UUID.randomUUID() + extension;
            savedFile = uploadDirectory.resolve(fileName).normalize();
            if (!savedFile.getParent().equals(uploadDirectory)) throw new IOException("Caminho de upload inválido");
            try (InputStream input = filePart.getInputStream()) {
                Files.copy(input, savedFile);
            }

            String imageUrl = "uploads/" + fileName;
            boolean publicado = "on".equals(request.getParameter("publicado"));
            saveToDatabase(titulo, categoria, descricao, imageUrl, publicado);
            response.sendRedirect("admin/gerenciar-portfolio.jsp?sucesso=1");
        } catch (IllegalStateException ex) {
            response.sendRedirect("admin/cadastrar-projeto.jsp?erro=tamanho");
        } catch (Exception ex) {
            if (savedFile != null) Files.deleteIfExists(savedFile);
            System.err.println("Falha ao salvar projeto: " + ex.getMessage());
            response.sendRedirect("admin/cadastrar-projeto.jsp?erro=1");
        }
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private String verifiedImageExtension(Part part) throws IOException {
        try (ImageInputStream input = ImageIO.createImageInputStream(part.getInputStream())) {
            if (input == null) return null;
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) return null;
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || width > 6000 || height > 6000
                        || (long) width * height > 16_000_000L) return null;
                String format = reader.getFormatName().toLowerCase(java.util.Locale.ROOT);
                String extension;
                if (format.equals("png")) extension = ".png";
                else if (format.equals("jpeg") || format.equals("jpg")) extension = ".jpg";
                else if (format.equals("gif")) extension = ".gif";
                else return null;
                BufferedImage decoded = reader.read(0);
                return decoded == null ? null : extension;
            } catch (javax.imageio.IIOException | IllegalArgumentException ex) {
                return null;
            } finally {
                reader.dispose();
            }
        }
    }

    private void saveToDatabase(String titulo, String categoria, String descricao, String imageUrl, boolean publicado) throws SQLException {
        String sql = "INSERT INTO projetos (titulo, categoria, descricao, imagem_url, publicado) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Conexao.getConexao(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, titulo);
            stmt.setString(2, categoria);
            stmt.setString(3, descricao);
            stmt.setString(4, imageUrl);
            stmt.setBoolean(5, publicado);
            stmt.executeUpdate();
        }
    }
}
