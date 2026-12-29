package io.github.redbeardcodes.sesh;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

@TestInstance(Lifecycle.PER_CLASS)
public class InMemorySessionStoreTest {

	InMemorySessionStore sessionStore;

	@BeforeAll
	public void setup() {
		sessionStore = new InMemorySessionStore();
	}

	@Test
	public void testThatSessionStoreCreatesAndDestroysNewSession() {
		Session session = sessionStore.create();
		Assertions.assertFalse(session.invalidated());
		sessionStore.delete(session.id());
		Session updated = session.invalidate();
		Assertions.assertTrue(updated.invalidated());
	}

	@Test
	public void testThatSessionsThatAreInvalidatedAreNullWhenCalledViaLoad() {
		Session session = sessionStore.create();
		Assertions.assertFalse(session.invalidated());
		Optional<Session> invalidated = sessionStore.update(session.id(), Session::invalidate);
		Assertions.assertTrue(invalidated.isEmpty());
	}

	@Test
	public void testThatSessionsAreUpdatedSuccessfully() {
		Session session = sessionStore.create();
		Assertions.assertFalse(session.invalidated());
		Optional<Session> updated = sessionStore.update(session.id(), sessionToUpdate -> sessionToUpdate.withAttributes("foo", "bar"));
		Assertions.assertFalse(updated.isEmpty());
		Session s = updated.get();
		Assertions.assertEquals("bar", s.get("foo", String.class));
		Assertions.assertNull(session.get("foo", String.class));
	}

	@Test
	public void testThatSessionsThatAreExpiredAreNullWhenCalledViaLoad() {
		Instant now = Instant.now();
		Session session = new Session("Expired",
				now.minus(3, ChronoUnit.DAYS),
				now,
				now.minus(3, ChronoUnit.DAYS).plus(10, ChronoUnit.MINUTES),
				false,
				Map.of());
		sessionStore.save(session);
		Assertions.assertFalse(session.invalidated());
		Optional<Session> expired = sessionStore.load("Expired");
		Assertions.assertTrue(expired.isEmpty());
	}
}
