# Exposure Friends Gallery 0.10.0
Minecraft 1.21.1 / NeoForge 21.1.267 / Java 21.
Copy Exposure 1.9.21 and Exposure Catalog 1.1.2 into libs, run build.bat. Install the new JAR on host and all clients; remove old addon JAR. Back up the world first.

Changes: photo-aligned sidebar, centered photo/panel group, gray localized comment hint, disabled empty submission, small top-left photographer avatars on thumbnails, selected photographer avatar in filter button, avatars in photo detail/voter/comment lists. Online profiles are reused; offline UUID resolution uses server frame history and saved commenter/voter identities. Client uses Minecraft's official skin service and texture cache with cached profile properties in config/friendsgallery-skins.properties. Requests are queued and rate-limited. Unknown profiles and failed requests can show default skins; historical commenters without recoverable UUIDs may not have their real skin. Cache is client-local. Existing gallery data and translation keys retained; new world file friendsgallery-avatars.properties records player identities.　

Build/runtime not verified in this environment. Test offline after reconnect and after restarting the client; verify both host/client, small GUI sizes and long lists. The original unit tests cover metadata/likes/export filenames only, not GUI or skin networking.
