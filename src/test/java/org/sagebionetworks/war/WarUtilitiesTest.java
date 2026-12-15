package org.sagebionetworks.war;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.apache.commons.io.FileUtils;
import org.junit.Before;
import org.junit.Test;

public class WarUtilitiesTest {

	String[] files;

	@Before
	public void before() {

		files = new String[] { "WEB-INF/web.xml", "WEB-INF/lib/fake.jar",
				"WEB-INF/classes/org/sagebioneworks/sample.java", "META-INF/MANIFEST.MF", "index.html" };
	}

	@Test
	public void testZipAndUnzipWar() throws IOException {
		File tempDir = null;
		File tempWar = null;
		try {
			tempDir = Files.createTempDirectory("start-war").toFile();
			// Add some files to the dir
			writeTestFilesToDirectory(tempDir);
			// Create a war from the dir
			tempWar = File.createTempFile("TestWar", ".war");
			// call under test
			WarUtilities.zipDirectoryToWar(tempDir, tempWar);
			// delete the temp dir
			FileUtils.deleteDirectory(tempDir);
			// create a new temp
			tempDir = Files.createTempDirectory("end-war").toFile();
			// call under test
			WarUtilities.unzipWarToDirectory(tempWar, tempDir);
			// validate the results
			validateFiles(tempDir);
		}finally {
			if(tempDir != null) {
				FileUtils.deleteDirectory(tempDir);
			}
			if(tempWar != null) {
				tempWar.delete();
			}
		}
	}

	@Test
	public void testUnzipWarWithEntryOutsideTargetDirectory() throws IOException {
		Path outer = Files.createTempDirectory("zip-slip");
		try {
			File targetDir = Files.createDirectory(outer.resolve("target")).toFile();
			for (String entryName : new String[] { "../evil", "WEB-INF/../../evil",
					outer.resolve("absolute-evil").toString() }) {
				File war = outer.resolve("crafted.war").toFile();
				writeWar(war, "index.html", entryName);
				String message = assertThrows(IOException.class, () -> {
					// call under test
					WarUtilities.unzipWarToDirectory(war, targetDir);
				}).getMessage();
				assertEquals("WAR entry is outside of the target directory: " + entryName, message);
				assertFalse(entryName, Files.exists(outer.resolve("evil")));
				assertFalse(entryName, Files.exists(outer.resolve("absolute-evil")));
				// Entries before the offending one stay inside the target directory.
				assertTrue(new File(targetDir, "index.html").exists());
			}
		} finally {
			FileUtils.deleteDirectory(outer.toFile());
		}
	}

	private static void writeWar(File war, String... entryNames) throws IOException {
		try (OutputStream out = Files.newOutputStream(war.toPath()); ZipOutputStream zip = new ZipOutputStream(out)) {
			for (String entryName : entryNames) {
				zip.putNextEntry(new ZipEntry(entryName));
				zip.write(entryName.getBytes(StandardCharsets.UTF_8));
				zip.closeEntry();
			}
		}
	}

	public void validateFiles(File directory) throws IOException {
		for(String fileName: files) {
			File file = new File(directory, fileName);
			assertTrue(file.exists());
			byte[] encoded = Files.readAllBytes(file.toPath());
			String contents =  new String(encoded, "UTF-8");
			assertEquals(fileName, contents);
		}
	}

	public void writeTestFilesToDirectory(File directory) throws IOException {
		for (String fileName : files) {
			File file = new File(directory, fileName);
			FileUtils.write(file, fileName, "UTF-8");
		}
	}
}
