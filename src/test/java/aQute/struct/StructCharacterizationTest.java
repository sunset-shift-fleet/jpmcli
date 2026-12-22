package aQute.struct;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import junit.framework.TestCase;

public class StructCharacterizationTest extends TestCase {

	public static class Sample extends struct {
		@Define(id = true)
		public String	name;
		public int		count;
		public List<String>	items	= list();
	}

	public static class NoIds extends struct {
		public String x;
	}

	public void testFieldsExcludeExtra() {
		// documents current behaviour: the count includes one more field than declared (javadoc says __extra is excluded)
		assertEquals(4, struct.fields(Sample.class).length);
		assertNotNull(struct.getField(Sample.class, "name"));
		assertNull(struct.getField(Sample.class, "missing"));
	}

	public void testDollarAccessors() throws Exception {
		Sample s = new Sample();
		s.$("name", "a");
		assertEquals("a", s.$("name"));
		assertEquals("a", s.name);
	}

	public void testEqualsAndHashUseIds() {
		Sample a = new Sample();
		a.name = "n";
		Sample b = new Sample();
		b.name = "n";
		b.count = 5;
		assertEquals(a, b);
		assertEquals("n".hashCode(), a.hashCode());
		b.name = "other";
		assertFalse(a.equals(b));
		assertFalse(a.equals(null));
		assertFalse(a.equals("n"));
	}

	public void testEqualsWithoutIdsIsFalseForDistinctInstances() {
		NoIds a = new NoIds();
		assertTrue(a.equals(a));
		assertFalse(a.equals(new NoIds()));
	}

	public void testHelpers() {
		assertTrue(struct.list().isEmpty());
		assertTrue(struct.map().isEmpty());
		assertTrue(struct.set().isEmpty());
	}

	public void testAsMap() {
		Sample s = new Sample();
		s.name = "n";
		s.count = 3;
		Map<String,Object> m = s.asMap();
		assertEquals("n", m.get("name"));
		assertEquals(Integer.valueOf(3), m.get("count"));
		assertTrue(m.containsKey("name"));
		// current behaviour: putting a boxed Integer into a primitive int field fails
		try {
			m.put("count", 7);
			fail();
		} catch (IllegalArgumentException e) {
			// expected
		}
		assertEquals(3, s.count);
	}

	public void testToJson() throws Exception {
		Sample s = new Sample();
		s.name = "n";
		s.count = 2;
		StringBuilder sb = new StringBuilder();
		s.toJson(sb);
		String json = sb.toString();
		assertTrue(json, json.contains("\"name\""));
		assertTrue(json, json.contains("\"n\""));
	}

	public void testStaticValidate() throws Exception {
		struct.validate(Patterns.SIMPLE_NAME_P, "abc");
		try {
			struct.validate(Patterns.SIMPLE_NAME_P, "1abc");
			fail();
		} catch (IllegalArgumentException e) {
			assertEquals("1abc does not match pattern: " + Patterns.SIMPLE_NAME, e.getMessage());
		}
		struct.validate(Pattern.compile("a+"), "aaa");
	}

	public void testPatterns() {
		assertTrue(Patterns.QUALIFIED_NAME_P.matcher("a.b-c").matches());
		assertTrue(Patterns.NUMMERIC_P.matcher("123").matches());
		assertFalse(Patterns.NUMMERIC_P.matcher("12a").matches());
		assertTrue(Patterns.SLASHED_PATH_P.matcher("a/b.c").matches());
	}

	public void testClone() throws Exception {
		Sample s = new Sample();
		s.name = "n";
		Sample c = (Sample) s.clone();
		assertNotSame(s, c);
		assertEquals("n", c.name);
	}
}
