package org.doctoolchain.bausteinsicht.archunit;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;

import org.doctoolchain.bausteinsicht.archunit.model.BausteinsichtModel;

/**
 * Loads a Bausteinsicht model from JSONC (JSON with comments and trailing commas),
 * the forward contract the adapter consumes.
 */
public final class ModelLoader {

    private static final JsonMapper MAPPER = JsonMapper.builder()
            .enable(JsonReadFeature.ALLOW_JAVA_COMMENTS)
            .enable(JsonReadFeature.ALLOW_TRAILING_COMMA)
            .build();

    private ModelLoader() {
    }

    /** Loads the model from a JSONC file. */
    public static BausteinsichtModel load(Path jsoncFile) {
        try (InputStream in = Files.newInputStream(jsoncFile)) {
            return load(in);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot read model: " + jsoncFile, e);
        }
    }

    /** Loads the model from a JSONC input stream. */
    public static BausteinsichtModel load(InputStream jsonc) {
        try {
            return MAPPER.readValue(jsonc, BausteinsichtModel.class);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot parse Bausteinsicht JSONC model", e);
        }
    }
}
