package net.vinh.hatred.processor;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import javax.annotation.processing.*;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.AnnotationValue;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.tools.Diagnostic;
import javax.tools.StandardLocation;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

@SupportedOptions("hatred.projectDir")
@SupportedAnnotationTypes("net.vinh.hatred.api.registry.AutoInitializer")
@SupportedSourceVersion(SourceVersion.RELEASE_17)
public class HatredAnnotationProcessor extends AbstractProcessor {
    private static final String ANNOTATION = "net.vinh.hatred.api.registry.AutoInitializer";

    private final Set<String> common = new TreeSet<>();
    private final Set<String> client = new TreeSet<>();
    private final Set<String> server = new TreeSet<>();

    private boolean generated;

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        if (roundEnv.processingOver()) {
            if (!generated) {
                generateRegistry();
                generated = true;
            }
            return true;
        }

        TypeElement annotationType = processingEnv.getElementUtils().getTypeElement(ANNOTATION);

        if (annotationType == null) {
            return false;
        }

        for (Element element : roundEnv.getElementsAnnotatedWith(annotationType)) {
            if (!(element instanceof TypeElement type)) {
                processingEnv.getMessager().printMessage(
                        Diagnostic.Kind.ERROR,
                        "@AutoInitializer can only annotate classes",
                        element
                );
                continue;
            }

            String environment = getEnvironment(element);

            String className = processingEnv
                    .getElementUtils()
                    .getBinaryName(type)
                    .toString();

            switch (environment) {
                case "COMMON" -> common.add(className);
                case "CLIENT" -> client.add(className);
                case "SERVER" -> server.add(className);
                default -> processingEnv.getMessager().printMessage(
                        Diagnostic.Kind.ERROR,
                        "Unknown Hatred initializer environment: " + environment,
                        element
                );
            }
        }

        return true;
    }

    private String getEnvironment(Element element) {
        for (AnnotationMirror mirror : element.getAnnotationMirrors()) {
            if (!mirror.getAnnotationType().toString().equals(ANNOTATION)) {
                continue;
            }

            for (Map.Entry<? extends Element, ? extends AnnotationValue> entry :
                    processingEnv.getElementUtils()
                            .getElementValuesWithDefaults(mirror).entrySet()) {

                if (entry.getKey().getSimpleName().contentEquals("value")) {
                    return entry.getValue().getValue().toString();
                }
            }
        }

        return "COMMON";
    }

    private void generateRegistry() {
        String modId = discoverModId();

        try {
            if (modId == null || modId.isBlank()) {
                processingEnv.getMessager().printMessage(
                        Diagnostic.Kind.ERROR,
                        "Could not determine mod ID from fabric.mod.json"
                );
                return;
            }

            String fileName = modId + "-registries.json";

            var file = processingEnv.getFiler().createResource(
                    StandardLocation.CLASS_OUTPUT,
                    "",
                    fileName
            );

            try (Writer writer = file.openWriter()) {
                writer.write("{\n");
                writer.write("  \"common\": " + toJson(common) + ",\n");
                writer.write("  \"client\": " + toJson(client) + ",\n");
                writer.write("  \"server\": " + toJson(server) + "\n");
                writer.write("}\n");
            }

            processingEnv.getMessager().printMessage(
                    Diagnostic.Kind.NOTE,
                    "Successfully generated " + fileName + " with: "
                            + common.size() + " common class(es), "
                            + client.size() + " client class(es) and "
                            + server.size() + " server class(es), "
            );

        } catch (IOException exception) {
            processingEnv.getMessager().printMessage(
                    Diagnostic.Kind.ERROR,
                    "Failed to generate Hatred registry for " + modId + ": "
                            + exception.getMessage()
            );
        }
    }

    private String toJson(Set<String> entries) {
        StringBuilder result = new StringBuilder("[");
        boolean first = true;

        for (String entry : entries) {
            if (!first) result.append(", ");
            result.append("\"").append(escapeJson(entry)).append("\"");
            first = false;
        }

        return result.append("]").toString();
    }

    private String escapeJson(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }

    private String discoverModId() {
        Path metadataPath = Path.of(
                processingEnv.getOptions().get("hatred.projectDir"),
                "src", "main", "resources", "fabric.mod.json"
        ).toAbsolutePath();

        processingEnv.getMessager().printMessage(
                Diagnostic.Kind.NOTE,
                "Looking for fabric.mod.json at: " + metadataPath
        );

        if (!Files.exists(metadataPath)) {
            processingEnv.getMessager().printMessage(
                    Diagnostic.Kind.ERROR,
                    "Could not find src/main/resources/fabric.mod.json"
            );
            return null;
        }

        try (var reader = Files.newBufferedReader(metadataPath)) {
            JsonObject metadata = JsonParser.parseReader(reader).getAsJsonObject();

            if (!metadata.has("id")
                    || !metadata.get("id").isJsonPrimitive()
                    || !metadata.get("id").getAsJsonPrimitive().isString()) {
                throw new IllegalStateException(
                        "fabric.mod.json is missing a valid top-level 'id' string"
                );
            }

            return metadata.get("id").getAsString();

        } catch (IOException | JsonParseException | IllegalStateException e) {
            processingEnv.getMessager().printMessage(
                    Diagnostic.Kind.ERROR,
                    "Failed to read mod ID from fabric.mod.json: " + e.getMessage()
            );
            return null;
        }
    }
}