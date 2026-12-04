package dev.vitrail.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EntityFrameNonfiniteTest {
	@Test
	void invalidFaceDoesNotOverwriteTheNormal() {
		float[] normal = {0, 0, 1};
		assertFalse(EntityFrame.faceNormal(normal, Float.NaN, 0, 0, 1, 0, 0,
				1, 1, 0, 0, 1, 0));
		assertEquals(1.0F, normal[2]);
		assertFalse(EntityFrame.faceNormal(normal, 0, 0, 0, Float.MAX_VALUE, 0, 0,
				Float.MAX_VALUE, Float.MAX_VALUE, 0, 0, Float.MAX_VALUE, 0));
		assertEquals(1.0F, normal[2]);
	}

	@Test
	void tinyUvSpanDoesNotProduceZeroTangent() {
		int packed = EntityFrame.tangent(0, 0, 1, false,
				0, 0, 0, 0, 0,
				1, 0, 0, 1e-30F, 0,
				0, 1, 0, 0, 1);
		assertTrue(Math.abs(EntityFrame.unpack(packed, 0)) > 0.9F);
	}

	@Test
	void nonFiniteTangentFallsBackToFlat() {
		assertEquals(EntityFrame.FLAT, EntityFrame.tangent(0, 0, 1, false,
				0, 0, 0, 0, 0,
				Float.NaN, 0, 0, 1, 0,
				0, 1, 0, 0, 1));
	}
}
