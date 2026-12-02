<div align="center">

[![Upstream](https://img.shields.io/badge/upstream-TigerVNC%20java%2F%20009df04a-1f883d?style=flat-square)](.)
[![Idle](https://img.shields.io/badge/headless%20client-1.7%25%20idle-1f883d?style=flat-square)](.)
[![API](https://img.shields.io/badge/OculiX%20API-compatible-8250df?style=flat-square)](.)
[![Viewer](https://img.shields.io/badge/viewer-starts-0969da?style=flat-square)](.)
[![Contributor](https://img.shields.io/badge/contributor-David%20Young-1f883d?style=flat-square)](.)

</div>

3.0.0 brings a second sync with upstream TigerVNC, six fixes from David Young and four of mine. For OculiX, two effects show right away: an idle VNC session no longer takes a whole core, and zero-length fields no longer kill the reader threads. The Swing viewer starts again.

## 🔄 Second sync with upstream TigerVNC

`com/tigervnc/**` is resynchronised with TigerVNC's `java/` directory at commit `009df04a` (2026-10-31, development version 1.16.80). In practice:

- read buffers grow with the item asked for, up to 32 MB;
- every message reader waits for its whole message before reading;
- the TLS handshake fails cleanly, grows its buffer and writes under a lock; certificate files are closed on every path;
- the Tight palette index is read as an unsigned byte;
- a JPEG that cannot be decoded is reported, not dereferenced;
- any failure in a decoder thread reaches the connection;
- an empty rectangle is neither copied nor drawn.

In the viewer: the connection closes once and frees what it holds, the clipboard is sent off the UI thread, the window title and the cursor are set on the event thread, and lock keys no longer bounce between the viewer and the server.

The headless adaptations of `CSecurityTLS.java` (October 2026) are kept where upstream differs.

## 🐛 Six fixes from @davidyoung8196504567-sudo

- **#16**: the handshake survives a security-types message split right after its count (#19).
- **#20**: a zero-length field no longer throws "/ by zero" (#21). With 2.0.4, OculiX 5.0.0 hit it for real in the runner: the reader threads died. With 3.0.0, no error left.
- **#15**: the depth-16 colour model is built from the pixel format. In 5-6-5, green no longer loses its low bit and blue is no longer read from the wrong bits (#22). OculiX's headless capture isn't affected, since it asks for 32 bits; the viewer is.
- **#12**: the viewer's images are packaged in the jar, and the Swing viewer starts (#23).
- **#18**: `refreshFramebuffer(x, y, w, h)` requests w × h, not (w − x) × (h − y) (#24).
- **#25**: the viewer no longer spins when idle, and Windows keeps reading the socket (#28).

## 🧊 The headless client no longer takes a core when idle (#29)

With no complete message to read, `VNCClient`'s reader thread looped without a pause. It now pauses for 2 ms, without holding the socket's lock, so keys and mouse events go out without waiting.

Measured with OculiX 5.0.0 in the runner, TK5 + KICKS, same machine:

| | 2.0.4 | 3.0.0 |
|---|---|---|
| Idle session, 10 s | 99.1 % of one core | 1.7 % |
| "HERC01" + Enter | 0.34 s | 0.21 s |
| "CUL8TR" + Enter | 0.39 s | 0.20 s |

## 🔐 VNC user name (#17)

`VNCClient.connect` now takes a user name (a five-argument overload; the old signature stays). The headless client hands it over when given one, as macOS screen sharing for instance requires. Checked in CI on macOS 15: "Authentication success!" with the name, failure without it.

## 🚪 A failed connection says so (#26)

The viewer keeps the reason a session ended and shows it. When the password is refused, it offers "Try again?". A connection without a tunnel no longer loads jsch.

## 🎛️ A parameter needs no dash (#27)

The usage text has always announced `<param>=<value>` as a valid form, but an argument without a leading dash was taken as the server name. `VncViewer ScalingFactor=60 HOST::PORT` crashed (`BufferOverflowException`) when the host was longer than the parameter, and silently dropped the setting when it was shorter. Such an argument is now read as a parameter when it names one, and stays the server name otherwise. Reported by @davidyoung8196504567-sudo; inherited from TigerVNC's Java viewer.

The test for it builds two viewers in the same JVM, and that found a second inherited defect: the second viewer left the chain of configurations pointing at itself, and the lookup of an unknown parameter name never ended (`StackOverflowError`). A configuration already in the chain is no longer chained again. The shipped viewer is built once per process and never met it; code which embeds the class could.

## ⚠️ Known limitation

Two server names in a row still overflow the server name buffer.

## Migration

```xml
<dependency>
  <groupId>io.github.oculix-org</groupId>
  <artifactId>tigervnc-java-oculix</artifactId>
  <version>3.0.0</version>
</dependency>
```

The methods OculiX calls keep their signatures. `connect` gains an overload with a user name.

## Credits

- @davidyoung8196504567-sudo for the six fixes, each with its test and its measurement, and for the issues that came before them.
- Brian P. Hinz and the TigerVNC contributors, for the code of the sync.

Previous release: [v2.0.4](https://github.com/oculix-org/tigervnc-java-oculix/releases/tag/v2.0.4).

🦎
