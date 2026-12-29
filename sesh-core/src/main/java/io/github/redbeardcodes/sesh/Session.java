package io.github.redbeardcodes.sesh;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents an individual session.
 *
 * <p>Sessions must be treated as immutable (hence, using a record) and any updates must be performed
 * on new sessions, rather than mutating state.
 */
public record Session(
		String id,
		Instant createdAt,
		Instant updatedAt,
		Instant expires,
		boolean invalidated,
		Map<String, Object> attributes
) {
	public Session {
		attributes = Map.copyOf(attributes);
	}

	/**
	 * Create a new Session from only an ID. The default expiry is 10 minutes.
	 *
	 * @param id the ID to use for the session
	 * @return the new {@link Session}
	 **/
	public Session(String id) {
		Instant now = Instant.now();
		this(id, now, now, now.plus(10L, ChronoUnit.MINUTES), false, new HashMap<>());
	}

	/**
	 * Create a new Session from only an ID and expiration.
	 *
	 * @param id the ID to use for the session
	 * @param expiry {@link Instant} expiration time
	 * @return the new {@link Session}
	 **/
	public Session(String id, Instant expiry) {
		Instant now = Instant.now();
		this(id, now, now, expiry, false, new HashMap<>());
	}

	/**
	 * Retrieves an attribute from this session.
	 *
	 * @param name the attribute name
	 * @param type the expected attribute type
	 * @param <T> the attribute type
	 * @return the attribute value, or {@code null} if no attribute exists
	 * @throws IllegalStateException if the session has been invalidated or expired
	 * @throws ClassCastException if the attribute cannot be cast to the requested type
	 **/
	public <T> T get(String name, Class<T> type) {
		checkValid();
		return type.cast(attributes().get(name));
	}

	/**
	 * Returns a new session containing the specified attribute.
	 *
	 * <p>The current session is not modified. The returned session has an updated
	 * {@code updatedAt} timestamp.
	 *
	 * @param name the attribute name
	 * @param value the attribute value
	 * @return a new session containing the attribute
	 * @throws IllegalStateException if the session has been invalidated or expired
	 */
	public Session withAttributes(String name, Object value) {
		checkValid();
		Map<String, Object> copy = new HashMap<>(attributes);
		copy.put(name, value);
		return new Session(id, createdAt(), Instant.now(), expires(), invalidated(), Map.copyOf(copy));
	}

	/**
	 * Returns a new session with the specified attribute removed.
	 *
	 * <p>The current session is not modified. The returned session has an updated
	 * {@code updatedAt} timestamp. If the attribute does not exist, the returned
	 * session is otherwise unchanged.
	 *
	 * @param name the attribute name
	 * @return a new session without the specified attribute
	 * @throws IllegalStateException if the session has been invalidated or expired
	 */
	public Session remove(String name) {
		checkValid();
		Map<String, Object> copy = new HashMap<>(attributes);
		copy.remove(name);
		return new Session(id, createdAt(), Instant.now(), expires(), invalidated(), Map.copyOf(copy));
	}

	/**
	 * Invalidate a {@link Session}
	 *
	 * @return the invalidated {@link Session}
	 **/
	public Session invalidate() {
		return new Session(id, createdAt, updatedAt, expires, true, Map.copyOf(attributes));
	}

	private void checkValid() {
		if (invalidated)
			throw new IllegalStateException("Session has been invalidated.");
		if (!Instant.now().isBefore(expires()))
			throw new IllegalStateException("Session has expired.");
	}

}
