package io.github.redbeardcodes.sesh;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class InMemorySessionTest {

	@Test
	public void testThatNewSessionsAreSuccessfullyCreated() {
		Session s = new Session("TestSessionSuccess");
		Assertions.assertEquals(Duration.ofMinutes(10), Duration.between(s.createdAt(), s.expires()));
	}

	@Test
	public void testThatDataCanBeAddedToAndRetrievedFromSessions() {
		Session s = new Session("TestAddingSessionData").withAttributes("foo", "bar");
		Assertions.assertEquals(s.get("foo", String.class), "bar");
	}

	@Test
	public void testThatRemovedDataIsRetrievedAsNull() {
		Session s = new Session("TestRemovingSessionData").withAttributes("foo", "bar");
		Assertions.assertEquals(s.get("foo", String.class), "bar");
		Session updated = s.remove("foo");
		Assertions.assertNull(updated.get("foo", String.class));
	}

	@Test
	public void testThatInvalidatedSessionsAreEmpty() {
		Session s = new Session("TestInvalidatedSession")
			.withAttributes("foo", "bar")
			.withAttributes("fizz", "buzz");
		Assertions.assertEquals(s.attributes().get("foo").toString(), "bar");
		Assertions.assertEquals(s.attributes().get("fizz").toString(), "buzz");
		Session updated = s.invalidate();
		Assertions.assertThrows(IllegalStateException.class, () -> updated.get("foo", String.class));
		Assertions.assertTrue(updated.invalidated());
	}

	@Test
	public void testThatExpiredSessionsAreNotUsable() {
		Instant now = Instant.now();
		Session s = new Session("TestExpiredSession",
				now.minus(3, ChronoUnit.DAYS),
				now.minus(3, ChronoUnit.DAYS),
				now.minus(3, ChronoUnit.DAYS),
				false,
				Map.of()
			);
		Assertions.assertFalse(now.isBefore(s.expires()));
		Assertions.assertThrows(IllegalStateException.class, () -> s.get("foo", String.class));
	}
}
