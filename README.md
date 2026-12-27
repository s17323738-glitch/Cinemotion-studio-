# CINEMOTION Color Studio

CINEMOTION is an Android-first colour-grading application inspired by the workflow of professional colour tools such as DaVinci Resolve.

## Current milestone: interactive GPU calibration prototype

The current Android app includes:
- OpenGL ES 2.0 fragment-shader preview pipeline
- Live Exposure, Contrast, Saturation, Temperature and Brightness controls
- Reset controls
- Dark colourist-oriented interface

## Important current limitations

This is an early engine prototype, not yet a complete video colour-grading app. The preview currently displays a generated calibration chart. Video import, decoding, timeline playback, grading actual video frames, scopes, LUT loading and rendered export have not yet been implemented.

## Planned roadmap

1. Connect Android video selection and hardware-accelerated video decoding to the OpenGL preview.
2. Add Lift, Gamma, Gain and Offset controls.
3. Add RGB curves, HSL qualifier and colour wheels.
4. Add waveform, vectorscope and histogram scopes.
5. Add LUT import and a node-based grading graph.
6. Render graded video and export MP4 with audio.

## Project

- Android application ID: `com.cinemotion.colorengine`
- Language: Kotlin
- Graphics: OpenGL ES 2.0
- Minimum Android SDK: 26
- Target SDK: 35

The project is being developed in small, testable milestones. A milestone should be built and tested on a device before being described as complete.
