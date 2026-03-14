package com.example.clinica_psicologia.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final long MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024; // 10MB
    private static final int TARGET_WIDTH = 300;
    private static final int TARGET_HEIGHT = 400;

    @Value("${app.upload.base-dir:uploads}")
    private String uploadBaseDir;

    public String storePacientePhoto(MultipartFile file) {
        validatePhoto(file);
        String fileName = UUID.randomUUID() + ".jpg";

        Path basePath = Paths.get(uploadBaseDir).toAbsolutePath().normalize();
        Path pacienteDir = basePath.resolve("pacientes");

        try {
            Files.createDirectories(pacienteDir);
            Path target = pacienteDir.resolve(fileName);
            BufferedImage processed = processTo3x4(file);
            writeJpeg(processed, target);
            return "/uploads/pacientes/" + fileName;
        } catch (IOException ex) {
            throw new RuntimeException("Erro ao salvar foto do paciente.", ex);
        }
    }

    public String storePsicologoPhoto(MultipartFile file) {
        validatePhoto(file);
        String fileName = UUID.randomUUID() + ".jpg";

        Path basePath = Paths.get(uploadBaseDir).toAbsolutePath().normalize();
        Path psicologoDir = basePath.resolve("psicologos");

        try {
            Files.createDirectories(psicologoDir);
            Path target = psicologoDir.resolve(fileName);
            BufferedImage processed = processTo3x4(file);
            writeJpeg(processed, target);
            return "/uploads/psicologos/" + fileName;
        } catch (IOException ex) {
            throw new RuntimeException("Erro ao salvar foto do psicologo.", ex);
        }
    }

    public void validatePhoto(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return;
        }

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new RuntimeException("A foto deve ter no maximo 10MB.");
        }

        String extension = getExtension(file.getOriginalFilename());
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new RuntimeException("Formato de foto invalido. Use JPG, PNG ou WEBP.");
        }
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }

    private BufferedImage processTo3x4(MultipartFile file) throws IOException {
        try (InputStream input = file.getInputStream()) {
            BufferedImage source = ImageIO.read(input);
            if (source == null) {
                throw new RuntimeException("Arquivo de imagem invalido.");
            }
            return resizeAndCropCenter(source, TARGET_WIDTH, TARGET_HEIGHT);
        }
    }

    private BufferedImage resizeAndCropCenter(BufferedImage source, int targetWidth, int targetHeight) {
        double scale = Math.max((double) targetWidth / source.getWidth(), (double) targetHeight / source.getHeight());
        int scaledWidth = (int) Math.round(source.getWidth() * scale);
        int scaledHeight = (int) Math.round(source.getHeight() * scale);

        BufferedImage scaled = new BufferedImage(scaledWidth, scaledHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = scaled.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.drawImage(source, 0, 0, scaledWidth, scaledHeight, null);
        g2d.dispose();

        int x = Math.max(0, (scaledWidth - targetWidth) / 2);
        int y = Math.max(0, (scaledHeight - targetHeight) / 2);
        BufferedImage cropped = scaled.getSubimage(x, y, targetWidth, targetHeight);

        BufferedImage result = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D out = result.createGraphics();
        out.drawImage(cropped, 0, 0, null);
        out.dispose();
        return result;
    }

    private void writeJpeg(BufferedImage image, Path target) throws IOException {
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
        if (!writers.hasNext()) {
            throw new RuntimeException("Nao foi encontrado encoder JPG no ambiente.");
        }

        ImageWriter writer = writers.next();
        try (ImageOutputStream output = ImageIO.createImageOutputStream(Files.newOutputStream(target))) {
            writer.setOutput(output);
            ImageWriteParam params = writer.getDefaultWriteParam();
            if (params.canWriteCompressed()) {
                params.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                params.setCompressionQuality(0.85f);
            }
            writer.write(null, new IIOImage(image, null, null), params);
        } finally {
            writer.dispose();
        }
    }
}
