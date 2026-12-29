# YouTube integration notes

The app integrates YouTube using the official YouTube Data API v3 for public video, channel and playlist metadata, and YouTube's embedded IFrame player for video/playlist playback inside the app.

The separately supplied NewPipe Extractor ZIP was reviewed but its stream-extraction code was not wired into the app. It requires a host-provided downloader initialization and would expose extracted media stream URLs for detached playback. This project intentionally does not extract YouTube audio or offer background playback of YouTube content. Use the embedded player for YouTube playback. The independent Media3 engine is for local audio and direct audio URLs that the user is authorized to play.

## Configure the Data API key

1. Enable **YouTube Data API v3** in Google Cloud Console.
2. Create an API key and restrict it to YouTube Data API v3.
3. Add `YOUTUBE_API_KEY=your_key` to the project's untracked `local.properties` file or provide it as a Gradle project property/environment variable in CI.
4. Do not commit the key. An API key packaged in an Android client can be extracted; apply API restrictions and quota monitoring. For stronger protection, use a backend proxy you control.

Search types supported by the app: `video`, `channel`, and `playlist`. Videos and playlists open in the embedded YouTube player. Channel search results expose channel metadata; the channel page can be opened through a YouTube URL.

## Policy and limitations

- YouTube playback is supplied by the official embedded player.
- No YouTube audio extraction, stream URL harvesting, DRM circumvention, or restricted-content download is implemented.
- Embedded player availability, ads, playback restrictions and account/region availability are controlled by YouTube.
- YouTube Data API quota and API key restrictions apply.
