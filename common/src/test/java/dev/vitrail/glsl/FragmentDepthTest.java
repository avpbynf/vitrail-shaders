package dev.vitrail.glsl;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.BitSet;
import java.util.Map;
import dev.vitrail.pack.model.ProgramStage;
import dev.vitrail.pack.source.ExpansionStats;
import dev.vitrail.pack.source.IncludeExpander.ExpandedUnit;
import org.junit.jupiter.api.Test;

class FragmentDepthTest {
	private static String translate(String source) {
		var lines = source.lines().toList();
		var live = new BitSet();
		live.set(0, lines.size());
		var unit = new ExpandedUnit("depth-test.fsh", lines, "150",
				ExpansionStats.NONE, live, Map.of());
		return GlslTranslator.translate(unit, ProgramStage.FRAGMENT,
				"gbuffers_entities_translucent").text();
	}

	@Test
	void conditionalDepthWriteIsInitialisedBeforeThePackRuns() {
		String text = translate("""
				#version 150
				out vec4 color;
				void main() {
					color = vec4(1.0);
					if (gl_FragCoord.x > 10.0) gl_FragDepth = 0.25;
				}
				""");
		assertTrue(text.contains("gl_FragDepth = gl_FragCoord.z;"));
		assertTrue(text.indexOf("gl_FragDepth = gl_FragCoord.z;") < text.lastIndexOf("ofPackMain();"));
	}

	@Test
	void ordinaryFragmentKeepsEarlyDepthTesting() {
		assertFalse(translate("""
				#version 150
				out vec4 color;
				void main() { color = vec4(1.0); }
				""").contains("gl_FragDepth"));
	}

	@Test
	void depthOnlyFragmentDoesNotCallMissingColourOrderingFunction() {
		String text = translate("""
				#version 150
				void main() {
					if (gl_FragCoord.x > 10.0) gl_FragDepth = 0.25;
				}
				""");
		assertTrue(text.contains("gl_FragDepth = gl_FragCoord.z;"));
		assertFalse(text.contains("ofOrderOutputs();"));
	}
}
