package io.github.ihyadi.electra.projects;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import net.coobird.thumbnailator.Thumbnails;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * Keeps photos in a folder. Each upload is drawn again as a new JPEG, so what we store is always a real picture, and
 * the location and other details that phones add are gone.
 */
@Component
class PhotoStorage {

	private static final Logger log = LoggerFactory.getLogger(PhotoStorage.class);

	private static final Set<String> FORMATS = Set.of("JPEG", "png");

	/** A small file can claim a huge picture and fill the memory. Phone photos have 12 to 50 million pixels. */
	private static final long MAX_PIXELS = 50_000_000;

	private static final double MAX_SIDE = 1600;

	private final Path folder;

	PhotoStorage(@Value("${electra.photos.folder}") Path folder) {
		this.folder = folder;
	}

	/** Returns the random name it was stored under. */
	String save(byte[] upload) {
		BufferedImage picture = redraw(upload);
		String key = UUID.randomUUID() + ".jpg";
		try {
			Files.createDirectories(folder);
			if (!ImageIO.write(picture, "jpg", folder.resolve(key).toFile())) {
				throw new IllegalStateException("This Java cannot write JPEG files");
			}
		}
		catch (IOException ex) {
			throw new UncheckedIOException("Could not store the photo", ex);
		}
		return key;
	}

	Resource load(String key) {
		return new FileSystemResource(folder.resolve(key));
	}

	void delete(String key) {
		try {
			Files.deleteIfExists(folder.resolve(key));
		}
		catch (IOException ex) {
			log.warn("Could not delete the photo {}", key, ex);
		}
	}

	private static BufferedImage redraw(byte[] upload) {
		try {
			double scale = Math.min(1, MAX_SIDE / longestSide(upload));
			// Also turns the picture the way the phone was held.
			BufferedImage picture = Thumbnails.of(new ByteArrayInputStream(upload)).scale(scale).asBufferedImage();
			// JPEG has no transparency, so see-through parts become white.
			BufferedImage result = new BufferedImage(picture.getWidth(), picture.getHeight(),
					BufferedImage.TYPE_INT_RGB);
			Graphics2D graphics = result.createGraphics();
			graphics.drawImage(picture, 0, 0, Color.WHITE, null);
			graphics.dispose();
			return result;
		}
		catch (IOException ex) {
			throw notAPhoto();
		}
	}

	/** Reads only the start of the file, before anything is unpacked. */
	private static int longestSide(byte[] upload) throws IOException {
		try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(upload))) {
			Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
			if (!readers.hasNext()) {
				throw notAPhoto();
			}
			ImageReader reader = readers.next();
			try {
				reader.setInput(input);
				if (!FORMATS.contains(reader.getFormatName())) {
					throw notAPhoto();
				}
				int width = reader.getWidth(0);
				int height = reader.getHeight(0);
				if ((long) width * height > MAX_PIXELS) {
					throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "That photo has too many pixels");
				}
				return Math.max(width, height);
			}
			finally {
				reader.dispose();
			}
		}
	}

	private static ResponseStatusException notAPhoto() {
		return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please choose a JPEG or PNG photo");
	}

}
