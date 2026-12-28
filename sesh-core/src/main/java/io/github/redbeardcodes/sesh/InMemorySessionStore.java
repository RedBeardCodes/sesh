package io.github.redbeardcodes.sesh;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.UnaryOperator;

public class InMemorySessionStore implements SessionStore {

	private final ConcurrentHashMap<String, Session> sessions = new ConcurrentHashMap<String, Session>();

	@Override
	public Optional<Session> load(String id) {
		AtomicReference<Session> result = new AtomicReference<>();
		Instant now = Instant.now();
		sessions.computeIfPresent(id, (key, session) -> {
			if (sessionValid(session, now)) {
				return session.invalidated() ? session : session.invalidate();
			}
			result.set(session);
			return session;
		});
		return Optional.ofNullable(result.get());
	}

	@Override
	public Session create() {
		Session session;
		do {
			String id = "Session" + UUID.randomUUID();
			session = new Session(id);
		} while (sessions.putIfAbsent(session.id(), session) != null);
		return session;
	}

	@Override
	public void save(Session session) {
		Instant now = Instant.now();
		if (!sessionValid(session, now))
			this.delete(session.id());
		else
			sessions.put(session.id(), session);
	}

	@Override
	public Optional<Session> update(String id, UnaryOperator<Session> update) {
		return Optional.empty();
	}

	@Override
	public void delete(String id) {
		Session session = sessions.remove(id);
		if (session != null)
			session.invalidate();
	}

	private boolean sessionValid(Session s, Instant now) {
		return s != null || !s.invalidated() || s.expires().isAfter(now);
	}
}
