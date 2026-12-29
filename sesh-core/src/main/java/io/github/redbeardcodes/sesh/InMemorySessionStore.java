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
		sessions.computeIfPresent(id, (key, session) -> {
			Instant now = Instant.now();
			if (isUnavailable(session, now)) {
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
		sessions.computeIfPresent(session.id(), (id, current) -> {
			Instant now = Instant.now();
			if(isUnavailable(current, now)) {
				return current.invalidated() ? current : current.invalidate();
			}
			if(isUnavailable(session, now)) {
				return session.invalidated() ? session : session.invalidate();
			}
			return session;
		});
	}

	@Override
	public Optional<Session> update(String id, UnaryOperator<Session> update) {
		AtomicReference<Session> result = new AtomicReference<>();

		sessions.computeIfPresent(id, (key, current) -> {
			Instant now = Instant.now();
			if (isUnavailable(current, now)) {
				return current.invalidated() ? current : current.invalidate();
			}
			Session updated = update.apply(current);
			if (updated == null) throw new IllegalStateException("Session update must not return null.");
			if (!id.equals(updated.id())) throw new IllegalStateException("An update cannot change the session ID.");
			if(isUnavailable(updated, Instant.now())) {
				return updated.invalidated() ? updated : updated.invalidate();
			}
			result.set(updated);
			return updated;
		});
		return Optional.ofNullable(result.get());
	}

	@Override
	public void delete(String id) {
		Session session = sessions.remove(id);
		if (session != null)
			session.invalidate();
	}

	private boolean isUnavailable(Session session, Instant now) {
		return session.invalidated() || !session.expires().isAfter(now);
	}
}
