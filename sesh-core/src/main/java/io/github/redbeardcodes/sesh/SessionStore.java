package io.github.redbeardcodes.sesh;

import java.util.Optional;
import java.util.function.UnaryOperator;

/**
 * Provides storage and retrieval of sessions.
 *
 * <p>Implementations must support concurrent access from multiple threads.
 * Session creation, retrieval, persistence, and deletion must be
 * thread-safe.
 *
 * <p>Implementations must prevent invalidated sessions from being
 * persisted or resurrected.
 */
public interface SessionStore {
	Session create();
	Optional<Session> load(String id);

	/**
	 * Persists a replacement for an existing session.
	 *
	 * <p>This replaces the complete stored session and is therefore
	 * last-write-wins when multiple callers save different snapshots.
	 * Use {@link #update(String, UnaryOperator)} when changes must be
	 * applied against the latest stored session.
	 *
	 * @param session the session to persist
	 **/
	void save(Session session);

	/**
	 * Atomically updates an existing session.
	 *
	 * <p>The operator is applied to the latest stored session. Implementations
	 * must ensure that concurrent updates to the same session are serialized
	 * or otherwise protected against lost updates.
	 *
	 * <p>The operator must not perform external side effects. An implementation
	 * may invoke it more than once when using optimistic concurrency.
	 *
	 * @param id the session ID
	 * @param update the operation to apply
	 * @return the updated session, or empty if the session is unavailable
	 **/
	Optional<Session> update(String id, UnaryOperator<Session> update);

	void delete(String id);
}
