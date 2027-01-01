package com.fr.plugin.daterange.designer;

import org.apache.batik.transcoder.TranscoderInput;
import org.apache.batik.transcoder.TranscoderOutput;
import org.apache.batik.transcoder.image.ImageTranscoder;
import org.w3c.dom.Document;

import javax.imageio.ImageIO;
import javax.xml.parsers.DocumentBuilderFactory;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.util.Base64;
import java.util.Locale;

/** Embeds local icons in the report. A preview only caches its most recent mask. */
public final class UploadedIcon {
    private static final String PNG = "data:image/png;base64,";
    private static final String SVG = "data:image/svg+xml;base64,";
    private static final int MAX_BYTES = 1024 * 1024;
    private String source;
    private BufferedImage mask;

    public static String read(File file) throws IOException {
        String name = file.getName().toLowerCase(Locale.ROOT);
        if (!name.endsWith(".png") && !name.endsWith(".svg")) throw new IOException("请选择 PNG 或 SVG 文件。");
        if (file.length() > MAX_BYTES) throw new IOException("图标大小不能超过 1 MB。");
        String url = (name.endsWith(".png") ? PNG : SVG)
                + Base64.getEncoder().encodeToString(Files.readAllBytes(file.toPath()));
        if (decode(url) == null) throw new IOException("无法读取图标，请使用有效的 PNG 或独立 SVG 文件。");
        return url;
    }

    private static BufferedImage decode(String url) {
        if (url == null || url.length() > MAX_BYTES * 4 / 3 + 64) return null;
        try {
            if (url.startsWith(PNG)) {
                byte[] bytes = Base64.getDecoder().decode(url.substring(PNG.length()));
                ByteBuffer header = ByteBuffer.wrap(bytes);
                if (header.getLong() != 0x89504e470d0a1a0aL) return null;
                int width = header.getInt(16);
                int height = header.getInt(20);
                if (width <= 0 || height <= 0 || (long) width * height > 4096L * 4096) return null;
                return ImageIO.read(new ByteArrayInputStream(bytes));
            }
            if (url.startsWith(SVG)) {
                byte[] bytes = Base64.getDecoder().decode(url.substring(SVG.length()));
                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                factory.setNamespaceAware(true);
                factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                factory.setExpandEntityReferences(false);
                Document doc = factory.newDocumentBuilder().parse(new ByteArrayInputStream(bytes));
                if (!"svg".equals(doc.getDocumentElement().getLocalName())
                        || doc.getElementsByTagNameNS("*", "script").getLength() > 0) return null;
                SvgPreview preview = new SvgPreview();
                preview.transcode(new TranscoderInput(doc), null);
                return preview.image;
            }
        } catch (Exception | LinkageError ignored) {
            // A malformed report image must not prevent painting the designer canvas.
        }
        return null;
    }

    private static final class SvgPreview extends ImageTranscoder {
        private BufferedImage image;

        SvgPreview() {
            addTranscodingHint(KEY_WIDTH, 128f);
            addTranscodingHint(KEY_HEIGHT, 128f);
            addTranscodingHint(KEY_EXECUTE_ONLOAD, Boolean.FALSE);
            addTranscodingHint(KEY_ALLOW_EXTERNAL_RESOURCES, Boolean.FALSE);
        }

        public BufferedImage createImage(int w, int h) {
            return new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        }

        public void writeImage(BufferedImage result, TranscoderOutput output) {
            image = result;
        }
    }

    public void draw(Graphics2D g, String url, int x, int y, int size) {
        if (!url.equals(source)) {
            source = url;
            mask = decode(url);
        }
        if (mask == null || size <= 0 || size > 2048) return;
        BufferedImage icon = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D canvas = icon.createGraphics();
        try {
            double scale = (double) size / Math.max(mask.getWidth(), mask.getHeight());
            int w = (int) Math.round(scale * mask.getWidth());
            int h = (int) Math.round(scale * mask.getHeight());
            canvas.drawImage(mask, (size - w) / 2, (size - h) / 2, w, h, null);
            canvas.setComposite(AlphaComposite.SrcIn);
            canvas.setColor(g.getColor());
            canvas.fillRect(0, 0, size, size);
        } finally {
            canvas.dispose();
        }
        g.drawImage(icon, x, y, null);
    }
}
