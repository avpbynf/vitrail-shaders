package dev.vitrail.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.vitrail.pack.id.NameIds;
import dev.vitrail.pack.source.ShaderPackSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Holds {@link PackNameIds#trim} to Iris's {@code minecraft:trim_<material>} convention across both
 * 26.2's bare material suffix and 26.3's palette path.
 */
class PackNameIdsTest {

	@TempDir
	Path pack;

	@AfterEach
	void reset() {
		PackNameIds.install(NameIds.empty(), NameIds.empty());
	}

	@Test
	void mapsPalettePathAndBareSuffixToTrimItemId() throws IOException {
		installItems("item.11010 = trim_gold", "item.11011 = minecraft:trim_diamond");

		assertEquals(11010, PackNameIds.trim("trim/gold"));
		assertEquals(11010, PackNameIds.trim("trims/color_palettes/gold"));
		assertEquals(11010, PackNameIds.trim("gold"));
		assertEquals(11011, PackNameIds.trim("trim/diamond"));
	}

	@Test
	void returnsNoneForUnmappedTrimWhenItemTableIsPresent() throws IOException {
		installItems("item.11010 = trim_gold");

		assertEquals(NameIds.NONE, PackNameIds.trim("trim/copper"));
	}

	@Test
	void returnsZeroWhenPackShipsNoItemTable() {
		PackNameIds.install(NameIds.empty(), NameIds.empty());

		assertEquals(0, PackNameIds.trim("trim/gold"));
	}

	@Test
	void dropsCachedTrimIdsWhenNewPackIsInstalled() throws IOException {
		installItems("item.11010 = trim_gold");
		assertEquals(11010, PackNameIds.trim("trim/gold"));

		installItems("item.22020 = trim_gold");
		assertEquals(22020, PackNameIds.trim("trim/gold"));
	}

	private void installItems(String... lines) throws IOException {
		Path shaders = Files.createDirectories(this.pack.resolve("shaders"));
		Files.write(shaders.resolve("item.properties"), List.of(lines));
		try (ShaderPackSource source = ShaderPackSource.open(this.pack)) {
			PackNameIds.install(NameIds.empty(), NameIds.read(source, Map.of(), NameIds.Kind.ITEM));
		}
	}
}
