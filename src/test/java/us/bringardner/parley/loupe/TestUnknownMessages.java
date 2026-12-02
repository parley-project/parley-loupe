package us.bringardner.parley.loupe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/** A server answers what it does not understand with an error, where there is an id to answer. */
public class TestUnknownMessages {

	private final List<String> sent = new ArrayList<>();
	private final List<Throwable> errors = new ArrayList<>();

	private LoupeEndpoint endpoint() {
		LoupeEndpoint e = new LoupeEndpoint(sent::add, null);
		e.setErrorListener(errors::add);
		return e;
	}

	@Test
	public void unknownShapeWithIdGetsError() {
		endpoint().receive("{\"id\":7,\"bogus\":1}");
		assertEquals(1, sent.size());
		assertTrue(sent.get(0).contains("\"id\":7"), sent.get(0));
		assertTrue(sent.get(0).contains("\"error\""), sent.get(0));
		assertEquals(1, errors.size());
	}

	@Test
	public void nonStringMethodGetsError() {
		endpoint().receive("{\"id\":\"a\",\"method\":5}");
		assertEquals(1, sent.size());
		assertTrue(sent.get(0).contains("\"id\":\"a\""), sent.get(0));
		assertTrue(sent.get(0).contains("\"error\""), sent.get(0));
	}

	@Test
	public void noIdIsOnlyReported() {
		endpoint().receive("{\"bogus\":1}");
		endpoint().receive("{\"method\":5}");
		assertTrue(sent.isEmpty());
		assertEquals(2, errors.size());
	}
}
