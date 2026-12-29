# sesh

Framework-agnostic session handling for Java applications.

`sesh` provides a small API for creating, accessing, updating, and invalidating application sessions. It separates session state from session storage, allowing applications to use different storage implementations without coupling session handling to a particular framework or persistence technology.

## Modules

| Module | Description |
|---|---|
| `sesh-core` | Session model and storage interface |
| `sesh-bom` | Dependency version management |

## Getting Started

Create a session using the included in-memory implementation:

```java
SessionStore store = new InMemorySessionStore();

Session session = store.create();
```

Sessions support attributes and immutable updates:

```java
Session updated = session
    .withAttributes("userId", 12345L)
    .withAttributes("username", "john");

Long userId = updated.get("userId", Long.class);
```

Removing an attribute returns a new session:

```java
Session updated = session.remove("username");
```

Invalidating a session prevents further attribute access:

```java
Session invalidated = session.invalidate();

store.save(invalidated);

// or

Session invalidated = store.update(session.id(), Session::invalidate);
```

##### Attribute values

A session's attribute map is immutable. However, immutability is shallow: objects stored as attribute values are not copied or made immutable by `sesh`. Calls to `withAttribute`, `remove`, and `invalidate` on the `Session` will return an unmodifiable map using `Map.copyOf(attributes)`.

Applications are responsible for treating attribute values as immutable or managing their mutability independently. If an attribute value is mutable, changes to that object may be visible through multiple references to the same session value.

## Session Storage

`SessionStore` defines the storage contract:

```java
public interface SessionStore {
    Session create();
    Optional<Session> load(String id);
    void save(Session session);
	Optional<Session> update(String id, UnaryOperator<Session> update);
    void delete(String id);
}
```

The included `InMemorySessionStore` provides a concurrent, in-memory implementation suitable for development, testing, and applications that do not require persistent sessions.

Applications can provide their own implementations to support database-backed, distributed, or other forms of session storage.

Implementations must support concurrent access and prevent invalidated sessions from being persisted or resurrected.

## Session Defaults

Sessions created with the default constructor have a 10-minute expiration.

An explicit expiration can also be provided:

```java
Session session = new Session(
    "session-id",
    Instant.now().plus(30, ChronoUnit.MINUTES)
);
```

Session updates preserve the original creation time and expiration.

## Requirements

- Java 21+
- Maven

## License

Apache License 2.0
