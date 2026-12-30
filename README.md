# GoRealla: live video and photo annotation reference

This repository is **reference code**. Its main purpose is to show how annotation on live video and photos works, so the feature can be rebuilt in another project. The code comes from GoRealla, a real estate and construction app.

- **Building the feature?** Read this file top to bottom, then open the source files it names.
- **Copying code?** Read [Known problems](#9-known-problems-do-not-copy) first. Neither live recorder is correct as it stands.

Everything below was read from the source. The feature was not run against a live camera or backend while writing this. Points that rest on general browser knowledge are marked **(untested here)**.

Path shorthand used below:

| Shorthand | Path |
|---|---|
| `VUE/` | `gorealla-vue/src/` |
| `API/` | `gorealla-eclipse/src/main/java/com/heptanesia/gorealla/` |
| `DB/` | `gorealla-eclipse/database/` |

## Contents

1. [Where to look](#1-where-to-look)
2. [What the feature does](#2-what-the-feature-does)
3. [Architecture](#3-architecture)
4. [Component map](#4-component-map)
5. [Live video specification](#5-live-video-specification)
6. [Photo specification](#6-photo-specification)
7. [Data model](#7-data-model)
8. [Backend and API](#8-backend-and-api)
9. [Known problems, do not copy](#9-known-problems-do-not-copy)
10. [Rebuild checklist](#10-rebuild-checklist)
11. [Running the projects](#11-running-the-projects)

---

## 1. Where to look

Read these five files first, in this order:

1. `VUE/constants/pdf-pin.constants.js`: colours, types, shapes and defaults
2. `VUE/components/VideoRecordingDialog.vue`: annotating while the camera records
3. `VUE/components/video/FabricVideoViewer.vue`: annotating and replaying saved video, with correct coordinates
4. `VUE/components/gallery/FabricImageEditor.vue`: annotating photos, the most complete implementation
5. `API/service/impl/PdfPinServiceImpl.java`: saving, validating and numbering annotations

| Looking for | Open |
|---|---|
| Camera start-up and recording | `VUE/components/VideoRecordingDialog.vue`: `initializeCamera`, `startRecording`, `stopRecording`, `stopCamera` |
| Tap on live video to add a pin | Same file: `handleScreenTap`, `addPinWithColor`, `createPinOnCanvas` |
| Draw a shape on live video | Same file: `startDrawingShapeType`, `startDrawingShape`, `updateDrawingShape`, `finishDrawingShape` |
| Correct video coordinates with letterboxing | `VUE/components/video/FabricVideoViewer.vue`: `resizeCanvas`, `calculateCoordinateSystems` |
| Show annotations at the right moment | Same file: `handleTimeUpdate`, `updatePinShapeVisibility` |
| Timeline markers | Same file: `allTimelineItems`, `getTimelineMarkerStyle`, `seekToTimestamp` |
| Photo capture | `VUE/components/nodes/GalleryView.vue`: `handleCameraPhoto` |
| Photo pins and shapes | `VUE/components/gallery/FabricImageEditor.vue`: `createPinAt`, `createPinObject`, `createShapeObject` |
| Photo zoom and pan | Same file: `setupCanvasEvents`, `fitToViewportWithDebug`, `repositionPins`, `repositionShapes` |
| Save media, then annotations, then notes | Same file: `saveImageWithPinsAndShapes` |
| Annotation list panel | `VUE/components/gallery/LeftAnnotationsDrawer.vue`, `VUE/composables/useAnnotationsList.js` |
| Frontend state | `VUE/stores/pdf-pin.js`, `VUE/stores/gallery.js` |
| Frontend API calls | `VUE/services/api/pdf-pin.service.js`, `VUE/services/api/note.service.js` |
| REST endpoints | `API/controller/PdfPinController.java`, `API/controller/NodeGalleryController.java`, `API/controller/NoteController.java` |
| Tables | `DB/06.gorealladb-pdfpins.sql`, `DB/01.gorealladb.sql` (`NodeGallery`, `NodeNotes`) |

**Naming warning:** "Pdf" in `PdfDocumentPin`, `pdf-pins` and `pdfCoordinates` is historical. The same table, API and store hold annotations for photos, videos and PDFs, and both pins **and** shapes.

## 2. What the feature does

A user can mark up media and attach written notes to each mark.

| | Live video (while recording) | Recorded or saved video | Photo |
|---|---|---|---|
| Add pins | Yes: tap, then choose a colour | Yes | Yes |
| Draw shapes | Yes: rectangle, square, circle, triangle | Yes, in `FabricVideoViewer` | Yes |
| Tied to a moment in time | Yes | Yes | No |
| Move or resize | No | Yes, in `FabricVideoViewer` | Yes |
| Notes on a mark | No: added after recording stops | Yes | Yes |

Terms used throughout:

- **Pin**: a numbered, coloured circle at one point.
- **Shape**: a filled outline covering an area.
- **Annotation**: a pin or a shape.
- **Note**: text attached to an annotation, with optional @mentions.
- **Node**: the project item (for example a building unit) that the media belongs to.
- **Gallery item**: one stored photo, video or document. Its ID is `recCode`, sent as `nodeGalleryId`.

Two facts shape the whole design:

1. **Annotations are never burned into the media.** The video or image file is stored untouched. Annotations are separate records, drawn on a transparent canvas over it. An exported file shows no marks.
2. **Photos are annotated after capture, not on a live preview.** The device camera takes the photo, then an editor opens on the still image. Only video is annotated live.

## 3. Architecture

```text
 LIVE VIDEO                                   PHOTO
 getUserMedia --> <video> preview             Capacitor Camera.getPhoto --> data URL
       |              |                                       |
 MediaRecorder   Fabric canvas on top          FabricImage inside a Fabric canvas
       |              |                                       |
  WebM blob     pins[] + shapes[]              tempPins + tempShapes + tempNotes
       |              |                                       |
       +------ Save --+------------------- Save --------------+
                      |
     1. POST /gallery/upload      --> media file, returns recCode
     2. POST /pdf-pins            --> once per pin and once per shape
     3. POST /notes               --> once per note, flagId = annotation recCode
                      |
     Spring Boot --> MySQL: NodeGallery, PdfDocumentPin, PdfPinNote, NodeNotes
                      |
 REPLAY: load media, GET /pdf-pins/gallery/{id}/page/1, draw on canvas,
         and for video show each mark only near its timestamp
```

| Part | Used here |
|---|---|
| Drawing | Fabric.js `^6.7.1`: `Canvas`, `Circle`, `Rect`, `Polygon`, `Text`, `Group`, `Pattern`, `FabricImage` |
| UI and state | Vue `^3.4`, Quasar `^2.16`, Pinia `^3` |
| Photo capture | `@capacitor/camera` `^7` |
| Video capture | Browser APIs `getUserMedia` and `MediaRecorder` |
| Backend | Spring Boot 3.5, Java 21, MySQL with a JSON column for coordinates |

## 4. Component map

There are two generations of UI. Both use the same store, API and tables.

| File | Role | Opened from | Use it as reference for |
|---|---|---|---|
| `VUE/components/VideoRecordingDialog.vue` | Older live recorder | `GalleryTab.vue`, `ProjectNodeProperties.vue` | **Live recording and saving.** Better touch handling than the newer one, and its save sends valid data |
| `VUE/components/gallery/FabricVideoEditor.vue` | Newer recorder and player in one | `nodes/GalleryView.vue` | Layout, timeline, and switching between live and playback. **It cannot save a new recording as written** (problem 1) |
| `VUE/components/video/FabricVideoViewer.vue` | Saved video player with full editing | `MediaViewer.vue`, `GalleryItemViewer.vue` | **Playback, coordinates, moving and resizing** |
| `VUE/components/gallery/FabricImageEditor.vue` | Newer photo editor | `nodes/GalleryView.vue` | **All photo behaviour** |
| `VUE/components/image/FabricImageViewer.vue` | Older photo editor, with nearly the same script | `MediaViewer.vue`, `GalleryItemViewer.vue` | Nothing extra |
| `VUE/components/CameraCaptureDialog.vue` | Older post-capture photo dialog, pins only | `GalleryTab.vue`, `ProjectNodeProperties.vue` | A minimal pin-on-photo example |
| `VUE/components/gallery/LeftAnnotationsDrawer.vue` | Annotation list panel | The newer editors | List UI |
| `VUE/components/AnnotationsDrawer.vue` | Older list panel | `FabricImageViewer.vue` | Nothing extra |
| `VUE/components/NoteEditorOld.vue` | Note form with @mentions | The video and photo components | Note entry |

**Outside this feature:** `FabricPdfEditor.vue` and `FabricPdfViewer.vue` use the same store and API, with a real `page` number. `FabricAudioEditor.vue` has timestamped notes but no canvas.

## 5. Live video specification

Main references are `VideoRecordingDialog.vue` for recording and `FabricVideoViewer.vue` for playback.

### 5.1 Start the camera

`initializeCamera` requests the rear camera with audio:

```js
const stream = await navigator.mediaDevices.getUserMedia({
  video: { facingMode: 'environment', width: { ideal: 1920 }, height: { ideal: 1080 } },
  audio: true
})
videoElement.value.srcObject = stream
```

The `<video>` needs `autoplay muted playsinline`. Muting affects only the preview, not the recording. Android declares `CAMERA`, `RECORD_AUDIO` and `MODIFY_AUDIO_SETTINGS` in `gorealla-vue/android/app/src/main/AndroidManifest.xml`. Browsers allow `getUserMedia` only on HTTPS or localhost.

### 5.2 Layer the canvas over the video

Fabric turns one `<canvas>` into two: a lower one for drawing and an upper one for input.

```text
container (position: relative, overflow: hidden)
  video          z-index 1   absolute, pointer-events: none
  lower-canvas   z-index 2   absolute, 100% x 100%, pointer-events: none
  upper-canvas   z-index 3+  absolute, 100% x 100%, pointer-events: all
```

Create the canvas with a transparent background and `selection: false`, then size it to the container with `setDimensions`. In scoped CSS, target the generated canvases with `:deep(.upper-canvas)` and `:deep(.lower-canvas)`.

### 5.3 Record

`startRecording` clears earlier data, creates a `MediaRecorder` with `video/webm;codecs=vp9`, collects chunks in `ondataavailable`, and starts a timer. Pins and taps are accepted only while recording.

`stopRecording` stops the recorder and the timer. `onstop` then:

1. joins the chunks into a `video/webm` blob and creates an object URL
2. switches to preview mode
3. stops every camera track and disposes the live canvas
4. creates a **new** Fabric canvas for the preview on the next tick

There is no maximum recording length and no pause button.

### 5.4 Add a pin while recording

1. The user taps the video. `handleScreenTap` ignores the tap if not recording or if a shape is being drawn.
2. It takes `clientX/Y` from the mouse event, or from `changedTouches[0]` on `touchend`, and subtracts the container's position.
3. A speed-dial menu opens with five pin colours and four shapes.
4. Choosing a colour calls `addPinWithColor`. This stores the pin with its relative position and the current recording time, then draws it.

The menu needs `@click.stop` and `@touchend.stop`. Otherwise choosing an option also counts as a tap on the video.

In-memory pin:

```json
{
  "id": "pin-1760000000000-ab12cd34e",
  "type": "pin",
  "color": "RED",
  "timestamp": 12,
  "position": { "x": 0.42, "y": 0.31 },
  "displayPosition": { "x": 453.6, "y": 188.3 },
  "displayOrder": 1,
  "notes": []
}
```

Pin appearance everywhere: a circle of radius 12 px with a 2 px white stroke, shadow `rgba(0,0,0,0.3) 2px 2px 4px`, and the order number in bold white 10 px text. Circle and text form one `Group`, with its origin at the centre.

### 5.5 Draw a shape while recording

1. Choosing a shape calls `startDrawingShapeType`, which turns on drawing mode.
2. `mouse:down` creates a zero-size Fabric object at the start point.
3. `mouse:move` calls `updateDrawingShape`.
4. `mouse:up` calls `finishDrawingShape`. It rejects shapes under 20 px in either direction, converts the geometry to 0–1 values and stores it.

| Shape | Geometry while dragging from start to current point |
|---|---|
| `rectangle` | Left and top are the smaller values; width and height are the absolute differences |
| `square` | As rectangle, with both sides set to `min(width, height)` |
| `circle` | Centre is the midpoint; radius is half the drag distance |
| `triangle` | Points `(w/2, 0)`, `(0, h)`, `(w, h)` inside the drag box |

Live shapes are always solid red at 0.3 opacity with a 2 px stroke. There is no style choice while recording.

During recording, every mark stays on screen until recording stops.

### 5.6 Preview and playback

- **Coordinates:** `FabricVideoViewer.resizeCanvas` works out where the picture sits inside its container (`videoDisplayBounds`), leaving out black bars. All positions are relative to that box. See [7.1](#71-coordinates).
- **Visibility:** on each `timeupdate`, an annotation shows only when `Math.abs(currentTime - timestamp) <= 0.5` seconds. Hidden marks get opacity 0; visible shapes return to their saved opacity.
- **Timeline:** `allTimelineItems` groups marks into 0.1-second buckets. Each marker sits at `timestamp / duration * 100%`, and its tooltip shows a count if there are several. Clicking a marker seeks to that time.
- **New marks:** adding one during playback stores the video's `currentTime` as the timestamp, which is much more precise than the live timer.
- **Differences:** the preview inside `VideoRecordingDialog` shows all marks all the time. Clicking one there pauses the video and opens its notes.

### 5.7 Save

`VideoRecordingDialog.handleSave`:

1. Turn the object URL back into a `File` of type `video/webm`.
2. Upload it with `galleryStore.uploadSingleFile`. Read the new ID from `uploadResult.results[0].recCode`.
3. Call `pdfPinStore.setCurrentGallery(recCode)`. `createPin` refuses to run without it.
4. Call `pdfPinStore.createPin` for each pin, then for each shape, one after another. One failure does not stop the rest.
5. Refresh the gallery, emit `saved`, and close.

Upload metadata includes `title`, `tags`, `captureSource`, `captureDevice`, `recordingDuration`, `videoDuration`, `videoWidth`, `videoHeight`, `pinCount` and `shapeCount`.

Notes belong in a further step, as in [6.5](#65-save), but the video recorders do not do this correctly (problem 6).

### 5.8 Clean up

On close or unmount: stop every media track, clear the timer, revoke the object URL and dispose both Fabric canvases. Skipping this leaves the camera light on and leaks memory.

## 6. Photo specification

Main reference: `VUE/components/gallery/FabricImageEditor.vue`.

### 6.1 Capture

`GalleryView.handleCameraPhoto` calls:

```js
const photo = await Camera.getPhoto({
  quality: 90,
  allowEditing: false,
  resultType: CameraResultType.DataUrl,
  source: CameraSource.Camera
})
```

It then opens the editor with an unsaved item:

```json
{
  "isTemporary": true,
  "recCode": "temp-image-1760000000000",
  "nodeId": "<node recCode>",
  "fileUrl": "data:image/jpeg;base64,...",
  "mediaType": "Image",
  "originalFileName": "photo_2025-10-16T10:00:00.000Z.jpg",
  "captureSource": "camera",
  "uploadedDate": "2025-10-16T10:00:00.000Z"
}
```

`isTemporary` drives the editor. When true, marks are kept in memory until Save. When false, every change goes to the API at once.

`GalleryTab.vue` also supports choosing an existing photo (`CameraSource.Photos`), with quality 80.

### 6.2 Display

- The photo is a `FabricImage` inside the canvas, not an `<img>` behind it. It is not selectable.
- It is fitted with 40 px total padding, centred, and never enlarged: `scale = min(availableWidth / width, availableHeight / height, 1)`.
- **Zoom:** changes the image's scale, not the canvas zoom. Ctrl or Cmd plus the wheel zooms between 0.1 and 5.
- **Pan:** moves the image object. `repositionPins` and `repositionShapes` then recompute every mark from its 0–1 coordinates.
- Pins stay the same size on screen at any zoom. Shapes scale with the photo.

### 6.3 Modes

| Mode | Dragging or clicking | Annotations selectable |
|---|---|---|
| `pan` (default) | Moves the photo | No |
| `pin` | Click adds a pin | No |
| `shape` | Drag draws a shape | No |
| `select` | Selects, moves; resizes shapes | Yes |

Pin type and colour, shape type, fill colour, fill pattern, stroke colour, stroke width (1–10) and opacity (0–1) come from controls next to the mode menu.

### 6.4 Edit

- `object:modified` calls `updatePinPosition` or `updateShapePosition`.
- Shapes also store `rotation`, `scaleX`, `scaleY` and their size before scaling (`originalWidth`, `originalHeight`, `originalRadius`). This lets a resized shape be redrawn without applying the scale twice.
- Delete works on one or several selected marks.
- Selecting one mark shows a notes button with a count.

### 6.5 Save

`saveImageWithPinsAndShapes` is the **best save flow in the repository**. Copy this one for video too:

1. Upload the photo and get its real `recCode`.
2. Create pins, recording `temporary ID -> real recCode`.
3. Create shapes, adding to the same map.
4. Create notes, replacing each note's temporary `flagId` with the real one. Skip notes whose annotation failed.
5. Report how many of each were saved, refresh the gallery and close.

It checks that `createPin` returned a record before counting it, which the video recorders do not. `FabricVideoViewer.saveVideoWithPinsAndShapes` follows the same pattern.

Temporary ID prefixes: `temp-image-`, `temp-video-`, `temp-pin-`, `temp-shape-`, `temp-note-`.

## 7. Data model

### 7.1 Coordinates

Positions are stored as fractions of the **visible picture**, from 0 to 1 with the origin at the top left. They therefore work at any screen size or zoom.

```text
save:  normalizedX = (canvasX - pictureLeft) / pictureWidth
       normalizedY = (canvasY - pictureTop)  / pictureHeight

draw:  canvasX = pictureLeft + normalizedX * pictureWidth
       canvasY = pictureTop  + normalizedY * pictureHeight
```

- **Photo:** picture box = image `left`, `top`, `width * scaleX`, `height * scaleY`.
- **Video, `object-fit: contain`:** use `videoDisplayBounds`:

```js
const videoAspect = videoWidth / videoHeight
const containerAspect = containerWidth / containerHeight
let width, height, left, top
if (videoAspect > containerAspect) {          // bars above and below
  width = containerWidth; height = containerWidth / videoAspect
  left = 0; top = (containerHeight - height) / 2
} else {                                      // bars at the sides
  height = containerHeight; width = containerHeight * videoAspect
  left = (containerWidth - width) / 2; top = 0
}
```

- **Video, `object-fit: cover`** (the live preview in `VideoRecordingDialog`): the picture overflows its container, so swap the two branches. `left` or `top` becomes negative. The repository does not do this (problem 3).

`normalizedX` and `normalizedY` are the values to trust. `canvasX`, `canvasY`, `percentageX`, `percentageY`, `imageWidth`, `imageHeight` and `zoomLevel` are only context from the moment of creation, and components fill them differently.

A circle's `radius` is a fraction of the picture **width**, never the height.

### 7.2 Request: pin on a video

`POST /api/v1/pdf-pins`

```json
{
  "nodeGalleryId": "<video recCode>",
  "pinColor": "RED",
  "pinType": "NOTE",
  "noteText": "-",
  "updateNodeStatus": false,
  "imageWidth": 1920,
  "imageHeight": 1080,
  "zoomLevel": 1.0,
  "pdfCoordinates": {
    "objectType": "pin",
    "page": 1,
    "timestamp": 12,
    "normalizedX": 0.42,
    "normalizedY": 0.31,
    "percentageX": 42,
    "percentageY": 31,
    "canvasX": 453.6,
    "canvasY": 188.3,
    "imageWidth": 1920,
    "imageHeight": 1080,
    "zoomLevel": 1.0
  }
}
```

### 7.3 Request: shape on a video

```json
{
  "nodeGalleryId": "<video recCode>",
  "pinColor": "RED",
  "pinType": "NOTE",
  "noteText": "-",
  "updateNodeStatus": false,
  "imageWidth": 1920,
  "imageHeight": 1080,
  "zoomLevel": 1.0,
  "pdfCoordinates": {
    "objectType": "shape",
    "shapeType": "circle",
    "page": 1,
    "timestamp": 18,
    "normalizedX": 0.2,
    "normalizedY": 0.3,
    "percentageX": 20,
    "percentageY": 30,
    "canvasX": 384,
    "canvasY": 324,
    "imageWidth": 1920,
    "imageHeight": 1080,
    "zoomLevel": 1.0,
    "shapeCoordinates": {
      "x": 0.2,
      "y": 0.3,
      "width": 0.1,
      "height": 0.178,
      "centerX": 0.25,
      "centerY": 0.389,
      "radius": 0.05
    },
    "shapeStyle": {
      "fill": "#FF0000",
      "fillPattern": "solid",
      "stroke": "#FF0000",
      "strokeWidth": 2,
      "opacity": 0.3
    }
  }
}
```

For shapes, `normalizedX` and `normalizedY` are the top-left corner of the bounding box.

| Shape | `shapeCoordinates` fields |
|---|---|
| `rectangle`, `square` | `x`, `y`, `width`, `height` |
| `circle` | As above, plus `centerX`, `centerY`, `radius` |
| `triangle` | As above, plus `points`: three `{ "x", "y" }` items, 0–1 |
| Any shape after editing | Also `originalWidth`, `originalHeight` (and `originalRadius` for circles). `rotation`, `scaleX`, `scaleY` are added to `pdfCoordinates` |

### 7.4 Request: pin on a photo

The same as a video pin, **without `timestamp`**:

```json
{
  "nodeGalleryId": "<photo recCode>",
  "pinColor": "BLUE",
  "pinType": "ISSUE",
  "noteText": "-",
  "updateNodeStatus": false,
  "imageWidth": 960,
  "imageHeight": 720,
  "zoomLevel": 0.5,
  "pdfCoordinates": {
    "objectType": "pin",
    "page": 1,
    "normalizedX": 0.5,
    "normalizedY": 0.25,
    "percentageX": 50,
    "percentageY": 25,
    "canvasX": 500,
    "canvasY": 200,
    "imageWidth": 960,
    "imageHeight": 720,
    "zoomLevel": 0.5
  }
}
```

### 7.5 Allowed values

| Field | Values |
|---|---|
| `objectType` | `pin`, `shape`. Loading code treats anything else as a pin |
| `timestamp` | Seconds from the start of the video |
| `page` | Always `1` for photos and videos |
| `pinColor` | `RED` #FF0000, `YELLOW` #FFFF00, `ORANGE` #FFA500, `GREEN` #008000, `BLUE` #0000FF |
| `pinStatus` | `ACTIVE` (default), `RESOLVED`, `ARCHIVED` |
| `shapeType` | `rectangle`, `square`, `circle`, `triangle` |
| `fillPattern` | `solid`, `striped`, `dotted`, `none` |
| `mediaCategory` | `Progress`, `Issue`, `Before`, `After`, `Blueprint` (case-sensitive) |

| `pinType` | Default node status |
|---|---|
| `NOTE` | None |
| `ISSUE` | `Blocked` |
| `IN_PROGRESS` | `In Progress` |
| `COMPLETE` | `Completed` |

Shape defaults: fill `#FF0000`, pattern `solid`, stroke `#000000`, stroke width 2, opacity 0.3, minimum size 20 px. Shape colours also include black, white, purple, cyan and transparent. Shape green is `#00FF00`, unlike pin green.

Constants live in `VUE/constants/pdf-pin.constants.js`; backend enums are in `API/enums/PinColor.java`, `API/enums/PinType.java` and `API/enums/PinStatus.java`.

## 8. Backend and API

### 8.1 Tables

| Table | Holds | Defined in |
|---|---|---|
| `NodeGallery` | One row per photo, video or document | `DB/01.gorealladb.sql` |
| `PdfDocumentPin` | One row per pin **or** shape. `PdfCoordinates` is the full JSON; colour, type, status, page and order are columns | `DB/06.gorealladb-pdfpins.sql` |
| `PdfPinNote` | Simple notes on a pin | `DB/06.gorealladb-pdfpins.sql` |
| `NodeNotes` | Rich notes with subject, type, mentions and privacy. `FlagId` holds the annotation's `recCode` | `DB/01.gorealladb.sql` |

**There are two note systems.** The annotation screens show and create `NodeNotes`, linked by `flagId`. `PdfPinNote` receives only the automatic first note, `"-"`, sent because `noteText` is required. A rebuild needs only one system.

`NodeNotes.FlagId` has no foreign key, so deleting an annotation leaves its `NodeNotes` behind.

### 8.2 Endpoints

All paths start with `/api/v1`. Annotation, note and upload endpoints need a logged-in user.

| Method and path | Purpose |
|---|---|
| `POST /gallery/upload` | Upload media as multipart: `file`, `nodeId`, `mediaCategory`, `caption`, `isPublic`, `sortOrder`, `metadata` (JSON text) |
| `GET /gallery/media/{mediaId}` | Serve the file inline. This is the `fileUrl` returned to the frontend. Private files need login |
| `GET /gallery/{mediaId}/stream` | Serve with HTTP range support |
| `POST /pdf-pins` | Create a pin or shape |
| `PUT /pdf-pins/{pinId}` | Update coordinates, colour, type or status |
| `GET /pdf-pins/{pinId}` | Get one |
| `DELETE /pdf-pins/{pinId}` | Soft delete |
| `GET /pdf-pins/gallery/{nodeGalleryId}/page/{pageNumber}` | All annotations on a page, as a list. **Use page 1 for photos and videos** |
| `GET /pdf-pins/gallery/{nodeGalleryId}` | The same for all pages, 20 at a time |
| `POST /pdf-pins/search` | Filter by colour, type, status, user or date |
| `GET /pdf-pins/gallery/{nodeGalleryId}/statistics` | Counts by colour, type, status and page |
| `PUT /pdf-pins/bulk/status`, `PUT /pdf-pins/bulk/color`, `DELETE /pdf-pins/bulk` | Bulk changes; skips items the user does not own |
| `POST /notes` | Create a note: `nodeId`, `nodeGalleryId`, `flagId`, `subject`, `noteContent`, `noteType`, `isImportant`, `isPrivate`, `mentions` |
| `GET /notes/flags/{flagId}/list` | All notes for one annotation |
| `GET /notes/flags/{flagId}/count` | Note count for one annotation |
| `PUT /notes/{noteId}`, `DELETE /notes/{noteId}` | Edit or delete a note |

Responses use one wrapper: `success`, `status`, `message`, `data`, `timestamp`, `path`, `errors`. The Axios interceptor in `VUE/boot/axios.js` removes the outer HTTP layer, so frontend code reads `response.data` as the wrapper's `data`.

A created annotation returns `recCode`, `nodeGalleryId`, `nodeId`, `pdfCoordinates` (exactly as sent), `pinColor`, `pinStatus`, `pinType`, `pageNumber`, `displayOrder`, `notes`, `noteCount`, and audit fields such as `insertUserName` and `insertDate`.

### 8.3 Rules

- **Validation:** `normalizedX` and `normalizedY` must be 0–1 and `page` at least 1. Nothing else in `pdfCoordinates` is checked, including `timestamp`, `shapeType` and `shapeCoordinates`.
- **Numbering:** `displayOrder` is the highest on that page plus one. Pins and shapes share one sequence, so visible pin numbers can skip. Deleting renumbers the later ones.
- **Permissions:** only the creator can edit or delete an annotation. Viewing needs only a login; there is no check that the user belongs to the project.
- **Node status:** creating an annotation can change its node's status, if `updateNodeStatus`, `affectedNodeId` and `targetNodeStatus` are all sent. The photo and video screens never send them.
- **Video types:** `video/mp4`, `video/mpeg`, `video/quicktime`, `video/x-msvideo`, `video/webm`.
- **Upload size:** Spring's multipart limit is 100 MB per request in `application.properties`.

## 9. Known problems, do not copy

Found by reading the code. "Recorders" means both `VideoRecordingDialog.vue` and `FabricVideoEditor.vue`.

### Blocks the feature

| # | Problem | Where | Do this instead |
|---|---|---|---|
| 1 | **A new recording cannot be saved.** It sends `mediaCategory: 'PROGRESS'`, but only `'Progress'` is valid. The upload is rejected before it leaves the browser | `FabricVideoEditor.saveVideoWithPinsAndShapes`, `validateGalleryUploadData` in `VUE/utils/file.js` | Use `GALLERY_CATEGORIES.PROGRESS` |
| 2 | **Shapes cannot be drawn during playback.** Drawing uses the live canvas, which is gone by then | `FabricVideoEditor.startDrawingPreviewShape`, `startDrawingShape` | Pass in the active canvas, or follow `FabricVideoViewer` |

### Puts marks in the wrong place or time

| # | Problem | Where | Do this instead |
|---|---|---|---|
| 3 | Positions are relative to the container, not the visible picture. In `VideoRecordingDialog`, live preview also uses `cover` while playback uses `contain`, so marks shift | Recorders | Use picture bounds, see [7.1](#71-coordinates) |
| 4 | Live timestamps come from a counter that ticks once per second. A mark can be about a second early, outside the ±0.5 s window | Recorders, `recordingDuration` | Store `(performance.now() - startedAt) / 1000`, and take it at the tap, not when the menu closes |
| 5 | Choosing a shape pauses the live preview, and nothing resumes it. Recording continues, but the user sees a frozen picture | `VideoRecordingDialog.startDrawingShapeType` | Do not pause, or call `play()` after drawing |

### Loses data

| # | Problem | Where | Do this instead |
|---|---|---|---|
| 6 | Notes added before saving are lost. One recorder never sends them. The other sends them at once with a temporary `flagId`, then calls `pdfPinStore.createNote`, which does not exist | `VideoRecordingDialog.handleSave`, `FabricVideoEditor.handleNoteSave` | Follow [6.5](#65-save) |
| 7 | Failed annotations are counted as saved. `createPin` returns `null` on failure instead of throwing | Recorders, `VUE/stores/pdf-pin.js` | Check the returned record |
| 8 | Upload errors are hidden. `uploadFiles` collects them in `errors`, so `results[0].recCode` fails with an unrelated message | `VUE/stores/gallery.js` | Check `errors` first |
| 9 | After recording but before saving, adding a pin or deleting a mark calls the API with a temporary ID and fails | `FabricVideoEditor.createPreviewPinAt`, `deleteSelectedPins` | Keep changes in memory while `isTemporary` is true |
| 10 | A recording with no marks has no Save button | `FabricVideoEditor.canSaveVideo` | Allow saving any recording |

### Smaller issues

| # | Problem | Where | Do this instead |
|---|---|---|---|
| 11 | `PIN_COLORS` has `name`, `hex` and `display`, but code reads `.value` and `.label`. Shapes always fall back to red; `FabricVideoEditor` calls every pin "Red" | Recorders, `pdf-pin.constants.js` | Use one shape for all constants |
| 12 | VP9 WebM is required with no check. Some browsers, notably Safari, may not support it **(untested here)** | Recorders | Try several types with `MediaRecorder.isTypeSupported` and store the real type |
| 13 | A recorded blob may report an infinite duration, which breaks the progress bar and markers **(untested here)** | All video components, `handleVideoLoaded` | Fall back to the measured recording time |
| 14 | The list panel looks for `videoTime`, but the data uses `timestamp`. In `FabricVideoEditor` the seconds are then formatted as a calendar date | `useAnnotationsList.js`, `LeftAnnotationsDrawer.vue` | Use one name |
| 15 | Notes are found by loading the node's first 20 notes and filtering. Older notes disappear | All editors, `loadPinNotes` | Call `GET /notes/flags/{flagId}/list` |
| 16 | Notes on unsaved marks do not appear in the list panel. A Vue ref is shared through `window` and filtered as if it were an array | `FabricImageEditor.vue`, `useAnnotationsList.js` | Pass it as an argument, without globals |
| 17 | Marks do not follow a window resize or device rotation | Recorders | Resize the canvas and redraw from 0–1 values |
| 18 | On load, all marks are visible until the first `timeupdate`. Hidden ones can still be selected | `FabricVideoEditor`, `FabricVideoViewer` | Set visibility after drawing, and use `visible: false` |
| 19 | Playback uses the plain media endpoint, although a range-capable one exists. Seeking in long videos may suffer **(untested here)** | `getMediaUrl` in `GalleryServiceImpl.java` | Use the stream endpoint for video |

## 10. Rebuild checklist

Build in this order. Each step can be tested alone.

1. **Data model.** One `annotations` table: media ID, `objectType`, colour, type, status, order, `timestamp` (decimal seconds, null for photos), and geometry as JSON. Add one `notes` table with a real foreign key. Validate shape geometry and timestamps on the server.
2. **Coordinate helper.** One tested function that returns the picture box for `contain`, `cover` and zoomed images, plus `toNormalized` and `toCanvas`. Every screen uses it.
3. **Shared renderer.** One module that draws pins and shapes from saved data. Here the same code is repeated in six or more components, which is why their bugs differ.
4. **Photo editor.** Capture, display, four modes, edit, temporary state, and the save order in [6.5](#65-save).
5. **Video player.** Overlay, visibility window, timeline and seeking, starting from `FabricVideoViewer`.
6. **Live recorder.** Camera, recorder, tap menu and shape drawing, starting from `VideoRecordingDialog`. Hand the finished recording to the video player as a temporary item.
7. **Notes and list panel.**

Consider a single request that saves all annotations and notes together. The current approach sends one request each and can stop halfway.

### Acceptance checks

- [ ] A pin placed on a visible object during recording appears on the same object on playback, in portrait and landscape.
- [ ] That pin appears within half a second of the moment it was tapped.
- [ ] Marks stay aligned after resizing, rotating, zooming and panning.
- [ ] Each shape type looks the same after saving and reloading, including after resizing and rotating.
- [ ] The live preview keeps moving while a shape is drawn.
- [ ] Notes added before saving are there after reloading.
- [ ] A recording with no annotations can be saved.
- [ ] If an upload or annotation fails, the user is told exactly what was not saved.
- [ ] Denying camera permission shows a clear message.
- [ ] Closing the recorder turns the camera off.
- [ ] Recording works on every target browser and device.

## 11. Running the projects

| Folder | What it is |
|---|---|
| [`gorealla-vue`](gorealla-vue) | Vue 3 / Quasar frontend, with the Capacitor Android project in `android/` |
| [`gorealla-eclipse`](gorealla-eclipse) | Spring Boot 3.5 backend (Java 21, MySQL) |

### Backend

Database scripts are in `gorealla-eclipse/database`. Numbered files run in order; `views/` and `scripts/` hold supporting SQL, and `archive/` holds superseded triggers.

Credentials are not in this repository. Supply these before starting:

| Setting | Notes |
|---|---|
| `DB_PASSWORD` | MySQL password. The URL and username are in `application.properties` |
| `JWT_SECRET` | Long random string used to sign tokens |
| `OPENAI_API_KEY` | Needed for the AI sales features, not for annotation |
| `src/main/resources/firebase-config.json` | Firebase service account file. Ignored by git |

The users in `03.gorealladb-inserts.sql` are placeholders. Replace `REPLACE_WITH_BCRYPT_HASH` with real password hashes before running it.

```bash
cd gorealla-eclipse
./mvnw spring-boot:run
```

The server listens on port 8090 unless `SERVER_PORT` is set.

### Frontend

```bash
cd gorealla-vue
npm install
npm run dev
```

The API address is `API_BASE_URL` in `gorealla-vue/src/constants/api.constants.js`. It points to a hosted server, so change it to your own backend before testing.
