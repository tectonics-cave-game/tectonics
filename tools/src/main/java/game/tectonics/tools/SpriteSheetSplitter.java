package game.tectonics.tools;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;

import javax.imageio.ImageIO;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

/**
 * Prepares raw sprites for TexturePacker by slicing spritesheets that have a sibling
 * {@code <name>.sheet.json} descriptor into indexed frame PNGs and copying standalone PNGs
 * and {@code pack.json} files into the output directory.
 */
public final class SpriteSheetSplitter {
    private static final String SHEET_SUFFIX = ".sheet.json";
    private static final String PACK_CONFIG_NAME = "pack.json";

    private SpriteSheetSplitter() {}

    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            System.err.println("Usage: SpriteSheetSplitter <inputDir> <outputDir>");
            System.exit(1);
        }
        Path inputDir = Path.of(args[0]);
        Path outputDir = Path.of(args[1]);
        splitAll(inputDir, outputDir);
    }

    public static void splitAll(Path inputDir, Path outputDir) throws IOException {
        if (!Files.isDirectory(inputDir)) {
            throw new IllegalArgumentException("Input directory does not exist: " + inputDir);
        }
        Files.createDirectories(outputDir);

        List<Path> files;
        try (Stream<Path> walk = Files.walk(inputDir)) {
            files = walk
                .filter(Files::isRegularFile)
                .sorted(Comparator.naturalOrder())
                .toList();
        }

        for (Path file : files) {
            Path relPath = inputDir.relativize(file);
            String fileName = file.getFileName().toString();

            if (fileName.equals(PACK_CONFIG_NAME)) {
                copyFile(file, outputDir.resolve(relPath));
            } else if (fileName.endsWith(SHEET_SUFFIX)) {
                String baseName = fileName.substring(0, fileName.length() - SHEET_SUFFIX.length());
                Path sheetPng = file.resolveSibling(baseName + ".png");
                if (!Files.isRegularFile(sheetPng)) {
                    throw new IllegalStateException(
                        "Spritesheet metadata " + relPath + " has no matching PNG: " + sheetPng
                    );
                }
                Path relDir = relPath.getParent();
                Path targetDir = relDir == null ? outputDir : outputDir.resolve(relDir);
                splitSheet(sheetPng, file, baseName, targetDir, relPath);
            } else if (fileName.toLowerCase(Locale.ROOT).endsWith(".png")) {
                String baseName = fileName.substring(0, fileName.length() - ".png".length());
                Path sheetJson = file.resolveSibling(baseName + SHEET_SUFFIX);
                if (!Files.exists(sheetJson)) {
                    copyFile(file, outputDir.resolve(relPath));
                }
            }
        }
    }

    private static void splitSheet(
        Path sheetPng,
        Path sheetJson,
        String baseName,
        Path targetDir,
        Path relMetadataPath
    ) throws IOException {
        BufferedImage image = ImageIO.read(sheetPng.toFile());
        if (image == null) {
            throw new IOException("Failed to decode spritesheet image: " + sheetPng);
        }

        JsonValue root = new JsonReader().parse(Files.readString(sheetJson, StandardCharsets.UTF_8));
        if (root == null || !root.isObject()) {
            throw new IllegalArgumentException("Expected JSON object in " + relMetadataPath);
        }

        int frameWidth = root.getInt("frameWidth");
        int frameHeight = root.getInt("frameHeight");
        if (frameWidth <= 0 || frameHeight <= 0) {
            throw new IllegalArgumentException(
                "frameWidth and frameHeight must be positive in " + relMetadataPath
            );
        }

        JsonValue animations = root.get("animations");
        if (animations == null || !animations.isArray()) {
            throw new IllegalArgumentException(
                "Expected 'animations' array in " + relMetadataPath
            );
        }

        Files.createDirectories(targetDir);
        Set<String> seenNames = new HashSet<>();

        for (JsonValue anim : animations) {
            String animName = anim.getString("name");
            if (animName == null || animName.isBlank()) {
                throw new IllegalArgumentException("Animation name must not be blank in " + relMetadataPath);
            }
            if (!seenNames.add(animName)) {
                throw new IllegalArgumentException(
                    "Duplicate animation name '" + animName + "' in " + relMetadataPath
                );
            }

            int row = anim.getInt("row");
            int startCol = anim.getInt("startCol", 0);
            int frames = anim.getInt("frames");
            if (row < 0 || startCol < 0 || frames <= 0) {
                throw new IllegalArgumentException(
                    "Invalid row/startCol/frames for animation '" + animName + "' in " + relMetadataPath
                );
            }

            int y = row * frameHeight;
            int maxX = (startCol + frames) * frameWidth;
            if (y + frameHeight > image.getHeight() || maxX > image.getWidth()) {
                throw new IllegalArgumentException(
                    "Animation '" + animName + "' exceeds bounds of " + sheetPng
                        + " (" + image.getWidth() + "x" + image.getHeight() + ")"
                );
            }

            for (int i = 0; i < frames; i++) {
                int x = (startCol + i) * frameWidth;
                BufferedImage frame = image.getSubimage(x, y, frameWidth, frameHeight);
                Path outFile = targetDir.resolve(baseName + "_" + animName + "_" + i + ".png");
                if (!ImageIO.write(frame, "png", outFile.toFile())) {
                    throw new IOException("No PNG writer available for " + outFile);
                }
            }
        }
    }

    private static void copyFile(Path source, Path target) throws IOException {
        Path parent = target.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
    }
}
