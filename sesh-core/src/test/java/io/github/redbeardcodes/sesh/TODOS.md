| Test | Reason |
|---|---|
| Verify delete() makes load() empty | Current create/destroy test doesn't actually verify deletion. |
| Save an old session after invalidation | Ensures invalidation cannot be undone by stale state. |
| Concurrent updates to different attributes | Verifies that update() doesn't lose changes. |
| Update after expiration | Verifies expired sessions cannot be revived. |
