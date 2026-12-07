# QRchat protocol

🇬🇧 **English** · 🇷🇺 [Русский](../ru/PROTOCOL.md)

This description lets other clients talk to the Android app.

## 1. Connection codes (QR or text)
One code = a string like `PREFIX|ufrag;pwd;fingerprint;candidates`

- Prefix `O|` — invitation (offer), `A|` — reply (answer)
- `ufrag`, `pwd` — ICE parameters
- `fingerprint` — SHA-256 DTLS certificate fingerprint, base64 (32 bytes)
- `candidates` — up to 6 addresses separated by commas: `h<IPv4>:<port>` (local) or `s<IPv4>:<port>` (external, via STUN); UDP only

A minimal SDP for a WebRTC data channel (`m=application … webrtc-datachannel`) is built from these values.

Order: A shows `O|…`, B scans it and shows `A|…`, A scans the reply. If the chat does not open within 25 seconds after the reply is accepted, the app creates a fresh code.

## 2. Data channel
A single text channel named `chat`, created by whoever showed the invitation. Each message is a UTF-8 string whose first character is the type. The field separator is the character `\u001F` (SEP).

| Prefix | Type | Content |
|---|---|---|
| `\u0001` | HELLO | profile JSON (both sides send it when the channel opens) |
| `\u0002` | Message | `id SEP reply-to SEP effect [SEP formatting] SEP text` |
| `\u0003` | Edit | `id SEP [formatting SEP] new text` |
| `\u0004` | Delete | `id` |
| `\u0005` | Reaction | `id SEP emoji` (empty string removes it) |

A string without a prefix is treated as a plain text message.

### HELLO (JSON)
`id` — permanent identifier, `n` — name, `p` — nickname, `t` — tag, `s` — emoji status, `e` — background emoji, `o` — show "online", `l` — list of links, `b` — bio, `d` — birth date (the last two are optional).

### Formatting
An array of ranges in JSON: `[["b",0,5,""],["c",6,10,"#FF0000"]]` — type, start, end (in UTF-16 characters), argument.

Types: `b` bold, `i` italic, `m` monospace, `s` strikethrough, `u` underline, `q` quote, `sp` hidden text, `l` link (argument is the address), `c` colour (argument is `#RRGGBB`).
Only http, https, mailto and tel link schemes are allowed. At most 200 ranges per message.

Older clients without formatting support still receive plain text: the formatting field is added only when it is non-empty.
