# IUFYE Android / Backend contract

The native Android client talks only to the IUFYE Express API. PostgreSQL is private to the server; database credentials and signing secrets must never ship in the APK.

## Authentication

- `POST /api/auth/register` — { username, displayName, password }
- `POST /api/auth/login` — { username, password }
- `POST /api/auth/refresh` — { refreshToken }
- `POST /api/auth/logout` — revoke current refresh session
- `GET /api/me` — current account
- `PATCH /api/me` — update display name, bio, avatar

Passwords are hashed with Argon2id on the server. Access tokens are short-lived. Refresh tokens are random, stored only as hashes in `user_sessions`, rotated on refresh, and revocable per device. Login and registration require rate limits and generic error messages.

## Conversations

- `GET /api/chats?cursor=...` — conversations for current user, newest activity first
- `POST /api/chats/direct` — create or return the existing direct conversation with a user
- `POST /api/chats/group` — create a group
- `GET /api/chats/:chatId/messages?before=...&limit=...` — cursor-paginated history
- `POST /api/chats/:chatId/messages` — persist a message
- `PATCH /api/messages/:messageId` — edit own message
- `DELETE /api/messages/:messageId` — soft-delete own message
- `POST /api/messages/:messageId/reactions` — add/remove reaction
- `POST /api/chats/:chatId/read` — update read marker

Every endpoint verifies the authenticated user's membership in the conversation. The server derives sender identity from the access token; it never trusts a client-supplied sender ID.

## Realtime Socket.IO contract

The socket handshake authenticates the short-lived access token. The server derives the user ID from the verified token.

Client -> server:
- `chat:join` { chatId } — join only after server-side membership check
- `chat:leave` { chatId }
- `chat:typing` { chatId, isTyping }
- `message:send` { chatId, clientId, text, replyToId? }

Server -> client:
- `message:new` { message }
- `message:updated` { message }
- `message:deleted` { messageId, chatId }
- `chat:typing` { chatId, userId, isTyping }
- `chat:read` { chatId, userId, lastReadMessageId }
- `presence:update` { userId, status, lastSeenAt }

The server persists a message before broadcasting it. A unique (sender_id, clientId) idempotency key will be added to prevent duplicate sends on reconnect. Rooms are never client-selected by arbitrary string; membership is checked before joining.

## Media

- `POST /api/uploads/presign` returns a short-lived upload URL and storage key after validating membership, MIME type, and size.
- `POST /api/chats/:chatId/messages` references the uploaded attachment.
- Downloads use short-lived signed URLs. Private media buckets are not public.

## Android implementation order

1. Retrofit API models and secure token storage.
2. Registration, login, refresh, logout.
3. Chat list and cursor-paginated message history.
4. Authenticated Socket.IO connection and reconnect handling.
5. Delivery/read state, typing, presence.
6. Private media uploads, voice notes, push notifications.
7. Group administration, privacy and blocking.

## Security baseline

- HTTPS only in production.
- Argon2id password hashes; no plaintext passwords or refresh tokens in logs.
- Store refresh tokens in Android Keystore-backed encrypted storage.
- Validate conversation membership for REST, Socket.IO, uploads, and downloads.
- Rate-limit login, registration, username search, and message creation.
- Keep service credentials and JWT signing keys on the server only.
- Do not claim end-to-end encryption until a reviewed E2EE protocol is implemented.
