# hex2

A rewrite of [Hex](https://github.com/hakanai/hex) in Compose for Desktop.
Still very early days.

The build system is Gradle with Multiplatform, so if you'd like to try
getting it running on Android, iOS, web, or whatever, be my guest.

Status:
- The hex viewer itself is mostly working, but lacks keyboard shortcuts
  and perhaps some polish.
- Module organization is still a mess.
- Dark mode UI works, but may turn on in cases when it shouldn't.
  It's tough to know.
- Testing has only occurred on Windows, so behavior elsewhere is still
  a mystery.
- Absolutely no annotation support yet. That's probably next.

Longer term plans:
- Replace my old scripting interface to define structs with
  [Kaitai Struct](https://kaitai.io/), turning this into hopefully
  a better IDE for Kaitai.


## Building

./gradlew run 
