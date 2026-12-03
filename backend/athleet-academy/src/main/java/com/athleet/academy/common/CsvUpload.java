package com.athleet.academy.common;

import com.athleet.core.common.error.BusinessRuleException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;

/** The checks every CSV upload passes before it is parsed: extension, content type, size and encoding. */
public final class CsvUpload {

    private static final long MAX_BYTES = 1024 * 1024;
    private static final Set<String> CONTENT_TYPES = Set.of("text/csv", "application/csv", "application/vnd.ms-excel",
            "text/plain", "application/octet-stream");

    private CsvUpload() {
    }

    /** The file as text, without a byte order mark. */
    public static String readText(MultipartFile file) {
        String name = file.getOriginalFilename();
        String type = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT).split(";")[0].trim();
        if (name == null || !name.toLowerCase(Locale.ROOT).endsWith(".csv") || !CONTENT_TYPES.contains(type)) {
            throw invalid("Upload a .csv file.");
        }
        if (file.isEmpty()) {
            throw invalid("The file is empty.");
        }
        if (file.getSize() > MAX_BYTES) {
            throw invalid("The file is too large. The limit is 1 MB.");
        }
        try {
            String text = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(file.getBytes())).toString();
            return text.startsWith("﻿") ? text.substring(1) : text;
        } catch (CharacterCodingException e) {
            throw invalid("The file must be saved as UTF-8.");
        } catch (IOException e) {
            throw invalid("The file could not be read.");
        }
    }

    private static BusinessRuleException invalid(String message) {
        return new BusinessRuleException("INVALID_CSV", message);
    }
}
