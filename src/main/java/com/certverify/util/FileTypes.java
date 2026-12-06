package com.certverify.util;

/** Detects the real type from magic bytes; the client-supplied name/type is ignored. */
public final class FileTypes {
    private FileTypes() {}

    /** Returns "pdf", "png" or "jpg", or null if the content is none of these. */
    public static String detect(byte[] b) {
        if (b == null || b.length < 8) return null;
        if (b[0] == '%' && b[1] == 'P' && b[2] == 'D' && b[3] == 'F' && b[4] == '-') return "pdf";
        if ((b[0] & 0xff) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G' && b[4] == 0x0d && b[5] == 0x0a && b[6] == 0x1a && b[7] == 0x0a) return "png";
        if ((b[0] & 0xff) == 0xff && (b[1] & 0xff) == 0xd8 && (b[2] & 0xff) == 0xff) return "jpg";
        return null;
    }

    public static String mime(String ext) {
        switch (ext) {
            case "pdf": return "application/pdf";
            case "png": return "image/png";
            default: return "image/jpeg";
        }
    }
}
